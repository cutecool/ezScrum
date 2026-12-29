package com.ezscrum.task.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.task.domain.model.TaskObject;

class TaskGatewayTest extends BaseGatewayTest {

    @Autowired
    private TaskGateway taskGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateTask() throws GatewayCheckException {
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

        long id = taskGateway.create(task);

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
    void Should_GetOneTask_When_GetTaskById() throws GatewayCheckException {
        final long id = 2;
        createTaskData();

        TaskObject task = taskGateway.get(id);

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
    void Should_UpdateSuccess_When_UpdateFirstTask() throws GatewayCheckException, InterruptedException {
        final long id = 1;
        createTaskData();

        final String name = "Update_Task";
        final String note = "Update_Note";
        final int estimation = 20;
        final int remains = 10;
        final int actual = 5;
        final Long storyId = 35L;

        TaskObject task = taskGateway.get(id);
        Thread.sleep(100);
        task.setName(name)
                .setNotes(note)
                .setEstimate(estimation)
                .setRemains(remains)
                .setActual(actual)
                .setStoryId(storyId);
        boolean result = taskGateway.update(task);
        assertTrue(result);

        TaskObject taskFromDB = taskGateway.get(id);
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
    void Should_DeleteSuccess_When_DeleteOneTask() throws GatewayCheckException {
        createTaskData();

        boolean result = taskGateway.delete(1);

        assertTrue(result);
        TaskObject task = taskGateway.get(1);
        assertNull(task);
    }

    @Test
    void Should_GetThreeTasks_WhenGetTaskInSpecificStory() throws GatewayCheckException {
        create9TaskData();
        final long storyUniqueId = 1L;

        List<TaskObject> tasks = taskGateway.getTasksByStoryId(storyUniqueId);

        assertEquals(3, tasks.size());
        assertEquals(1, tasks.get(0).getId());
        assertEquals(3, tasks.get(1).getId());
        assertEquals(9, tasks.get(2).getId());
    }

    @Test
    void Should_GetTwoTasks_WhenGetTasksWithoutStory() throws GatewayCheckException {
        create9TaskData();
        final long projectId = 1;

        List<TaskObject> tasks = taskGateway.getTasksWithoutStory(projectId);

        assertEquals(2, tasks.size());
        assertEquals(2, tasks.get(0).getId());
        assertEquals(8, tasks.get(1).getId());
    }

    @Test
    void Should_GetTwoPartnersId_WhenGetPartnersIdOfTask() throws GatewayCheckException {
        createIssuePartnersData();
        final long taskId = 111;

        List<Long> partnersId = taskGateway.getPartnersIdOfTask(taskId);

        assertEquals(2, partnersId.size());
        assertEquals(1L, partnersId.get(0));
        assertEquals(2L, partnersId.get(1));
    }

    @Test
    void Should_AddSuccess_When_AddPartnerToTask() throws GatewayCheckException {
        final long issueId = 3;
        final long partner1Id = 123;
        final long partner2Id = 456;
        final long projectId = 1;

        taskGateway.addPartner(issueId, partner1Id, projectId);
        taskGateway.addPartner(issueId, partner2Id, projectId);

        List<Long> partnerIds = taskGateway.getPartnersIdOfTask(issueId);
        assertEquals(2, partnerIds.size());
        assertEquals(partner1Id, partnerIds.get(0));
        assertEquals(partner2Id, partnerIds.get(1));
    }

    @Test
    void Should_RemoveSuccess_When_RemoveTaskPartnerById() throws GatewayCheckException {
        createIssuePartnersData();
        final long issueId = 111;
        final long partnerId = 1;

        boolean result = taskGateway.removePartner(issueId, partnerId);

        assertTrue(result);
        List<Long> ids = taskGateway.getPartnersIdOfTask(issueId);
        assertFalse(ids.contains(partnerId));
    }

    @Test
    void Should_CheckSuccess_WhenPartnerExists() throws GatewayCheckException {
        createIssuePartnersData();
        final long issueId = 111;
        final long projectId = 1;

        assertTrue(taskGateway.partnerExists(issueId, 1, projectId));
        assertFalse(taskGateway.partnerExists(issueId, 3, projectId));
    }
}
