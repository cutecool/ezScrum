package ntut.csie.ezScrum.issue.sql.service.internal;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.core.PreparedQuery;
import ntut.csie.ezScrum.issue.sql.service.tool.IValue;
import ntut.csie.ezScrum.util.DateUtil;

public class MySQLQuerySet implements IQueryValueSet {

	List<IValue> _list;
	List<String> _conditionList;
	List<String> _paramInsertColumns;
	List<Object> _paramInsertValues;
	List<String> _paramConditions;
	List<Object> _paramConditionValues;
	List<String> _tableList;
	List<String> _leftJoinList;
	List<String> _crossJoinList;
	List<String> _rowList;
	String _orderBy = "";
	String _orderDirection = ASC_ORDER;

	public MySQLQuerySet() {
		_list = new ArrayList<>();
		_conditionList = new ArrayList<>();
		_paramInsertColumns = new ArrayList<>();
		_paramInsertValues = new ArrayList<>();
		_paramConditions = new ArrayList<>();
		_paramConditionValues = new ArrayList<>();
		_tableList = new ArrayList<>();
		_leftJoinList = new ArrayList<>();
		_crossJoinList = new ArrayList<>();
		_rowList = new ArrayList<>();
	}

	// 增加要搜尋的Row，如果都沒有的話，就會取出所有的Row
	public void addResultRow(String rowName)
	{
		_rowList.add(rowName);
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
		_paramInsertColumns.add(quoteColumn(name));
		_paramInsertValues.add(rawValue);
	}

	@Override
	public void addInsertValue(IValue value) {
		_list.add(value);
		String raw = value.getValue();
		if (raw != null && raw.length() >= 2 && raw.startsWith("'") && raw.endsWith("'")) {
			raw = raw.substring(1, raw.length() - 1);
		}
		addParamInsert(value.getName(), "NULL".equals(raw) ? null : raw);
	}

	@Override
	public String getColumns() {
		StringBuffer columns = new StringBuffer();
		// 列出所有Value的Name,因為Name代表欄位
		Iterator<IValue> iter = _list.iterator();

		// 判斷是否有元素要取得
		if (_list.isEmpty()) {
			return columns.toString();
		} else {
			columns.append(iter.next().getName());
		}

		// 如果還有其他的要附加上去 , 就必須在之前加個 ","
		while (iter.hasNext()) {
			columns.append(", " + iter.next().getName());
		}

		return columns.toString();
	}

	@Override
	public void addInsertValue(String name, String value) {
		_list.add(new QueryValue(name, format(value)));
		addParamInsert(name, value);
	}
	
	public void addInsertValue(String name, int value) {
		_list.add(new QueryValue(name, format(String.valueOf(value))));
		addParamInsert(name, value);
	}

	@Override
	public void addInsertValue(String name, double value) {
		_list.add(new QueryValue(name, format(String.valueOf(value))));
		addParamInsert(name, value);
	}
	
	public void addInsertValue(String name, Long value) {
		String valueStr = (value == null ? null : String.valueOf(value));
		_list.add(new QueryValue(name, format(valueStr)));
		addParamInsert(name, value);
	}
	
	public void addInsertValue(String name, boolean value) {
		_list.add(new QueryValue(name, format(String.valueOf(value ? 1 : 0))));
		addParamInsert(name, value ? 1 : 0);
	}
	
	public void addInsertValue(String name, Boolean value) {
		boolean boolVal = value != null && value.booleanValue();
		_list.add(new QueryValue(name, format(String.valueOf(boolVal ? 1 : 0))));
		addParamInsert(name, boolVal ? 1 : 0);
	}
	
	public void addInsertValue(String name, Date date) {
		String formatted = toDateTimeFormat(date);
		_list.add(new QueryValue(name, formatted));
		addParamInsert(name, formatted);
	}

	@Override
	public String getColumnValues() {
		StringBuffer columnValues = new StringBuffer();
		// 列出所有Value的Name,因為Name代表欄位
		Iterator<IValue> iter = _list.iterator();

		// 判斷是否有元素要取得
		if (_list.isEmpty()) {
			return columnValues.toString();
		} else {
			columnValues.append(iter.next().getValue());
		}

		// 如果還有其他的要附加上去 , 就必須在之前加個 ","
		while (iter.hasNext()) {
			columnValues.append(", " + iter.next().getValue());
		}

		return columnValues.toString();
	}

	/*
	 * left join by field
	 * Example: Select A Left Join B On A.f1 = B.f1
	 * 
	 * by chiachi
	 */
	@Override
	public void addLeftJoin(String tableName, String name1, String name2) {
		this._leftJoinList.add("`" + tableName + "` ON " + name1 + " = " + name2);
	}
	
	public void addCrossJoin(String tableName, String name1, String name2) {
		this._crossJoinList.add("`" + tableName + "` ON " + name1 + " = " + name2);
	}
	
	public void addCrossJoinMultiCondition(String tableName, String name1, String name2, String name3, String name4) {
		this._crossJoinList.add("`" + tableName + "` ON " + name1 + " = " + name2 + " and " + name3 + " = " + name4);
	}

	public void addNotNullCondition(String name) {
		String quoted = quoteColumn(name);
		this._conditionList.add(quoted + " IS NOT NULL");
		this._paramConditions.add(quoted + " IS NOT NULL");
	}
	
	public void addNullCondition(String name) {
		String quoted = quoteColumn(name);
		this._conditionList.add(quoted + " IS NULL");
		this._paramConditions.add(quoted + " IS NULL");
	}

	@Override
	public void addEqualCondition(String name, String value) {
		String quoted = quoteColumn(name);
		this._conditionList.add(String.format("%s = %s", quoted, value));
		this._paramConditions.add(quoted + " = ?");
		this._paramConditionValues.add(value);
	}
	
	public void addEqualCondition(String name, long value) {
		String quoted = quoteColumn(name);
		this._conditionList.add(String.format("%s = %d", quoted, value));
		this._paramConditions.add(quoted + " = ?");
		this._paramConditionValues.add(value);
	}

	public void addLessCondition(String name, String value) {
		String quoted = quoteColumn(name);
		this._conditionList.add(quoted + " < " + value);
		this._paramConditions.add(quoted + " < ?");
		this._paramConditionValues.add(value);
	}

	public void addBigCondition(String name, String value) {
		String quoted = quoteColumn(name);
		this._conditionList.add(quoted + " > " + value);
		this._paramConditions.add(quoted + " > ?");
		this._paramConditionValues.add(value);
	}
	
	@Override
	public void addTextFieldEqualCondition(String name, String value) {
		String quoted = quoteColumn(name);
		this._conditionList.add(quoted + " = '" + format(value) + "'");
		this._paramConditions.add(quoted + " = ?");
		this._paramConditionValues.add(value);
	}

	@Override
	public void addFieldEqualCondition(String name1, String name2) {
		this._conditionList.add(name1 + " = " + name2);
		this._paramConditions.add(name1 + " = " + name2);
	}

	@Override
	public void addLikeCondition(String name, String value) {
		String quoted = quoteColumn(name);
		this._conditionList.add(quoted + " LIKE '" + value + "'");
		this._paramConditions.add(quoted + " LIKE ?");
		this._paramConditionValues.add(value);
	}

	@Override
	public String getConditions() {
		StringBuffer conditions = new StringBuffer();
		// 列出所有Value的Name,因為Name代表欄位
		Iterator<String> iter = _conditionList.iterator();

		// 判斷是否有元素要取得
		if (_conditionList.isEmpty()) {
			return conditions.toString();
		} else {
			conditions.append(iter.next());
		}

		// 如果還有其他的要附加上去 , 就必須在之前加個 "AND"
		while (iter.hasNext()) {
			conditions.append(" AND " + iter.next());
		}

		return conditions.toString();
	}

	@Override
	public void addTableName(String tableName) {
		this._tableList.add("`" + tableName + "`");
	}

	public void joinTableName(String joinName, String on)
	{
		this._tableList.add(joinName + " on " + on);
	}

	@Override
	public String getTableNames() {
		StringBuffer tableNames = new StringBuffer();
		// 列出所有Value的Name,因為Name代表欄位
		Iterator<String> iter = _tableList.iterator();

		// 判斷是否有元素要取得
		if (_tableList.isEmpty()) {
			return tableNames.toString();
		} else {
			tableNames.append(iter.next());
		}

		// 如果還有其他的要附加上去 , 就必須在之前加個 "AND"
		while (iter.hasNext()) {
			tableNames.append(" join " + iter.next());
		}

		return tableNames.toString();
	}

	@Override
	public String getLeftJoins() {
		StringBuffer leftJoins = new StringBuffer();

		// 列出所有Value的Name,因為Name代表欄位
		Iterator<String> iter = _leftJoinList.iterator();

		// 判斷是否有元素要取得
		if (_leftJoinList.size() == 0) {
			return leftJoins.toString();
		} else {
			leftJoins.append(iter.next());
		}

		// 如果還有其他的要附加上去 , 就必須在之前加個 "Left Join"
		while (iter.hasNext()) {
			leftJoins.append(" Left Join " + iter.next());
		}

		return leftJoins.toString();

	}
	
	public String getCrossJoins() {
		StringBuffer crossJoins = new StringBuffer();
		
		// 列出所有Value的Name,因為Name代表欄位
		Iterator<String> iter = _crossJoinList.iterator();
		
		// 判斷是否有元素要取得
		if (_crossJoinList.size() == 0) {
			return crossJoins.toString();
		} else {
			crossJoins.append(iter.next());
		}
		
		// 如果還有其他的要附加上去 , 就必須在之前加個 "cross Join"
		while (iter.hasNext()) {
			crossJoins.append(" cross join " + iter.next());
		}
		
		return crossJoins.toString();
		
	}

	@Override
	public String getColumnsAndValues() {
		StringBuffer modifyValue = new StringBuffer();
		// 列出所有Value的Name,因為Name代表欄位
		Iterator<IValue> iter = _list.iterator();

		// 判斷是否有元素要取得
		if (_list.size() == 0) {
			return modifyValue.toString();
		} else {
			IValue value = iter.next();
			modifyValue.append(value.getName() + " = " + value.getValue());
		}

		// 如果還有其他的要附加上去 , 就必須在之前加個 ","
		while (iter.hasNext()) {
			IValue value = iter.next();
			modifyValue.append(", " + value.getName() + " = "
			        + value.getValue());
		}

		return modifyValue.toString();
	}

	@Override
	public String getSelectQuery() {
		StringBuffer query = new StringBuffer();

		if (_rowList.isEmpty())
		{
			query.append("SELECT * FROM " + getTableNames());
		}
		else
		{
			query.append("SELECT ");
			for (String rowName : _rowList)
			{
				query.append(rowName + ",");
			}
			// 刪除最後一個逗點
			query.deleteCharAt(query.length() - 1);
			query.append(" FROM " + getTableNames());
		}

		if (this._leftJoinList.size() != 0) query.append(" LEFT JOIN " + getLeftJoins());
		if (this._crossJoinList.size() != 0) query.append(" CROSS JOIN " + getCrossJoins());
		if (this._conditionList.size() != 0) query.append(" WHERE " + getConditions());
		if (!this._orderBy.equals("")) query.append(" ORDER BY `" + this._orderBy + "` " + this._orderDirection);
		return query.toString();
	}

	@Override
	public String getInsertQuery() {
		return "INSERT INTO " + getTableNames() + " ( " + this.getColumns()
		        + " ) VALUES ( " + this.getColumnValues() + " )";
	}

	@Override
	public String getUpdateQuery() {
		return "UPDATE " + this.getTableNames() + " SET "
		        + this.getColumnsAndValues() + " WHERE " + this.getConditions();
	}

	@Override
	public String getDeleteQuery() {
		return "DELETE FROM " + this.getTableNames() + " WHERE " + this.getConditions();
	}

	private String getParamConditionsSql() {
		return String.join(" AND ", _paramConditions);
	}

	@Override
	public PreparedQuery getPreparedSelectQuery() {
		StringBuilder query = new StringBuilder();
		if (_rowList.isEmpty()) {
			query.append("SELECT * FROM ").append(getTableNames());
		} else {
			query.append("SELECT ").append(String.join(",", _rowList)).append(" FROM ").append(getTableNames());
		}
		if (!_leftJoinList.isEmpty()) {
			query.append(" LEFT JOIN ").append(getLeftJoins());
		}
		if (!_crossJoinList.isEmpty()) {
			query.append(" CROSS JOIN ").append(getCrossJoins());
		}
		if (!_paramConditions.isEmpty()) {
			query.append(" WHERE ").append(getParamConditionsSql());
		}
		if (!_orderBy.isEmpty()) {
			query.append(" ORDER BY `").append(_orderBy).append("` ").append(_orderDirection);
		}
		return new PreparedQuery(query.toString(), _paramConditionValues);
	}

	@Override
	public PreparedQuery getPreparedInsertQuery() {
		StringBuilder placeholders = new StringBuilder();
		for (int i = 0; i < _paramInsertColumns.size(); i++) {
			if (i > 0) {
				placeholders.append(", ");
			}
			placeholders.append("?");
		}
		String sql = "INSERT INTO " + getTableNames() + " ("
				+ String.join(", ", _paramInsertColumns)
				+ ") VALUES (" + placeholders + ")";
		return new PreparedQuery(sql, _paramInsertValues);
	}

	@Override
	public PreparedQuery getPreparedUpdateQuery() {
		StringBuilder setClause = new StringBuilder();
		for (int i = 0; i < _paramInsertColumns.size(); i++) {
			if (i > 0) {
				setClause.append(", ");
			}
			setClause.append(_paramInsertColumns.get(i)).append(" = ?");
		}
		StringBuilder sql = new StringBuilder();
		sql.append("UPDATE ").append(getTableNames()).append(" SET ").append(setClause);
		if (!_paramConditions.isEmpty()) {
			sql.append(" WHERE ").append(getParamConditionsSql());
		}
		List<Object> params = new ArrayList<>(_paramInsertValues.size() + _paramConditionValues.size());
		params.addAll(_paramInsertValues);
		params.addAll(_paramConditionValues);
		return new PreparedQuery(sql.toString(), params);
	}

	@Override
	public PreparedQuery getPreparedDeleteQuery() {
		StringBuilder sql = new StringBuilder();
		sql.append("DELETE FROM ").append(getTableNames());
		if (!_paramConditions.isEmpty()) {
			sql.append(" WHERE ").append(getParamConditionsSql());
		}
		return new PreparedQuery(sql.toString(), _paramConditionValues);
	}

	@Override
	public void clear() {
		this._list.clear();
		this._conditionList.clear();
		this._paramInsertColumns.clear();
		this._paramInsertValues.clear();
		this._paramConditions.clear();
		this._paramConditionValues.clear();
		this._tableList.clear();
		this._leftJoinList.clear();
		this._crossJoinList.clear();
		this._rowList.clear();
		_orderBy = "";
	}

	@Override
	public void setOrderBy(String name, String desc) {
		this._orderBy = name;
		this._orderDirection = desc;
	}

	private String format(String query) {
		if (query == null) return query;
		query = query.replace("\\\\", "\\\\\\\\");
		query = query.replace("\"", "\\\"");
		query = query.replace("'", "\\\\\'");  //  ' -> \'
		return query;
	}
	
	private String toDateTimeFormat(Date date) {
		if (date == null) return null;
		return DateUtil.converDateTimeToMySqlTime(date);
	}

	@Override
	public void addLikeConditionXtable(String name, String value) {
		this._conditionList.add(name + " LIKE '" + value + "'");
		this._paramConditions.add(name + " LIKE ?");
		this._paramConditionValues.add(value);
	}

	// 取得最大值
	public String getMaxQuery(String tableName, String column) {
		return "SELECT MAX(" + column + ") FROM " + tableName;
	}
}
