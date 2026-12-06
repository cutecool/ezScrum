package ntut.csie.ezScrum.issue.sql.service.core;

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
			} else if (value instanceof String) {
				ps.setString(index, (String) value);
			} else if (value instanceof Long) {
				ps.setLong(index, (Long) value);
			} else if (value instanceof Integer) {
				ps.setInt(index, (Integer) value);
			} else if (value instanceof Double) {
				ps.setDouble(index, (Double) value);
			} else if (value instanceof Boolean) {
				ps.setInt(index, ((Boolean) value) ? 1 : 0);
			} else if (value instanceof Timestamp) {
				ps.setTimestamp(index, (Timestamp) value);
			} else if (value instanceof Date) {
				ps.setTimestamp(index, new Timestamp(((Date) value).getTime()));
			} else if (value instanceof byte[]) {
				ps.setBytes(index, (byte[]) value);
			} else {
				ps.setObject(index, value);
			}
		}
	}
}
