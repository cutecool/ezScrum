package com.ezscrum.dao.support;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Immutable holder for a parameterized SQL query and its bound parameter values.
 */
public class PreparedQuery {

    private final String sql;
    private final List<Object> parameters;

    public PreparedQuery(String sql, List<Object> parameters) {
        this.sql = sql;
        this.parameters = parameters == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(parameters));
    }

    public String getSql() {
        return sql;
    }

    public List<Object> getParameters() {
        return parameters;
    }

    public void bind(PreparedStatement ps) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            Object value = parameters.get(i);
            int index = i + 1;
            if (value == null) {
                ps.setNull(index, Types.NULL);
            } else if (value instanceof String s) {
                ps.setString(index, s);
            } else if (value instanceof Long l) {
                ps.setLong(index, l);
            } else if (value instanceof Integer n) {
                ps.setInt(index, n);
            } else if (value instanceof Double d) {
                ps.setDouble(index, d);
            } else if (value instanceof Boolean b) {
                ps.setInt(index, b ? 1 : 0);
            } else if (value instanceof Timestamp ts) {
                ps.setTimestamp(index, ts);
            } else if (value instanceof Date date) {
                ps.setTimestamp(index, new Timestamp(date.getTime()));
            } else if (value instanceof byte[] bytes) {
                ps.setBytes(index, bytes);
            } else {
                ps.setObject(index, value);
            }
        }
    }
}
