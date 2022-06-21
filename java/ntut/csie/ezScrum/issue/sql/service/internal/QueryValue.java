package ntut.csie.ezScrum.issue.sql.service.internal;

import ntut.csie.ezScrum.issue.sql.service.tool.IValue;

public class QueryValue implements IValue {

	String name;
	String value;

	public QueryValue(String name, String value) {
		this.name = name;
		this.value = value;
	}

	@Override
	public String getName() {
		return String.format("`%s`", name);
	}

	@Override
	public String getValue() {
		if (isSQLKeyWord())
			return value;
		else if (value == null)
			return null;
		else
			return String.format("'%s'", value);
	}

	private boolean isSQLKeyWord() {
		if (value == null)
			return false;
		return value.equals("NOW()");
	}

}
