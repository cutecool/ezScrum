package com.ezscrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.consts.IssuePartnerRelationConsts;
import com.ezscrum.dao.consts.TaskFieldConsts;
import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.enums.TaskStatus;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.TaskObject;

@Repository
public class TaskDao extends AbstractDao<TaskObject, TaskObject> {

    private final SequenceDao sequenceDao;

    public TaskDao(DataSource dataSource, SequenceDao sequenceDao) {
        super(dataSource);
        this.sequenceDao = sequenceDao;
    }

    @Override
    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(TaskObject task) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long taskId = sequenceDao.increaseIssueId(task.getProjectId());

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(TaskFieldConsts.TASK_ID, taskId);
        valueSet.addInsertValue(TaskFieldConsts.NAME, task.getName());
        valueSet.addInsertValue(TaskFieldConsts.HANDLER, task.getHandlerId() > 0 ? task.getHandlerId() : null);
        valueSet.addInsertValue(TaskFieldConsts.ESTIMATION, task.getEstimate());
        valueSet.addInsertValue(TaskFieldConsts.REMAIN, task.getRemains());
        valueSet.addInsertValue(TaskFieldConsts.ACTUAL, task.getActual());
        valueSet.addInsertValue(TaskFieldConsts.NOTES, task.getNotes());
        TaskStatus status = task.getStatus() != null ? task.getStatus() : TaskStatus.UNCHECK;
        valueSet.addInsertValue(TaskFieldConsts.STATUS, status.getName());
        valueSet.addInsertValue(TaskFieldConsts.PROJECT_ID, task.getProjectId());
        valueSet.addInsertValue(TaskFieldConsts.STORY_ID, normalizeStoryId(task.getStoryId()));
        valueSet.addInsertValue(TaskFieldConsts.CREATE_TIME, currentTime);
        valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, currentTime);

        return executeInsert(valueSet.getPreparedInsertQuery());
    }

    @Override
    public TaskObject get(long id) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TaskFieldConsts.ID, id);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            if (result.next()) {
                return convert(result);
            }
            return null;
        });
    }

    @Override
    public boolean update(TaskObject task) {
        long updateTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(TaskFieldConsts.NAME, task.getName());
        valueSet.addInsertValue(TaskFieldConsts.HANDLER, task.getHandlerId() > 0 ? task.getHandlerId() : null);
        valueSet.addInsertValue(TaskFieldConsts.ESTIMATION, task.getEstimate());
        valueSet.addInsertValue(TaskFieldConsts.REMAIN, task.getRemains());
        valueSet.addInsertValue(TaskFieldConsts.ACTUAL, task.getActual());
        valueSet.addInsertValue(TaskFieldConsts.NOTES, task.getNotes());
        TaskStatus status = task.getStatus() != null ? task.getStatus() : TaskStatus.UNCHECK;
        valueSet.addInsertValue(TaskFieldConsts.STATUS, status.getName());
        valueSet.addInsertValue(TaskFieldConsts.STORY_ID, normalizeStoryId(task.getStoryId()));
        valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, updateTime);
        valueSet.addEqualCondition(TaskFieldConsts.ID, task.getId());

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    public boolean delete(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TaskFieldConsts.ID, id);

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public List<TaskObject> getTasksByStoryId(long id) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TaskFieldConsts.STORY_ID, id);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<TaskObject> tasks = new ArrayList<>();
            while (result.next()) {
                tasks.add(convert(result));
            }
            return tasks;
        });
    }

    public List<TaskObject> getTasksWithoutStory(long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
        valueSet.addNullCondition(TaskFieldConsts.STORY_ID);
        valueSet.addEqualCondition(TaskFieldConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<TaskObject> tasks = new ArrayList<>();
            while (result.next()) {
                tasks.add(convert(result));
            }
            return tasks;
        });
    }

    public List<Long> getPartnersIdOfTask(long id) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, id);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
        valueSet.setOrderBy(IssuePartnerRelationConsts.ID, MySQLQuerySet.ASC_ORDER);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<Long> partnersId = new ArrayList<>();
            while (result.next()) {
                partnersId.add(result.getLong(IssuePartnerRelationConsts.ACCOUNT_ID));
            }
            return partnersId;
        });
    }

    public long addPartner(long taskId, long partnerId, long projectId) throws DaoCheckException {
        long id = -1;
        if (!partnerExists(taskId, partnerId, projectId)) {
            MySQLQuerySet valueSet = new MySQLQuerySet();
            valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
            valueSet.addInsertValue(IssuePartnerRelationConsts.ISSUE_ID, taskId);
            valueSet.addInsertValue(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
            valueSet.addInsertValue(IssuePartnerRelationConsts.PROJECT_ID, projectId);
            valueSet.addInsertValue(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());

            id = executeInsert(valueSet.getPreparedInsertQuery());
        }
        return id;
    }

    public boolean removePartner(long taskId, long partnerId) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, taskId);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public boolean partnerExists(long taskId, long partnerId, long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, taskId);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
        valueSet.addEqualCondition(IssuePartnerRelationConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), ResultSet::next);
    }

    private static Long normalizeStoryId(Long storyId) {
        return (storyId != null && storyId > 0) ? storyId : null;
    }

    private TaskObject convert(ResultSet result) throws SQLException {
        TaskObject task = new TaskObject();
        task.setId(result.getLong(TaskFieldConsts.ID))
                .setTaskId(result.getLong(TaskFieldConsts.TASK_ID))
                .setProjectId(result.getLong(TaskFieldConsts.PROJECT_ID))
                .setName(result.getString(TaskFieldConsts.NAME))
                .setHandlerId(result.getLong(TaskFieldConsts.HANDLER))
                .setEstimate(result.getDouble(TaskFieldConsts.ESTIMATION))
                .setRemains(result.getDouble(TaskFieldConsts.REMAIN))
                .setActual(result.getDouble(TaskFieldConsts.ACTUAL))
                .setStatus(TaskStatus.parse(result.getString(TaskFieldConsts.STATUS)))
                .setNotes(result.getString(TaskFieldConsts.NOTES))
                .setStoryId(toLong(result.getObject(TaskFieldConsts.STORY_ID)))
                .setCreateTime(result.getLong(TaskFieldConsts.CREATE_TIME))
                .setUpdateTime(result.getLong(TaskFieldConsts.UPDATE_TIME));
        return task;
    }
}
