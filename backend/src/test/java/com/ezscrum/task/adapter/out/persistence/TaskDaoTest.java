package com.ezscrum.task.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseDaoTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.task.domain.model.TaskObject;

class TaskDaoTest extends BaseDaoTest {

    @Autowired
    private TaskDao taskDao;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateTask() throws DaoCheckException {
        final long projectId = 1;
        final String name = "TEST_TASK";
        final String note = "TEST_NOTE";
        final int estimation = 13;
        final int remains = 13;
        final int actual = 0;

        TaskObject task = new TaskObject();
        task.setName(name)
                .setNotes(note)
                .setEstimate(estimation)
                .setRemains(remains)
                .setActual(actual)
                .setProjectId(projectId);

        long id = taskDao.create(task);

        TaskObject taskFromDB = getTaskById(id);
        Objects.requireNonNull(taskFromDB);

        assertEquals(1, taskFromDB.getId());
        assertEquals(1, taskFromDB.getTaskId());
        assertEquals(projectId, taskFromDB.getProjectId());
        assertNull(taskFromDB.getStoryId());
        assertEquals(name, taskFromDB.getName());
        assertEquals(note, taskFromDB.getNotes());
        assertEquals(estimation, taskFromDB.getEstimate(), 0.0001);
        assertEquals(remains, taskFromDB.getRemains(), 0.0001);
        assertEquals(actual, taskFromDB.getActual(), 0.0001);
        assertTrue(taskFromDB.getCreateTime() > 0);
        assertTrue(taskFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneTask_When_GetTaskById() throws DaoCheckException {
        final long id = 2;
        createTaskData();

        TaskObject task = taskDao.get(id);

        assertEquals(id, task.getId());
        assertEquals(222, task.getTaskId());
        assertEquals("TEST_TASK_2", task.getName());
        assertEquals("TEST_NOTE", task.getNotes());
        assertEquals(2, task.getProjectId());
        assertNull(task.getStoryId());
        assertEquals(15, task.getEstimate(), 0.0001);
        assertEquals(5, task.getRemains(), 0.0001);
        assertEquals(3, task.getActual(), 0.0001);
        assertTrue(task.getCreateTime() > 0);
        assertTrue(task.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstTask() throws DaoCheckException, InterruptedException {
        final long id = 1;
        createTaskData();

        final String name = "Update_Task";
        final String note = "Update_Note";
        final int estimation = 20;
        final int remains = 10;
        final int actual = 5;
        final Long storyId = 35L;

        TaskObject task = taskDao.get(id);
        Thread.sleep(100);
        task.setName(name)
                .setNotes(note)
                .setEstimate(estimation)
                .setRemains(remains)
                .setActual(actual)
                .setStoryId(storyId);
        boolean result = taskDao.update(task);
        assertTrue(result);

        TaskObject taskFromDB = taskDao.get(id);
        assertEquals(id, taskFromDB.getId());
        assertEquals(task.getTaskId(), taskFromDB.getTaskId());
        assertEquals(name, taskFromDB.getName());
        assertEquals(note, taskFromDB.getNotes());
        assertEquals(task.getProjectId(), taskFromDB.getProjectId());
        assertEquals(storyId, taskFromDB.getStoryId());
        assertEquals(estimation, taskFromDB.getEstimate(), 0.0001);
        assertEquals(remains, taskFromDB.getRemains(), 0.0001);
        assertEquals(actual, taskFromDB.getActual(), 0.0001);
        assertEquals(task.getCreateTime(), taskFromDB.getCreateTime());
        assertTrue(taskFromDB.getUpdateTime() > task.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneTask() throws DaoCheckException {
        createTaskData();

        boolean result = taskDao.delete(1);

        assertTrue(result);
        TaskObject task = taskDao.get(1);
        assertNull(task);
    }

    @Test
    void Should_GetThreeTasks_WhenGetTaskInSpecificStory() throws DaoCheckException {
        create9TaskData();
        final long storyUniqueId = 1L;

        List<TaskObject> tasks = taskDao.getTasksByStoryId(storyUniqueId);

        assertEquals(3, tasks.size());
        assertEquals(1, tasks.get(0).getId());
        assertEquals(3, tasks.get(1).getId());
        assertEquals(9, tasks.get(2).getId());
    }

    @Test
    void Should_GetTwoTasks_WhenGetTasksWithoutStory() throws DaoCheckException {
        create9TaskData();
        final long projectId = 1;

        List<TaskObject> tasks = taskDao.getTasksWithoutStory(projectId);

        assertEquals(2, tasks.size());
        assertEquals(2, tasks.get(0).getId());
        assertEquals(8, tasks.get(1).getId());
    }

    @Test
    void Should_GetTwoPartnersId_WhenGetPartnersIdOfTask() throws DaoCheckException {
        createIssuePartnersData();
        final long taskId = 111;

        List<Long> partnersId = taskDao.getPartnersIdOfTask(taskId);

        assertEquals(2, partnersId.size());
        assertEquals(1L, partnersId.get(0));
        assertEquals(2L, partnersId.get(1));
    }

    @Test
    void Should_AddSuccess_When_AddPartnerToTask() throws DaoCheckException {
        final long issueId = 3;
        final long partner1Id = 123;
        final long partner2Id = 456;
        final long projectId = 1;

        taskDao.addPartner(issueId, partner1Id, projectId);
        taskDao.addPartner(issueId, partner2Id, projectId);

        List<Long> partnerIds = taskDao.getPartnersIdOfTask(issueId);
        assertEquals(2, partnerIds.size());
        assertEquals(partner1Id, partnerIds.get(0));
        assertEquals(partner2Id, partnerIds.get(1));
    }

    @Test
    void Should_RemoveSuccess_When_RemoveTaskPartnerById() throws DaoCheckException {
        createIssuePartnersData();
        final long issueId = 111;
        final long partnerId = 1;

        boolean result = taskDao.removePartner(issueId, partnerId);

        assertTrue(result);
        List<Long> ids = taskDao.getPartnersIdOfTask(issueId);
        assertFalse(ids.contains(partnerId));
    }

    @Test
    void Should_CheckSuccess_WhenPartnerExists() throws DaoCheckException {
        createIssuePartnersData();
        final long issueId = 111;
        final long projectId = 1;

        assertTrue(taskDao.partnerExists(issueId, 1, projectId));
        assertFalse(taskDao.partnerExists(issueId, 3, projectId));
    }
}
