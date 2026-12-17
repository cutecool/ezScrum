package com.ezscrum.dao.support;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.ezscrum.util.DateUtil;

/**
 * Parameterized MySQL query builder used by ported legacy DAOs.
 * Only builds {@link PreparedQuery} instances with bound parameters.
 */
public class MySQLQuerySet {

    public static final String ASC_ORDER = "ASC";
    public static final String DESC_ORDER = "DESC";

    private final List<String> paramInsertColumns = new ArrayList<>();
    private final List<Object> paramInsertValues = new ArrayList<>();
    private final List<String> paramConditions = new ArrayList<>();
    private final List<Object> paramConditionValues = new ArrayList<>();
    private final List<String> tableList = new ArrayList<>();
    private final List<String> leftJoinList = new ArrayList<>();
    private final List<String> crossJoinList = new ArrayList<>();
    private final List<String> rowList = new ArrayList<>();
    private String orderBy = "";
    private String orderDirection = ASC_ORDER;

    public void addResultRow(String rowName) {
        rowList.add(rowName);
    }

    private String quoteColumn(String name) {
        if (name.contains("`")) {
            return name;
        }
        if (name.contains(".")) {
            return "`" + name.replace(".", "`.`") + "`";
        }
        return "`" + name + "`";
    }

    private void addParamInsert(String name, Object rawValue) {
        paramInsertColumns.add(quoteColumn(name));
        paramInsertValues.add(rawValue);
    }

    public void addInsertValue(String name, String value) {
        addParamInsert(name, value);
    }

    public void addInsertValue(String name, int value) {
        addParamInsert(name, value);
    }

    public void addInsertValue(String name, double value) {
        addParamInsert(name, value);
    }

    public void addInsertValue(String name, Long value) {
        addParamInsert(name, value);
    }

    public void addInsertValue(String name, boolean value) {
        addParamInsert(name, value ? 1 : 0);
    }

    public void addInsertValue(String name, Boolean value) {
        boolean boolVal = value != null && value;
        addParamInsert(name, boolVal ? 1 : 0);
    }

    public void addInsertValue(String name, Date date) {
        addParamInsert(name, date == null ? null : DateUtil.converDateTimeToMySqlTime(date));
    }

    public void addTableName(String tableName) {
        tableList.add("`" + tableName + "`");
    }

    public void addLeftJoin(String tableName, String name1, String name2) {
        leftJoinList.add("`" + tableName + "` ON " + name1 + " = " + name2);
    }

    public void addCrossJoin(String tableName, String name1, String name2) {
        crossJoinList.add("`" + tableName + "` ON " + name1 + " = " + name2);
    }

    public void addCrossJoinMultiCondition(String tableName, String name1, String name2, String name3, String name4) {
        crossJoinList.add("`" + tableName + "` ON " + name1 + " = " + name2 + " and " + name3 + " = " + name4);
    }

    public void addNotNullCondition(String name) {
        paramConditions.add(quoteColumn(name) + " IS NOT NULL");
    }

    public void addNullCondition(String name) {
        paramConditions.add(quoteColumn(name) + " IS NULL");
    }

    public void addEqualCondition(String name, String value) {
        paramConditions.add(quoteColumn(name) + " = ?");
        paramConditionValues.add(value);
    }

    public void addEqualCondition(String name, long value) {
        paramConditions.add(quoteColumn(name) + " = ?");
        paramConditionValues.add(value);
    }

    public void addTextFieldEqualCondition(String name, String value) {
        paramConditions.add(quoteColumn(name) + " = ?");
        paramConditionValues.add(value);
    }

    public void setOrderBy(String name, String direction) {
        this.orderBy = name;
        this.orderDirection = direction;
    }

    public PreparedQuery getPreparedSelectQuery() {
        StringBuilder query = new StringBuilder();
        if (rowList.isEmpty()) {
            query.append("SELECT * FROM ").append(String.join(" JOIN ", tableList));
        } else {
            query.append("SELECT ").append(String.join(",", rowList))
                    .append(" FROM ").append(String.join(" JOIN ", tableList));
        }
        if (!leftJoinList.isEmpty()) {
            query.append(" LEFT JOIN ").append(String.join(" LEFT JOIN ", leftJoinList));
        }
        if (!crossJoinList.isEmpty()) {
            query.append(" CROSS JOIN ").append(String.join(" CROSS JOIN ", crossJoinList));
        }
        if (!paramConditions.isEmpty()) {
            query.append(" WHERE ").append(String.join(" AND ", paramConditions));
        }
        if (!orderBy.isEmpty()) {
            query.append(" ORDER BY `").append(orderBy).append("` ").append(orderDirection);
        }
        return new PreparedQuery(query.toString(), paramConditionValues);
    }

    public PreparedQuery getPreparedInsertQuery() {
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < paramInsertColumns.size(); i++) {
            if (i > 0) {
                placeholders.append(", ");
            }
            placeholders.append("?");
        }
        String sql = "INSERT INTO " + String.join(" JOIN ", tableList)
                + " (" + String.join(", ", paramInsertColumns)
                + ") VALUES (" + placeholders + ")";
        return new PreparedQuery(sql, paramInsertValues);
    }

    public PreparedQuery getPreparedUpdateQuery() {
        StringBuilder setClause = new StringBuilder();
        for (int i = 0; i < paramInsertColumns.size(); i++) {
            if (i > 0) {
                setClause.append(", ");
            }
            setClause.append(paramInsertColumns.get(i)).append(" = ?");
        }
        StringBuilder sql = new StringBuilder();
        sql.append("UPDATE ").append(String.join(" JOIN ", tableList)).append(" SET ").append(setClause);
        if (!paramConditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", paramConditions));
        }
        List<Object> params = new ArrayList<>(paramInsertValues.size() + paramConditionValues.size());
        params.addAll(paramInsertValues);
        params.addAll(paramConditionValues);
        return new PreparedQuery(sql.toString(), params);
    }

    public PreparedQuery getPreparedDeleteQuery() {
        StringBuilder sql = new StringBuilder();
        sql.append("DELETE FROM ").append(String.join(" JOIN ", tableList));
        if (!paramConditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", paramConditions));
        }
        return new PreparedQuery(sql.toString(), paramConditionValues);
    }
}
