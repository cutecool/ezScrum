package com.ezscrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.consts.ReleaseFieldConsts;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.ReleaseObject;

@Repository
public class ReleaseDao extends AbstractDao<ReleaseObject, ReleaseObject> {

    private final SequenceDao sequenceDao;

    public ReleaseDao(DataSource dataSource, SequenceDao sequenceDao) {
        super(dataSource);
        this.sequenceDao = sequenceDao;
    }

    @Override
    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(ReleaseObject release) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long releaseId = sequenceDao.increaseReleaseId(release.getProjectId());

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(ReleaseFieldConsts.RELEASE_ID, releaseId);
        valueSet.addInsertValue(ReleaseFieldConsts.NAME, release.getName());
        valueSet.addInsertValue(ReleaseFieldConsts.DESCRIPTION, release.getDescription());
        valueSet.addInsertValue(ReleaseFieldConsts.START_DATE, release.getStartDateString());
        valueSet.addInsertValue(ReleaseFieldConsts.END_DATE, release.getEndDateString());
        valueSet.addInsertValue(ReleaseFieldConsts.PROJECT_ID, release.getProjectId());
        valueSet.addInsertValue(ReleaseFieldConsts.CREATE_TIME, currentTime);
        valueSet.addInsertValue(ReleaseFieldConsts.UPDATE_TIME, currentTime);

        return executeInsert(valueSet.getPreparedInsertQuery());
    }

    @Override
    public ReleaseObject get(long id) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ReleaseFieldConsts.ID, id);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            if (result.next()) {
                return convert(result);
            }
            return null;
        });
    }

    @Override
    public boolean update(ReleaseObject release) {
        long updateTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(ReleaseFieldConsts.NAME, release.getName());
        valueSet.addInsertValue(ReleaseFieldConsts.DESCRIPTION, release.getDescription());
        valueSet.addInsertValue(ReleaseFieldConsts.START_DATE, release.getStartDateString());
        valueSet.addInsertValue(ReleaseFieldConsts.END_DATE, release.getEndDateString());
        valueSet.addInsertValue(ReleaseFieldConsts.UPDATE_TIME, updateTime);
        valueSet.addEqualCondition(ReleaseFieldConsts.ID, release.getId());

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    public boolean delete(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ReleaseFieldConsts.ID, id);

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public List<ReleaseObject> getReleasesByProjectId(long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ReleaseFieldConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<ReleaseObject> releases = new ArrayList<>();
            while (result.next()) {
                releases.add(convert(result));
            }
            return releases;
        });
    }

    private ReleaseObject convert(ResultSet result) throws SQLException {
        ReleaseObject release = new ReleaseObject();
        release.setId(result.getLong(ReleaseFieldConsts.ID))
                .setReleaseId(result.getLong(ReleaseFieldConsts.RELEASE_ID))
                .setProjectId(result.getLong(ReleaseFieldConsts.PROJECT_ID))
                .setName(result.getString(ReleaseFieldConsts.NAME))
                .setDescription(result.getString(ReleaseFieldConsts.DESCRIPTION))
                .setStartDate(toDateString(result.getTimestamp(ReleaseFieldConsts.START_DATE)))
                .setDueDate(toDateString(result.getTimestamp(ReleaseFieldConsts.END_DATE)))
                .setCreateTime(result.getLong(ReleaseFieldConsts.CREATE_TIME))
                .setUpdateTime(result.getLong(ReleaseFieldConsts.UPDATE_TIME));
        return release;
    }
}
