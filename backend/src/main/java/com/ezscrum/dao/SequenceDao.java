package com.ezscrum.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.consts.SequenceFieldConsts;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.SequenceObject;

@Repository
public class SequenceDao extends AbstractDao<SequenceObject, SequenceObject> {

    public SequenceDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public long create(SequenceObject infoObject) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(SequenceFieldConsts.PROJECT_ID, infoObject.getProjectId());
        valueSet.addInsertValue(SequenceFieldConsts.RELEASE_ID, infoObject.getReleaseIndex());
        valueSet.addInsertValue(SequenceFieldConsts.SPRINT_ID, infoObject.getSprintIndex());
        valueSet.addInsertValue(SequenceFieldConsts.ISSUE_ID, infoObject.getIssueIndex());
        valueSet.addInsertValue(SequenceFieldConsts.TAG_ID, infoObject.getTagIndex());
        valueSet.addInsertValue(SequenceFieldConsts.INCREMENT, infoObject.getIncrement());
        return executeInsert(valueSet.getPreparedInsertQuery());
    }

    @Override
    public SequenceObject get(long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(SequenceFieldConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            if (result.next()) {
                SequenceObject sequence = new SequenceObject();
                sequence.setProjectId(result.getLong(SequenceFieldConsts.PROJECT_ID));
                sequence.setReleaseIndex(result.getLong(SequenceFieldConsts.RELEASE_ID));
                sequence.setSprintIndex(result.getLong(SequenceFieldConsts.SPRINT_ID));
                sequence.setIssueIndex(result.getLong(SequenceFieldConsts.ISSUE_ID));
                sequence.setTagIndex(result.getLong(SequenceFieldConsts.TAG_ID));
                sequence.setIncrement(result.getLong(SequenceFieldConsts.INCREMENT));
                return sequence;
            }
            return null;
        });
    }

    private long getCurrentSequenceValue(long projectId, String columnName) throws DaoCheckException {
        String sql = "SELECT `" + columnName + "` FROM `" + SequenceFieldConsts.TABLE_NAME
                + "` WHERE `" + SequenceFieldConsts.PROJECT_ID + "` = ?";
        return executePreparedQuery(sql, ps -> ps.setLong(1, projectId), result -> {
            if (result.next()) {
                return result.getLong(1);
            }
            return 0L;
        });
    }

    private long increaseSequenceValue(long projectId, String columnName) throws DaoCheckException {
        String selectSql = "SELECT `" + columnName + "`, `" + SequenceFieldConsts.INCREMENT
                + "` FROM `" + SequenceFieldConsts.TABLE_NAME
                + "` WHERE `" + SequenceFieldConsts.PROJECT_ID + "` = ? FOR UPDATE";
        String updateSql = "UPDATE `" + SequenceFieldConsts.TABLE_NAME
                + "` SET `" + columnName + "` = ? WHERE `" + SequenceFieldConsts.PROJECT_ID + "` = ?";
        return executeWithConnection(conn -> {
            long nextValue;
            try (PreparedStatement selectPs = conn.prepareStatement(selectSql)) {
                selectPs.setLong(1, projectId);
                try (ResultSet rs = selectPs.executeQuery()) {
                    if (!rs.next()) {
                        return 0L;
                    }
                    nextValue = rs.getLong(1) + rs.getLong(2);
                }
            }
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setLong(1, nextValue);
                updatePs.setLong(2, projectId);
                updatePs.executeUpdate();
            }
            return nextValue;
        });
    }

    public long getCurrentReleaseId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceFieldConsts.RELEASE_ID);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseReleaseId(long projectId) throws DaoCheckException {
        return increaseSequenceValue(projectId, SequenceFieldConsts.RELEASE_ID);
    }

    public long getCurrentSprintId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceFieldConsts.SPRINT_ID);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseSprintId(long projectId) throws DaoCheckException {
        return increaseSequenceValue(projectId, SequenceFieldConsts.SPRINT_ID);
    }

    public long getCurrentIssueId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceFieldConsts.ISSUE_ID);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseIssueId(long projectId) throws DaoCheckException {
        return increaseSequenceValue(projectId, SequenceFieldConsts.ISSUE_ID);
    }

    public long getCurrentTagId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceFieldConsts.TAG_ID);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseTagId(long projectId) throws DaoCheckException {
        return increaseSequenceValue(projectId, SequenceFieldConsts.TAG_ID);
    }

    @Override
    public boolean update(SequenceObject dataObject) throws DaoCheckException {
        throw new DaoCheckException("Function not support");
    }

    @Override
    public boolean delete(long id) throws DaoCheckException {
        throw new DaoCheckException("Function not support");
    }
}
