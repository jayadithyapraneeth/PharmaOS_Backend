--
-- PostgreSQL database dump
--

\restrict xM85ohgKshCrSDuyvl04TZNqvh5LfaJ9iTzg3MeHGiGBdDgzd7S2i2wIykYxUgN

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: orderitemstructure; Type: TYPE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TYPE public.orderitemstructure AS (
	quantity integer,
	unitprice numeric(10,2),
	productid character varying(50)
);


ALTER TYPE public.orderitemstructure OWNER TO jayadithyapraneeth;

--
-- Name: orderstatus; Type: TYPE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TYPE public.orderstatus AS ENUM (
    'PENDING',
    'CONFIRMED',
    'DISPATCHED',
    'DELIVERED',
    'CANCELLED'
);


ALTER TYPE public.orderstatus OWNER TO jayadithyapraneeth;

--
-- Name: returnstatus; Type: TYPE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TYPE public.returnstatus AS ENUM (
    'PENDING',
    'APPROVED',
    'REJECTED'
);


ALTER TYPE public.returnstatus OWNER TO jayadithyapraneeth;

--
-- Name: userrole; Type: TYPE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TYPE public.userrole AS ENUM (
    'MANUFACTURER',
    'BRAND',
    'STOCKIST',
    'ADMINISTRATOR'
);


ALTER TYPE public.userrole OWNER TO jayadithyapraneeth;

--
-- Name: process_order_validation_routing(); Type: FUNCTION; Schema: public; Owner: jayadithyapraneeth
--

CREATE FUNCTION public.process_order_validation_routing() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    invalid_items_count INT;
    is_valid BOOLEAN;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        IF OLD.status IS NOT NULL AND OLD.status IN ('COMPLETED', 'DELIVERED', 'CANCELLED') THEN
            RETURN NEW;
        END IF;
    END IF;

    SELECT COUNT(*) INTO invalid_items_count 
    FROM unnest(NEW.orderitems) AS x 
    WHERE x.quantity <= 0 OR x.unitPrice <= 0.00 OR x.productId IS NULL;

    IF invalid_items_count > 0 THEN
        RAISE EXCEPTION 'Database Integrity Error: Quantities, product IDs, and unit prices must be greater than zero.';
    END IF;

    IF NEW.sellerrole = 'BRAND' THEN
        is_valid := validate_brand_seller_order(NEW.orderitems);
        IF NOT is_valid THEN
            RAISE EXCEPTION 'Database Integrity Error: One or more product_ids do not exist in the Brand (BProductDetails) catalog.';
        END IF;

    ELSIF NEW.sellerrole = 'MANUFACTURER' THEN
        is_valid := validate_manufacturer_seller_order(NEW.orderitems);
        IF NOT is_valid THEN
            RAISE EXCEPTION 'Database Integrity Error: One or more product_ids do not exist in the Manufacturer (MProductDetails) catalog.';
        END IF;
        
    ELSE
        RAISE EXCEPTION 'Database Integrity Error: Invalid or unrecognized seller_role provided.';
    END IF;

    RETURN NEW;
END;
$$;


ALTER FUNCTION public.process_order_validation_routing() OWNER TO jayadithyapraneeth;

--
-- Name: validate_brand_seller_order(public.orderitemstructure[]); Type: FUNCTION; Schema: public; Owner: jayadithyapraneeth
--

CREATE FUNCTION public.validate_brand_seller_order(items public.orderitemstructure[]) RETURNS boolean
    LANGUAGE plpgsql
    AS $$
DECLARE
    missing_count INT;
BEGIN
    SELECT COUNT(*) INTO missing_count
    FROM unnest(items) AS x
    LEFT JOIN BProductDetails b ON x.productId = b.productId
    WHERE b.productId IS NULL;

    RETURN (missing_count = 0);
END;
$$;


ALTER FUNCTION public.validate_brand_seller_order(items public.orderitemstructure[]) OWNER TO jayadithyapraneeth;

--
-- Name: validate_manufacturer_seller_order(public.orderitemstructure[]); Type: FUNCTION; Schema: public; Owner: jayadithyapraneeth
--

CREATE FUNCTION public.validate_manufacturer_seller_order(items public.orderitemstructure[]) RETURNS boolean
    LANGUAGE plpgsql
    AS $$
DECLARE
    missing_count INT;
BEGIN
    SELECT COUNT(*) INTO missing_count
    FROM unnest(items) AS x
    LEFT JOIN MProductDetails m ON x.productId = m.productId -- Adjust table name if needed
    WHERE m.productId IS NULL;

    RETURN (missing_count = 0);
END;
$$;


ALTER FUNCTION public.validate_manufacturer_seller_order(items public.orderitemstructure[]) OWNER TO jayadithyapraneeth;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: batchdetails; Type: TABLE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TABLE public.batchdetails (
    supplierid integer NOT NULL,
    supplierrole public.userrole NOT NULL,
    productid character varying(50) NOT NULL,
    batchnumber character varying(100) NOT NULL,
    expirydate date NOT NULL,
    recordedquantity integer DEFAULT 0 NOT NULL,
    manufacturerid integer,
    unregisteredmanufacturername character varying(150) DEFAULT 'Primary_Source'::character varying NOT NULL,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT batchdetails_supplierrole_check CHECK ((supplierrole = ANY (ARRAY['BRAND'::public.userrole, 'MANUFACTURER'::public.userrole]))),
    CONSTRAINT check_manufacturer_source_is_provided CHECK (((manufacturerid IS NOT NULL) OR ((unregisteredmanufacturername IS NOT NULL) AND ((unregisteredmanufacturername)::text <> 'NOT_SPECIFIED'::text))))
);


ALTER TABLE public.batchdetails OWNER TO jayadithyapraneeth;

--
-- Name: bproductdetails; Type: TABLE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TABLE public.bproductdetails (
    productid character varying(50) NOT NULL,
    productname character varying(50) NOT NULL,
    brandname character varying(100) NOT NULL,
    saltcomposition text NOT NULL,
    drugstrength smallint NOT NULL,
    dosageform character varying(50) NOT NULL,
    therapeuticcategory character varying(100),
    manufacturerid integer,
    productlogourl text,
    unitprice numeric(10,2) NOT NULL,
    minorderquantity integer DEFAULT 1 NOT NULL,
    schemedetails text,
    availablequantity integer DEFAULT 0 NOT NULL,
    isavailable boolean DEFAULT true NOT NULL,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT bproductdetails_availablequantity_check CHECK ((availablequantity >= 0)),
    CONSTRAINT bproductdetails_minorderquantity_check CHECK ((minorderquantity > 0)),
    CONSTRAINT bproductdetails_unitprice_check CHECK (((unitprice)::double precision > (0)::double precision))
);


ALTER TABLE public.bproductdetails OWNER TO jayadithyapraneeth;

--
-- Name: bproductdetails_productid_seq; Type: SEQUENCE; Schema: public; Owner: jayadithyapraneeth
--

CREATE SEQUENCE public.bproductdetails_productid_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.bproductdetails_productid_seq OWNER TO jayadithyapraneeth;

--
-- Name: bproductdetails_productid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: jayadithyapraneeth
--

ALTER SEQUENCE public.bproductdetails_productid_seq OWNED BY public.bproductdetails.productid;


--
-- Name: mproductdetails; Type: TABLE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TABLE public.mproductdetails (
    productid character varying(50) NOT NULL,
    manufacturerid integer NOT NULL,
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


ALTER TABLE public.mproductdetails OWNER TO jayadithyapraneeth;

--
-- Name: orderhistory; Type: TABLE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TABLE public.orderhistory (
    orderid integer CONSTRAINT orders_orderid_not_null NOT NULL,
    buyerid integer CONSTRAINT orders_buyerid_not_null NOT NULL,
    date timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    status public.orderstatus DEFAULT 'PENDING'::public.orderstatus,
    orderitems public.orderitemstructure[] CONSTRAINT orders_orderitems_not_null NOT NULL,
    totalamount numeric(12,2) DEFAULT 0.00 CONSTRAINT orders_totalamount_not_null NOT NULL,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    sellerrole public.userrole CONSTRAINT orderhistory_seller_role_not_null NOT NULL
);


ALTER TABLE public.orderhistory OWNER TO jayadithyapraneeth;

--
-- Name: returnedorders; Type: TABLE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TABLE public.returnedorders (
    return_order_id integer NOT NULL,
    orderid integer NOT NULL,
    buyerid integer NOT NULL,
    sellerid integer NOT NULL,
    returneditems public.orderitemstructure[] NOT NULL,
    reason text NOT NULL,
    status public.returnstatus DEFAULT 'PENDING'::public.returnstatus,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updatedat timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.returnedorders OWNER TO jayadithyapraneeth;

--
-- Name: dynamic_stock_records; Type: VIEW; Schema: public; Owner: jayadithyapraneeth
--

CREATE VIEW public.dynamic_stock_records AS
 WITH combined_catalog AS (
         SELECT bproductdetails.productid,
            bproductdetails.productname,
            'BRAND'::text AS productsource
           FROM public.bproductdetails
        UNION ALL
         SELECT mproductdetails.productid,
            mproductdetails.productname,
            'MANUFACTURER'::text AS productsource
           FROM public.mproductdetails
        ), total_inventory AS (
         SELECT batchdetails.productid,
            sum(batchdetails.recordedquantity) AS uploaded_qty
           FROM public.batchdetails
          GROUP BY batchdetails.productid
        ), total_reservations AS (
         SELECT o.productid,
            sum(o.quantity) AS ordered_qty
           FROM public.orderhistory ord,
            LATERAL unnest(ord.orderitems) o(quantity, unitprice, productid)
          WHERE (ord.status = 'PENDING'::public.orderstatus)
          GROUP BY o.productid
        ), total_returns AS (
         SELECT r_1.productid,
            sum(r_1.quantity) AS returned_qty
           FROM public.returnedorders ret_1,
            LATERAL unnest(ret_1.returneditems) r_1(quantity, unitprice, productid)
          WHERE (ret_1.status = 'APPROVED'::public.returnstatus)
          GROUP BY r_1.productid
        )
 SELECT c.productid,
    c.productname,
    c.productsource,
    ((COALESCE(i.uploaded_qty, (0)::bigint) - COALESCE(r.ordered_qty, (0)::bigint)) + COALESCE(ret.returned_qty, (0)::bigint)) AS aggregatequantity
   FROM (((combined_catalog c
     LEFT JOIN total_inventory i ON (((c.productid)::text = (i.productid)::text)))
     LEFT JOIN total_reservations r ON (((c.productid)::text = (r.productid)::text)))
     LEFT JOIN total_returns ret ON (((c.productid)::text = (ret.productid)::text)));


ALTER VIEW public.dynamic_stock_records OWNER TO jayadithyapraneeth;

--
-- Name: orders_orderid_seq; Type: SEQUENCE; Schema: public; Owner: jayadithyapraneeth
--

CREATE SEQUENCE public.orders_orderid_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.orders_orderid_seq OWNER TO jayadithyapraneeth;

--
-- Name: orders_orderid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: jayadithyapraneeth
--

ALTER SEQUENCE public.orders_orderid_seq OWNED BY public.orderhistory.orderid;


--
-- Name: returnedorders_return_order_id_seq; Type: SEQUENCE; Schema: public; Owner: jayadithyapraneeth
--

CREATE SEQUENCE public.returnedorders_return_order_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.returnedorders_return_order_id_seq OWNER TO jayadithyapraneeth;

--
-- Name: returnedorders_return_order_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: jayadithyapraneeth
--

ALTER SEQUENCE public.returnedorders_return_order_id_seq OWNED BY public.returnedorders.return_order_id;


--
-- Name: userdetails; Type: TABLE; Schema: public; Owner: jayadithyapraneeth
--

CREATE TABLE public.userdetails (
    userid integer NOT NULL,
    fullname character varying(100) NOT NULL,
    emailid character varying(100) NOT NULL,
    password_hash character varying(255) NOT NULL,
    phoneno character varying(10) NOT NULL,
    role public.userrole NOT NULL,
    accountstatus character varying(50) DEFAULT 'ACTIVE'::character varying,
    createdat timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.userdetails OWNER TO jayadithyapraneeth;

--
-- Name: userdetails_userid_seq; Type: SEQUENCE; Schema: public; Owner: jayadithyapraneeth
--

CREATE SEQUENCE public.userdetails_userid_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.userdetails_userid_seq OWNER TO jayadithyapraneeth;

--
-- Name: userdetails_userid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: jayadithyapraneeth
--

ALTER SEQUENCE public.userdetails_userid_seq OWNED BY public.userdetails.userid;


--
-- Name: bproductdetails productid; Type: DEFAULT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.bproductdetails ALTER COLUMN productid SET DEFAULT nextval('public.bproductdetails_productid_seq'::regclass);


--
-- Name: orderhistory orderid; Type: DEFAULT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.orderhistory ALTER COLUMN orderid SET DEFAULT nextval('public.orders_orderid_seq'::regclass);


--
-- Name: returnedorders return_order_id; Type: DEFAULT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.returnedorders ALTER COLUMN return_order_id SET DEFAULT nextval('public.returnedorders_return_order_id_seq'::regclass);


--
-- Name: userdetails userid; Type: DEFAULT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.userdetails ALTER COLUMN userid SET DEFAULT nextval('public.userdetails_userid_seq'::regclass);


--
-- Data for Name: batchdetails; Type: TABLE DATA; Schema: public; Owner: jayadithyapraneeth
--

COPY public.batchdetails (supplierid, supplierrole, productid, batchnumber, expirydate, recordedquantity, manufacturerid, unregisteredmanufacturername, createdat, updatedat) FROM stdin;
\.


--
-- Data for Name: bproductdetails; Type: TABLE DATA; Schema: public; Owner: jayadithyapraneeth
--

COPY public.bproductdetails (productid, productname, brandname, saltcomposition, drugstrength, dosageform, therapeuticcategory, manufacturerid, productlogourl, unitprice, minorderquantity, schemedetails, availablequantity, isavailable, createdat, updatedat) FROM stdin;
\.


--
-- Data for Name: mproductdetails; Type: TABLE DATA; Schema: public; Owner: jayadithyapraneeth
--

COPY public.mproductdetails (productid, manufacturerid, productname, casnumber, drugstrength, dosageform, chemicalgrade, puritypercentage, unitprice, minorderquantity, availablequantity, availabilitystatus, leadtimedays, regulatorycertificates, createdat, updatedat) FROM stdin;
\.


--
-- Data for Name: orderhistory; Type: TABLE DATA; Schema: public; Owner: jayadithyapraneeth
--

COPY public.orderhistory (orderid, buyerid, date, status, orderitems, totalamount, updatedat, sellerrole) FROM stdin;
\.


--
-- Data for Name: returnedorders; Type: TABLE DATA; Schema: public; Owner: jayadithyapraneeth
--

COPY public.returnedorders (return_order_id, orderid, buyerid, sellerid, returneditems, reason, status, createdat, updatedat) FROM stdin;
\.


--
-- Data for Name: userdetails; Type: TABLE DATA; Schema: public; Owner: jayadithyapraneeth
--

COPY public.userdetails (userid, fullname, emailid, password_hash, phoneno, role, accountstatus, createdat, updated_at) FROM stdin;
\.


--
-- Name: bproductdetails_productid_seq; Type: SEQUENCE SET; Schema: public; Owner: jayadithyapraneeth
--

SELECT pg_catalog.setval('public.bproductdetails_productid_seq', 1, false);


--
-- Name: orders_orderid_seq; Type: SEQUENCE SET; Schema: public; Owner: jayadithyapraneeth
--

SELECT pg_catalog.setval('public.orders_orderid_seq', 1, false);


--
-- Name: returnedorders_return_order_id_seq; Type: SEQUENCE SET; Schema: public; Owner: jayadithyapraneeth
--

SELECT pg_catalog.setval('public.returnedorders_return_order_id_seq', 1, false);


--
-- Name: userdetails_userid_seq; Type: SEQUENCE SET; Schema: public; Owner: jayadithyapraneeth
--

SELECT pg_catalog.setval('public.userdetails_userid_seq', 1, false);


--
-- Name: batchdetails batchdetails_pkey; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.batchdetails
    ADD CONSTRAINT batchdetails_pkey PRIMARY KEY (supplierid, productid, batchnumber, unregisteredmanufacturername);


--
-- Name: bproductdetails bproductdetails_pkey; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.bproductdetails
    ADD CONSTRAINT bproductdetails_pkey PRIMARY KEY (productid);


--
-- Name: mproductdetails mproductdetails_pkey; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.mproductdetails
    ADD CONSTRAINT mproductdetails_pkey PRIMARY KEY (productid);


--
-- Name: orderhistory orders_pkey; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.orderhistory
    ADD CONSTRAINT orders_pkey PRIMARY KEY (orderid);


--
-- Name: returnedorders returnedorders_pkey; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.returnedorders
    ADD CONSTRAINT returnedorders_pkey PRIMARY KEY (return_order_id);


--
-- Name: userdetails uniquephoneno; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT uniquephoneno UNIQUE (phoneno);


--
-- Name: userdetails userdetails_emailid_key; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT userdetails_emailid_key UNIQUE (emailid);


--
-- Name: userdetails userdetails_pkey; Type: CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.userdetails
    ADD CONSTRAINT userdetails_pkey PRIMARY KEY (userid);


--
-- Name: orderhistory order_validation_trigger; Type: TRIGGER; Schema: public; Owner: jayadithyapraneeth
--

CREATE TRIGGER order_validation_trigger BEFORE INSERT OR UPDATE ON public.orderhistory FOR EACH ROW EXECUTE FUNCTION public.process_order_validation_routing();


--
-- Name: batchdetails batchdetails_manufacturerid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.batchdetails
    ADD CONSTRAINT batchdetails_manufacturerid_fkey FOREIGN KEY (manufacturerid) REFERENCES public.userdetails(userid);


--
-- Name: batchdetails batchdetails_supplierid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.batchdetails
    ADD CONSTRAINT batchdetails_supplierid_fkey FOREIGN KEY (supplierid) REFERENCES public.userdetails(userid);


--
-- Name: bproductdetails bproductdetails_manufacturerid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.bproductdetails
    ADD CONSTRAINT bproductdetails_manufacturerid_fkey FOREIGN KEY (manufacturerid) REFERENCES public.userdetails(userid) ON DELETE SET NULL;


--
-- Name: mproductdetails mproductdetails_manufacturerid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.mproductdetails
    ADD CONSTRAINT mproductdetails_manufacturerid_fkey FOREIGN KEY (manufacturerid) REFERENCES public.userdetails(userid);


--
-- Name: orderhistory orders_buyerid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.orderhistory
    ADD CONSTRAINT orders_buyerid_fkey FOREIGN KEY (buyerid) REFERENCES public.userdetails(userid);


--
-- Name: returnedorders returnedorders_buyerid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.returnedorders
    ADD CONSTRAINT returnedorders_buyerid_fkey FOREIGN KEY (buyerid) REFERENCES public.userdetails(userid);


--
-- Name: returnedorders returnedorders_orderid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.returnedorders
    ADD CONSTRAINT returnedorders_orderid_fkey FOREIGN KEY (orderid) REFERENCES public.orderhistory(orderid) ON DELETE CASCADE;


--
-- Name: returnedorders returnedorders_sellerid_fkey; Type: FK CONSTRAINT; Schema: public; Owner: jayadithyapraneeth
--

ALTER TABLE ONLY public.returnedorders
    ADD CONSTRAINT returnedorders_sellerid_fkey FOREIGN KEY (sellerid) REFERENCES public.userdetails(userid);


--
-- PostgreSQL database dump complete
--

\unrestrict xM85ohgKshCrSDuyvl04TZNqvh5LfaJ9iTzg3MeHGiGBdDgzd7S2i2wIykYxUgN

