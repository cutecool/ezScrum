package com.ezscrum.dao;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Date;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceUtils;

import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.PreparedQuery;
import com.ezscrum.util.DateUtil;

/**
 * Spring-managed abstract base DAO backed by HikariCP {@link DataSource} and {@link JdbcClient}.
 * Uses {@link DataSourceUtils} so all JDBC operations participate seamlessly in Spring {@code @Transactional} boundaries.
 *
 * @param <T> Returned domain object type
 * @param <K> Input domain object type for creation
 */
public abstract class AbstractDao<T, K> {

    private static final Logger baseLogger = LoggerFactory.getLogger(AbstractDao.class);

    protected final DataSource dataSource;
    protected final JdbcClient jdbcClient;

    @FunctionalInterface
    protected interface ResultSetMapper<R> {
        R map(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    protected interface PreparedStatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    protected interface ConnectionCallback<R> {
        R doInConnection(Connection conn) throws SQLException;
    }

    protected AbstractDao(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbcClient = JdbcClient.create(dataSource);
    }

    protected <R> R executeWithConnection(ConnectionCallback<R> action) throws DaoCheckException {
        Connection conn = null;
        try {
            conn = DataSourceUtils.getConnection(dataSource);
            return action.doInConnection(conn);
        } catch (CannotGetJdbcConnectionException ex) {
            throw new DaoCheckException(ex);
        } catch (SQLException ex) {
            throw new DaoCheckException(ex);
        } finally {
            if (conn != null) {
                DataSourceUtils.releaseConnection(conn, dataSource);
            }
        }
    }

    protected <R> R executeQuery(String sql, ResultSetMapper<R> mapper) throws DaoCheckException {
        return executeWithConnection(conn -> {
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                return mapper.map(rs);
            }
        });
    }

    protected <R> R executePreparedQuery(String sql, PreparedStatementBinder binder, ResultSetMapper<R> mapper)
            throws DaoCheckException {
        return executeWithConnection(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (binder != null) {
                    binder.bind(ps);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return mapper.map(rs);
                }
            }
        });
    }

    protected long executePreparedInsert(String sql, PreparedStatementBinder binder) throws DaoCheckException {
        return executeWithConnection(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                if (binder != null) {
                    binder.bind(ps);
                }
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getLong(1);
                    }
                }
                return 0L;
            }
        });
    }

    protected boolean executePreparedUpdate(String sql, PreparedStatementBinder binder) throws DaoCheckException {
        return executeWithConnection(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (binder != null) {
                    binder.bind(ps);
                }
                return ps.executeUpdate() > 0;
            }
        });
    }

    protected <R> R executeQuery(PreparedQuery query, ResultSetMapper<R> mapper) throws DaoCheckException {
        return executePreparedQuery(query.getSql(), query::bind, mapper);
    }

    protected long executeInsert(PreparedQuery query) throws DaoCheckException {
        return executePreparedInsert(query.getSql(), query::bind);
    }

    protected long executeInsertSafe(PreparedQuery query) {
        try {
            return executeInsert(query);
        } catch (DaoCheckException ex) {
            baseLogger.error("Failed to execute insert query: {}", query.getSql(), ex);
            return 0L;
        }
    }

    protected boolean executeUpdate(PreparedQuery query) throws DaoCheckException {
        return executePreparedUpdate(query.getSql(), query::bind);
    }

    protected boolean executeUpdateSafe(PreparedQuery query) {
        try {
            return executeUpdate(query);
        } catch (DaoCheckException ex) {
            baseLogger.error("Failed to execute update query: {}", query.getSql(), ex);
            return false;
        }
    }

    public abstract long create(K infoObject) throws DaoCheckException;

    public abstract T get(long id) throws DaoCheckException;

    public abstract boolean update(T dataObject) throws DaoCheckException;

    public abstract boolean delete(long id) throws DaoCheckException;

    protected Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long l) {
            return l;
        }
        if (value instanceof BigInteger bi) {
            return bi.longValue();
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        return Long.valueOf(value.toString());
    }

    protected Date toDate(java.sql.Date dbDate) {
        return DateUtil.convertDBDateToJavaDate(dbDate);
    }

    protected Date toDate(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }
        return new Date(timestamp.getTime());
    }

    protected String toDateString(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }
        Date date = new Date(timestamp.getTime());
        return DateUtil.dateToString(date);
    }
}
