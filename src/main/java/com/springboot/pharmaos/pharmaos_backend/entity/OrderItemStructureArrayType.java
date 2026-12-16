package com.springboot.pharmaos.pharmaos_backend.entity;

import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;
import org.hibernate.type.descriptor.WrapperOptions;
import org.postgresql.util.PGobject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Array;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrderItemStructureArrayType
        implements UserType<List<OrderItemStructure>> {

    @Override
    public int getSqlType() {
        return Types.ARRAY;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Class<List<OrderItemStructure>> returnedClass() {
        return (Class<List<OrderItemStructure>>) (Class<?>) List.class;
    }

    @Override
    public List<OrderItemStructure> nullSafeGet(
            ResultSet rs,
            int position,
            WrapperOptions options
    ) throws SQLException {

        Array sqlArray = rs.getArray(position);

        if (sqlArray == null) {
            return null;
        }

        try {
            Object[] elements = (Object[]) sqlArray.getArray();
            List<OrderItemStructure> result = new ArrayList<>();

            for (Object element : elements) {
                if (element == null) {
                    result.add(null);
                    continue;
                }

                String compositeValue;

                if (element instanceof PGobject pgObject) {
                    compositeValue = pgObject.getValue();
                } else {
                    compositeValue = element.toString();
                }

                result.add(parseComposite(compositeValue));
            }

            return result;
        } finally {
            sqlArray.free();
        }
    }

    @Override
    public void nullSafeSet(
            PreparedStatement st,
            List<OrderItemStructure> value,
            int position,
            WrapperOptions options
    ) throws SQLException {

        if (value == null) {
            st.setNull(position, Types.ARRAY);
            return;
        }

        PGobject[] pgElements = new PGobject[value.size()];

        for (int i = 0; i < value.size(); i++) {
            OrderItemStructure item = value.get(i);

            if (item == null) {
                pgElements[i] = null;
                continue;
            }

            if (item.getQuantity() == null ||
                    item.getUnitprice() == null ||
                    item.getProductid() == null) {
                throw new SQLException(
                        "Order item quantity, unit price and product ID cannot be null"
                );
            }

            PGobject composite = new PGobject();
            composite.setType("orderitemstructure");

            String productId = item.getProductid()
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"");

            String compositeValue = String.format(
                    "(%d,%s,\"%s\")",
                    item.getQuantity(),
                    item.getUnitprice().toPlainString(),
                    productId
            );

            composite.setValue(compositeValue);
            pgElements[i] = composite;
        }

        java.sql.Array sqlArray = st.getConnection()
                .createArrayOf("orderitemstructure", pgElements);

        st.setArray(position, sqlArray);
    }

    private OrderItemStructure parseComposite(String value) {

        // PostgreSQL composite text representation: (quantity,unitprice,productid)
        String content = value.substring(1, value.length() - 1);
        String[] fields = content.split(",", -1);

        if (fields.length != 3) {
            throw new IllegalArgumentException(
                    "Invalid orderitemstructure value: " + value
            );
        }

        OrderItemStructure item = new OrderItemStructure();
        item.setQuantity(Integer.valueOf(fields[0]));
        item.setUnitprice(new BigDecimal(fields[1]));
        item.setProductid(fields[2]);

        return item;
    }

    @Override
    public boolean equals(
            List<OrderItemStructure> x,
            List<OrderItemStructure> y
    ) {
        return Objects.equals(x, y);
    }

    @Override
    public int hashCode(List<OrderItemStructure> value) {
        return Objects.hashCode(value);
    }

    @Override
    public boolean isMutable() {
        return true;
    }

    @Override
    public Serializable disassemble(List<OrderItemStructure> value) {
        return value == null ? null : new ArrayList<>(value);
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<OrderItemStructure> assemble(
            Serializable cached,
            Object owner
    ) {
        return cached == null
                ? null
                : new ArrayList<>((List<OrderItemStructure>) cached);
    }

    @Override
    public List<OrderItemStructure> replace(
            List<OrderItemStructure> detached,
            List<OrderItemStructure> managed,
            Object owner
    ) {
        return deepCopy(detached);
    }

    @Override
    public List<OrderItemStructure> deepCopy(
            List<OrderItemStructure> value
    ) {
        if (value == null) {
            return null;
        }

        List<OrderItemStructure> copy = new ArrayList<>();

        for (OrderItemStructure item : value) {
            if (item == null) {
                copy.add(null);
                continue;
            }

            OrderItemStructure cloned = new OrderItemStructure();
            cloned.setQuantity(item.getQuantity());
            cloned.setUnitprice(item.getUnitprice());
            cloned.setProductid(item.getProductid());

            copy.add(cloned);
        }

        return copy;
    }

}
