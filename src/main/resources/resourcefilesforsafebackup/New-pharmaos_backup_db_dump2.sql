




CREATE TYPE public.orderitemstructure AS (
	quantity integer,
	unitprice numeric(10,2),
	productid character varying(50)
);



CREATE TYPE public.orderstatus AS ENUM (
    'PENDING',
    'CONFIRMED',
    'DISPATCHED',
    'DELIVERED',
    'CANCELLED',
    'REJECTED'
);



CREATE TYPE public.returnstatus AS ENUM (
    'PENDING',
    'APPROVED',
    'REJECTED',
    'COMPLETED'
);



CREATE TYPE public.userrole AS ENUM (
    'MANUFACTURER',
    'BRAND',
    'STOCKIST',
    'ADMINISTRATOR'
);



CREATE FUNCTION public.fn_process_order_package_status() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    reservation_row RECORD;
    affected_rows INTEGER;
    active_reservation_count INTEGER;
BEGIN
    -- Do not permit a terminal package to be reopened.
    IF OLD.status IN ('DELIVERED', 'CANCELLED', 'REJECTED')
       AND NEW.status <> OLD.status THEN
        RAISE EXCEPTION 'A terminal order package cannot change status';
    END IF;

    -- Cancellation/rejection releases only this seller package's reservations.
    IF NEW.status IN ('CANCELLED', 'REJECTED')
       AND OLD.status NOT IN ('CANCELLED', 'REJECTED') THEN

        UPDATE public.stock_reservations
           SET status = 'RELEASED',
               updated_at = CURRENT_TIMESTAMP
         WHERE order_id = NEW.order_id
           AND seller_id = NEW.seller_id
           AND status = 'ACTIVE';
    END IF;

    -- Delivery consumes the exact batches reserved at checkout, once only.
    IF NEW.status = 'DELIVERED' AND OLD.delivery_deducted = FALSE THEN

        SELECT COUNT(*)
          INTO active_reservation_count
          FROM public.stock_reservations
         WHERE order_id = NEW.order_id
           AND seller_id = NEW.seller_id
           AND status = 'ACTIVE';

        IF active_reservation_count = 0 THEN
            RAISE EXCEPTION 'Cannot deliver package: no active stock reservations exist';
        END IF;

        -- Deterministic order reduces the risk of deadlocks across deliveries.
        FOR reservation_row IN
            SELECT *
              FROM public.stock_reservations
             WHERE order_id = NEW.order_id
               AND seller_id = NEW.seller_id
               AND status = 'ACTIVE'
             ORDER BY supplier_id, product_id, batch_number,
                      unregistered_manufacturer_name
        LOOP
            UPDATE public.batchdetails
               SET recordedquantity = recordedquantity - reservation_row.reserved_quantity,
                   updatedat = CURRENT_TIMESTAMP
             WHERE supplierid = reservation_row.supplier_id
               AND productid = reservation_row.product_id
               AND batchnumber = reservation_row.batch_number
               AND unregisteredmanufacturername =
                   reservation_row.unregistered_manufacturer_name
               AND recordedquantity >= reservation_row.reserved_quantity;

            GET DIAGNOSTICS affected_rows = ROW_COUNT;

            IF affected_rows <> 1 THEN
                RAISE EXCEPTION
                    'Delivery deduction failed: batch % for product % is missing or has insufficient quantity',
                    reservation_row.batch_number, reservation_row.product_id;
            END IF;
        END LOOP;

        UPDATE public.stock_reservations
           SET status = 'FULFILLED',
               updated_at = CURRENT_TIMESTAMP
         WHERE order_id = NEW.order_id
           AND seller_id = NEW.seller_id
           AND status = 'ACTIVE';

        NEW.delivery_deducted := TRUE;
        NEW.delivered_at := COALESCE(NEW.delivered_at, CURRENT_TIMESTAMP);
    END IF;

    RETURN NEW;
END;
$$;



CREATE FUNCTION public.fn_validate_batchdetails_catalog() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    catalog_exists BOOLEAN;
BEGIN
    IF NEW.supplierrole = 'BRAND' THEN
        SELECT EXISTS (
            SELECT 1 FROM public.bproductdetails
            WHERE brandid = NEW.supplierid
              AND productid = NEW.productid
        ) INTO catalog_exists;
    ELSIF NEW.supplierrole = 'MANUFACTURER' THEN
        SELECT EXISTS (
            SELECT 1 FROM public.mproductdetails
            WHERE manufacturerid = NEW.supplierid
              AND productid = NEW.productid
        ) INTO catalog_exists;
    ELSE
        RAISE EXCEPTION 'Invalid supplierrole for batchdetails: %', NEW.supplierrole;
    END IF;

    IF NOT catalog_exists THEN
        RAISE EXCEPTION 'Batch Integrity Error: Product % is not registered under seller % (%).',
            NEW.productid, NEW.supplierid, NEW.supplierrole;
    END IF;

    RETURN NEW;
END;
$$;



CREATE FUNCTION public.fn_validate_orderhistory_package() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    actual_seller_role public.userrole;
    invalid_count INTEGER;
    missing_count INTEGER;
BEGIN
    -- Bypass catalog validation if orderitems did not change on UPDATE
    IF TG_OP = 'UPDATE' AND NEW.orderitems IS NOT DISTINCT FROM OLD.orderitems THEN
        RETURN NEW;
    END IF;

    SELECT role
      INTO actual_seller_role
      FROM public.userdetails
     WHERE userid = NEW.seller_id;

    IF actual_seller_role IS NULL OR actual_seller_role <> NEW.seller_role THEN
        RAISE EXCEPTION 'seller_role does not match the seller account role';
    END IF;

    IF NEW.seller_role NOT IN ('BRAND', 'MANUFACTURER') THEN
        RAISE EXCEPTION 'Only BRAND and MANUFACTURER accounts can be sellers';
    END IF;

    SELECT COUNT(*)
      INTO invalid_count
      FROM unnest(NEW.orderitems) AS item
     WHERE item.quantity IS NULL
        OR item.quantity <= 0
        OR item.unitprice IS NULL
        OR item.unitprice <= 0
        OR item.productid IS NULL
        OR btrim(item.productid) = '';

    IF invalid_count > 0 THEN
        RAISE EXCEPTION 'Order items must have positive quantity, positive price, and product ID';
    END IF;

    -- Composite match: Seller ID + Product ID
    IF NEW.seller_role = 'BRAND' THEN
        SELECT COUNT(*)
          INTO missing_count
          FROM unnest(NEW.orderitems) AS item
          LEFT JOIN public.bproductdetails p
            ON p.brandid = NEW.seller_id
           AND p.productid = item.productid
         WHERE p.productid IS NULL;
    ELSE
        SELECT COUNT(*)
          INTO missing_count
          FROM unnest(NEW.orderitems) AS item
          LEFT JOIN public.mproductdetails p
            ON p.manufacturerid = NEW.seller_id
           AND p.productid = item.productid
         WHERE p.productid IS NULL;
    END IF;

    IF missing_count > 0 THEN
        RAISE EXCEPTION 'One or more order product IDs do not belong to seller % (%)',
            NEW.seller_id, NEW.seller_role;
    END IF;

    RETURN NEW;
END;
$$;





CREATE TABLE public.batchdetails (
    supplierid character varying(50) NOT NULL,
    supplierrole public.userrole NOT NULL,
    productid character varying(50) NOT NULL,
    batchnumber character varying(100) NOT NULL,
    expirydate date NOT NULL,
    recordedquantity integer DEFAULT 0 NOT NULL,
    manufacturerid character varying(50),
    unregisteredmanufacturername character varying(150) DEFAULT 'Primary_Source'::character varying NOT NULL,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT batchdetails_supplierrole_check CHECK ((supplierrole = ANY (ARRAY['BRAND'::public.userrole, 'MANUFACTURER'::public.userrole]))),
    CONSTRAINT check_manufacturer_source_is_provided CHECK (((manufacturerid IS NOT NULL) OR ((unregisteredmanufacturername IS NOT NULL) AND ((unregisteredmanufacturername)::text <> 'NOT_SPECIFIED'::text))))
);



CREATE TABLE public.bproductdetails (
    productid character varying(50) NOT NULL,
    productname character varying(50) NOT NULL,
    brandname character varying(100) NOT NULL,
    saltcomposition text NOT NULL,
    drugstrength smallint NOT NULL,
    dosageform character varying(50) NOT NULL,
    therapeuticcategory character varying(100),
    manufacturerid character varying(50),
    productlogourl text,
    unitprice numeric(10,2) NOT NULL,
    minorderquantity integer DEFAULT 1 NOT NULL,
    schemedetails text,
    availablequantity integer DEFAULT 0 NOT NULL,
    isavailable boolean DEFAULT true NOT NULL,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    brandid character varying(50) NOT NULL,
    unregistered_manufacturer_name character varying(255),
    CONSTRAINT bproductdetails_availablequantity_check CHECK ((availablequantity >= 0)),
    CONSTRAINT bproductdetails_minorderquantity_check CHECK ((minorderquantity > 0)),
    CONSTRAINT bproductdetails_unitprice_check CHECK (((unitprice)::double precision > (0)::double precision))
);



CREATE TABLE public.checkout (
    order_id character varying(50) NOT NULL,
    buyer_id character varying(50) NOT NULL,
    total_checkout_amount numeric(12,2) DEFAULT 0.00 NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT checkout_total_checkout_amount_check CHECK ((total_checkout_amount >= (0)::numeric))
);



CREATE TABLE public.mproductdetails (
    productid character varying(50) NOT NULL,
    manufacturerid character varying(50) NOT NULL,
    productname character varying(100) NOT NULL,
    casnumber character varying(20) NOT NULL,
    drugstrength character varying(50) NOT NULL,
    dosageform character varying(50) NOT NULL,
    chemicalgrade character varying(20) NOT NULL,
    puritypercentage numeric(5,2) NOT NULL,
    unitprice numeric(12,2) NOT NULL,
    minorderquantity integer DEFAULT 1 NOT NULL,
    availablequantity integer DEFAULT 0 NOT NULL,
    availabilitystatus boolean DEFAULT true NOT NULL,
    leadtimedays integer DEFAULT 7 NOT NULL,
    regulatorycertificates character varying(50)[],
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT mproductdetails_availablequantity_check CHECK ((availablequantity >= 0)),
    CONSTRAINT mproductdetails_leadtimedays_check CHECK ((leadtimedays >= 0)),
    CONSTRAINT mproductdetails_minorderquantity_check CHECK ((minorderquantity > 0)),
    CONSTRAINT mproductdetails_puritypercentage_check CHECK (((puritypercentage > 0.00) AND (puritypercentage <= 100.00))),
    CONSTRAINT mproductdetails_unitprice_check CHECK ((unitprice > 0.00))
);



CREATE TABLE public.stock_reservations (
    reservation_id bigint NOT NULL,
    order_id character varying(50) NOT NULL,
    seller_id character varying(50) NOT NULL,
    product_id character varying(50) NOT NULL,
    supplier_id character varying(50) NOT NULL,
    supplier_role public.userrole NOT NULL,
    batch_number character varying(100) NOT NULL,
    unregistered_manufacturer_name character varying(150) DEFAULT 'Primary_Source'::character varying NOT NULL,
    reserved_quantity integer NOT NULL,
    status character varying(20) DEFAULT 'ACTIVE'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT stock_reservations_reserved_quantity_check CHECK ((reserved_quantity > 0)),
    CONSTRAINT stock_reservations_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'FULFILLED'::character varying, 'RELEASED'::character varying])::text[]))),
    CONSTRAINT stock_reservations_supplier_role_check CHECK ((supplier_role = ANY (ARRAY['BRAND'::public.userrole, 'MANUFACTURER'::public.userrole])))
);



CREATE VIEW public.dynamic_stock_records AS
 WITH combined_catalog AS (
         SELECT 'BRAND'::public.userrole AS productsource,
            bproductdetails.brandid AS seller_id,
            bproductdetails.productid,
            bproductdetails.productname,
            bproductdetails.unitprice,
            bproductdetails.minorderquantity,
            bproductdetails.isavailable
           FROM public.bproductdetails
        UNION ALL
         SELECT 'MANUFACTURER'::public.userrole AS productsource,
            mproductdetails.manufacturerid AS seller_id,
            mproductdetails.productid,
            mproductdetails.productname,
            mproductdetails.unitprice,
            mproductdetails.minorderquantity,
            mproductdetails.availabilitystatus AS isavailable
           FROM public.mproductdetails
        ), batch_active_reservations AS (
         SELECT stock_reservations.supplier_id,
            stock_reservations.product_id,
            stock_reservations.batch_number,
            stock_reservations.unregistered_manufacturer_name,
            sum(stock_reservations.reserved_quantity) AS reserved_qty
           FROM public.stock_reservations
          WHERE ((stock_reservations.status)::text = 'ACTIVE'::text)
          GROUP BY stock_reservations.supplier_id, stock_reservations.product_id, stock_reservations.batch_number, stock_reservations.unregistered_manufacturer_name
        ), valid_batch_availability AS (
         SELECT b.supplierrole,
            b.supplierid,
            b.productid,
            GREATEST((b.recordedquantity - COALESCE(r.reserved_qty, (0)::bigint)), (0)::bigint) AS batch_available_qty
           FROM (public.batchdetails b
             LEFT JOIN batch_active_reservations r ON ((((r.supplier_id)::text = (b.supplierid)::text) AND ((r.product_id)::text = (b.productid)::text) AND ((r.batch_number)::text = (b.batchnumber)::text) AND ((r.unregistered_manufacturer_name)::text = (b.unregisteredmanufacturername)::text))))
          WHERE (b.expirydate > CURRENT_DATE)
        ), seller_product_stock AS (
         SELECT valid_batch_availability.supplierrole,
            valid_batch_availability.supplierid,
            valid_batch_availability.productid,
            (sum(valid_batch_availability.batch_available_qty))::bigint AS available_stock
           FROM valid_batch_availability
          GROUP BY valid_batch_availability.supplierrole, valid_batch_availability.supplierid, valid_batch_availability.productid
        )
 SELECT c.productsource,
    c.seller_id,
    c.productid,
    c.productname,
    c.unitprice,
    c.minorderquantity,
    c.isavailable,
    COALESCE(s.available_stock, (0)::bigint) AS aggregatequantity
   FROM (combined_catalog c
     LEFT JOIN seller_product_stock s ON (((s.supplierrole = c.productsource) AND ((s.supplierid)::text = (c.seller_id)::text) AND ((s.productid)::text = (c.productid)::text))));



CREATE TABLE public.orderhistory (
    order_id character varying(50) NOT NULL,
    seller_id character varying(50) NOT NULL,
    buyer_id character varying(50) NOT NULL,
    seller_role public.userrole NOT NULL,
    date timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status public.orderstatus DEFAULT 'PENDING'::public.orderstatus NOT NULL,
    orderitems public.orderitemstructure[] NOT NULL,
    subtotal_amount numeric(12,2) DEFAULT 0.00 NOT NULL,
    logistics_cost numeric(10,2) DEFAULT 0.00 NOT NULL,
    delivery_address text,
    requested_delivery_date date,
    estimated_delivery_date date,
    delivery_deducted boolean DEFAULT false NOT NULL,
    delivered_at timestamp with time zone,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    buyer_organization_name character varying(255),
    buyer_contact_person_name character varying(255),
    buyer_contact_person_phone character varying(50),
    CONSTRAINT orderhistory_items_nonempty_check CHECK ((cardinality(orderitems) > 0)),
    CONSTRAINT orderhistory_logistics_cost_check CHECK ((logistics_cost >= (0)::numeric)),
    CONSTRAINT orderhistory_seller_role_check CHECK ((seller_role = ANY (ARRAY['BRAND'::public.userrole, 'MANUFACTURER'::public.userrole]))),
    CONSTRAINT orderhistory_subtotal_amount_check CHECK ((subtotal_amount >= (0)::numeric))
);



CREATE TABLE public.refresh_tokens (
    token_id integer NOT NULL,
    user_id character varying(50) NOT NULL,
    token_hash character varying(64) NOT NULL,
    device_info character varying(255),
    is_revoked boolean DEFAULT false,
    expires_at timestamp with time zone NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);



CREATE SEQUENCE public.refresh_tokens_token_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;



ALTER SEQUENCE public.refresh_tokens_token_id_seq OWNED BY public.refresh_tokens.token_id;



CREATE TABLE public.returnedorders (
    return_order_id bigint NOT NULL,
    order_id character varying(50) NOT NULL,
    seller_id character varying(50) NOT NULL,
    buyer_id character varying(50) NOT NULL,
    returneditems public.orderitemstructure[] NOT NULL,
    reason text NOT NULL,
    status public.returnstatus DEFAULT 'PENDING'::public.returnstatus NOT NULL,
    is_received boolean DEFAULT false NOT NULL,
    is_resellable boolean DEFAULT false NOT NULL,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT returnedorders_completed_received_check CHECK (((status <> 'COMPLETED'::public.returnstatus) OR (is_received = true))),
    CONSTRAINT returnedorders_items_nonempty_check CHECK ((cardinality(returneditems) > 0))
);



ALTER TABLE public.returnedorders ALTER COLUMN return_order_id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.returnedorders_return_order_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);



ALTER TABLE public.stock_reservations ALTER COLUMN reservation_id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.stock_reservations_reservation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);



CREATE TABLE public.userdetails (
    userid character varying(50) NOT NULL,
    fullname character varying(100) NOT NULL,
    emailid character varying(100) NOT NULL,
    password_hash character varying(255) NOT NULL,
    phoneno character varying(10) NOT NULL,
    role public.userrole NOT NULL,
    accountstatus character varying(50) DEFAULT 'PENDING_VERIFICATION'::character varying,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    documentverificationstatus character varying(20) DEFAULT 'PENDING'::character varying,
    licensenumber character varying(100),
    document_url text,
    reviewed_by character varying(50),
    reviewed_at timestamp with time zone,
    reviewer_comments text,
    organization_name character varying(255),
    contact_person_name character varying(255),
    contact_person_phone character varying(50),
    registered_address text,
    CONSTRAINT userdetails_accountstatus_check CHECK (((accountstatus)::text = ANY ((ARRAY['PENDING_VERIFICATION'::character varying, 'ACTIVE'::character varying, 'REJECTED'::character varying, 'SUSPENDED'::character varying])::text[])))
);



ALTER TABLE ONLY public.refresh_tokens ALTER COLUMN token_id SET DEFAULT nextval('public.refresh_tokens_token_id_seq'::regclass);



ALTER TABLE ONLY public.batchdetails
    ADD CONSTRAINT batchdetails_pkey PRIMARY KEY (supplierid, productid, batchnumber, unregisteredmanufacturername);



ALTER TABLE ONLY public.bproductdetails
    ADD CONSTRAINT bproductdetails_pkey PRIMARY KEY (brandid, productid);



ALTER TABLE ONLY public.checkout
    ADD CONSTRAINT checkout_order_buyer_unique UNIQUE (order_id, buyer_id);



ALTER TABLE ONLY public.checkout
    ADD CONSTRAINT checkout_pkey PRIMARY KEY (order_id);



ALTER TABLE ONLY public.mproductdetails
    ADD CONSTRAINT mproductdetails_pkey PRIMARY KEY (manufacturerid, productid);



ALTER TABLE ONLY public.orderhistory
    ADD CONSTRAINT orderhistory_package_buyer_unique UNIQUE (order_id, seller_id, buyer_id);



ALTER TABLE ONLY public.orderhistory
    ADD CONSTRAINT orderhistory_pkey PRIMARY KEY (order_id, seller_id);



ALTER TABLE ONLY public.refresh_tokens
    ADD CONSTRAINT refresh_tokens_pkey PRIMARY KEY (token_id);



ALTER TABLE ONLY public.refresh_tokens
    ADD CONSTRAINT refresh_tokens_token_hash_key UNIQUE (token_hash);



ALTER TABLE ONLY public.returnedorders
    ADD CONSTRAINT returnedorders_pkey PRIMARY KEY (return_order_id);



ALTER TABLE ONLY public.stock_reservations
    ADD CONSTRAINT stock_reservations_pkey PRIMARY KEY (reservation_id);



ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT uniquephoneno UNIQUE (phoneno);



ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT userdetails_emailid_key UNIQUE (emailid);



ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT userdetails_pkey PRIMARY KEY (userid);



CREATE INDEX idx_checkout_buyer_created ON public.checkout USING btree (buyer_id, created_at DESC);



CREATE INDEX idx_orderhistory_buyer_date ON public.orderhistory USING btree (buyer_id, date DESC);



CREATE INDEX idx_orderhistory_checkout ON public.orderhistory USING btree (order_id);



CREATE INDEX idx_orderhistory_seller_status ON public.orderhistory USING btree (seller_id, status);



CREATE INDEX idx_refreshtoken_expires_at ON public.refresh_tokens USING btree (expires_at);



CREATE INDEX idx_returnedorders_buyerid ON public.returnedorders USING btree (buyer_id);



CREATE INDEX idx_returnedorders_package ON public.returnedorders USING btree (order_id, seller_id);



CREATE INDEX idx_returnedorders_sellerid ON public.returnedorders USING btree (seller_id);



CREATE INDEX idx_returnedorders_status ON public.returnedorders USING btree (status);



CREATE INDEX idx_stock_reservations_batch ON public.stock_reservations USING btree (supplier_id, product_id, batch_number, unregistered_manufacturer_name);



CREATE INDEX idx_stock_reservations_order_status ON public.stock_reservations USING btree (order_id, seller_id, status);



CREATE INDEX idx_stock_reservations_product_status ON public.stock_reservations USING btree (product_id, supplier_role, status);



CREATE TRIGGER trg_batchdetails_validate_catalog BEFORE INSERT OR UPDATE OF supplierid, productid, supplierrole ON public.batchdetails FOR EACH ROW EXECUTE FUNCTION public.fn_validate_batchdetails_catalog();



CREATE TRIGGER trg_orderhistory_status_inventory BEFORE UPDATE OF status ON public.orderhistory FOR EACH ROW EXECUTE FUNCTION public.fn_process_order_package_status();



CREATE TRIGGER trg_orderhistory_validate BEFORE INSERT OR UPDATE ON public.orderhistory FOR EACH ROW EXECUTE FUNCTION public.fn_validate_orderhistory_package();



ALTER TABLE ONLY public.batchdetails
    ADD CONSTRAINT batchdetails_manufacturerid_fkey FOREIGN KEY (manufacturerid) REFERENCES public.userdetails(userid);



ALTER TABLE ONLY public.batchdetails
    ADD CONSTRAINT batchdetails_supplierid_fkey FOREIGN KEY (supplierid) REFERENCES public.userdetails(userid);



ALTER TABLE ONLY public.bproductdetails
    ADD CONSTRAINT bproductdetails_brandid_fkey FOREIGN KEY (brandid) REFERENCES public.userdetails(userid);



ALTER TABLE ONLY public.bproductdetails
    ADD CONSTRAINT bproductdetails_manufacturerid_fkey FOREIGN KEY (manufacturerid) REFERENCES public.userdetails(userid) ON DELETE SET NULL;



ALTER TABLE ONLY public.checkout
    ADD CONSTRAINT checkout_buyer_id_fkey FOREIGN KEY (buyer_id) REFERENCES public.userdetails(userid);



ALTER TABLE ONLY public.mproductdetails
    ADD CONSTRAINT mproductdetails_manufacturerid_fkey FOREIGN KEY (manufacturerid) REFERENCES public.userdetails(userid);



ALTER TABLE ONLY public.orderhistory
    ADD CONSTRAINT orderhistory_checkout_buyer_fkey FOREIGN KEY (order_id, buyer_id) REFERENCES public.checkout(order_id, buyer_id) ON DELETE CASCADE;



ALTER TABLE ONLY public.orderhistory
    ADD CONSTRAINT orderhistory_seller_id_fkey FOREIGN KEY (seller_id) REFERENCES public.userdetails(userid);



ALTER TABLE ONLY public.refresh_tokens
    ADD CONSTRAINT refresh_tokens_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.userdetails(userid) ON DELETE CASCADE;



ALTER TABLE ONLY public.returnedorders
    ADD CONSTRAINT returnedorders_package_buyer_fkey FOREIGN KEY (order_id, seller_id, buyer_id) REFERENCES public.orderhistory(order_id, seller_id, buyer_id) ON DELETE CASCADE;



ALTER TABLE ONLY public.stock_reservations
    ADD CONSTRAINT stock_reservations_batch_fkey FOREIGN KEY (supplier_id, product_id, batch_number, unregistered_manufacturer_name) REFERENCES public.batchdetails(supplierid, productid, batchnumber, unregisteredmanufacturername);



ALTER TABLE ONLY public.stock_reservations
    ADD CONSTRAINT stock_reservations_order_fkey FOREIGN KEY (order_id, seller_id) REFERENCES public.orderhistory(order_id, seller_id) ON DELETE CASCADE;



ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT userdetails_reviewed_by_fkey FOREIGN KEY (reviewed_by) REFERENCES public.userdetails(userid) ON DELETE SET NULL;




