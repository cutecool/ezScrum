package com.ezscrum.retrospective.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;

class RetrospectiveGatewayTest extends BaseGatewayTest {

    @Autowired
    private RetrospectiveGateway retrospectiveGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateRetrospective() throws GatewayCheckException {
        final long projectId = 1;
        final long sprintId = 2;
        final String name = "TEST_RETROSPECTIVE_NAME";
        final String description = "TEST_RETROSPECTIVE_DESCRIPTION";
        final String type = RetrospectiveObject.TYPE_GOOD;
        final String status = RetrospectiveObject.STATUS_NEW;

        RetrospectiveObject retrospective = new RetrospectiveObject();
        retrospective.setName(name).setDescription(description)
                .setType(type).setStatus(status).setSprintId(sprintId)
                .setProjectId(projectId);

        long id = retrospectiveGateway.create(retrospective);

        RetrospectiveObject retrospectiveFromDB = getRetrospectiveById(id);
        Objects.requireNonNull(retrospectiveFromDB);

        assertEquals(1, retrospectiveFromDB.getId());
        assertEquals(1, retrospectiveFromDB.getRetrospectiveId());
        assertEquals(projectId, retrospectiveFromDB.getProjectId());
        assertEquals(sprintId, retrospectiveFromDB.getSprintId());
        assertEquals(name, retrospectiveFromDB.getName());
        assertEquals(description, retrospectiveFromDB.getDescription());
        assertEquals(type, retrospectiveFromDB.getType());
        assertEquals(status, retrospectiveFromDB.getStatus());
        assertTrue(retrospectiveFromDB.getCreateTime() > 0);
        assertTrue(retrospectiveFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneRetrospective_When_GetRetrospectiveById() throws GatewayCheckException {
        final long id = 2;
        createRetrospectiveData();

        RetrospectiveObject retrospective = retrospectiveGateway.get(id);

        assertEquals(id, retrospective.getId());
        assertEquals(222, retrospective.getRetrospectiveId());
        assertEquals(1, retrospective.getProjectId());
        assertEquals(1, retrospective.getSprintId());
        assertEquals("RETROSPECTIVE_2", retrospective.getName());
        assertEquals("TEST_DESC", retrospective.getDescription());
        assertEquals(RetrospectiveObject.TYPE_GOOD, retrospective.getType());
        assertEquals(RetrospectiveObject.STATUS_CLOSED, retrospective.getStatus());
        assertTrue(retrospective.getCreateTime() > 0);
        assertTrue(retrospective.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstRetrospective() throws GatewayCheckException, InterruptedException {
        final long id = 1;
        createRetrospectiveData();

        final String name = "Update_Retrospective";
        final String description = "Update_Description";
        final String type = RetrospectiveObject.TYPE_IMPROVEMENT;
        final String status = RetrospectiveObject.STATUS_CLOSED;

        RetrospectiveObject retrospective = retrospectiveGateway.get(id);
        Thread.sleep(100);
        retrospective.setName(name).setDescription(description)
                .setType(type).setStatus(status);
        boolean result = retrospectiveGateway.update(retrospective);
        assertTrue(result);

        RetrospectiveObject retrospectiveFromDB = retrospectiveGateway.get(id);
        assertEquals(id, retrospectiveFromDB.getId());
        assertEquals(retrospective.getRetrospectiveId(), retrospectiveFromDB.getRetrospectiveId());
        assertEquals(retrospective.getProjectId(), retrospectiveFromDB.getProjectId());
        assertEquals(retrospective.getSprintId(), retrospectiveFromDB.getSprintId());
        assertEquals(name, retrospectiveFromDB.getName());
        assertEquals(description, retrospectiveFromDB.getDescription());
        assertEquals(type, retrospectiveFromDB.getType());
        assertEquals(status, retrospectiveFromDB.getStatus());
        assertEquals(retrospective.getCreateTime(), retrospectiveFromDB.getCreateTime());
        assertTrue(retrospectiveFromDB.getUpdateTime() > retrospective.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneRetrospective() throws GatewayCheckException {
        createRetrospectiveData();

        boolean result = retrospectiveGateway.delete(1);

        assertTrue(result);
        RetrospectiveObject retrospective = retrospectiveGateway.get(1);
        assertNull(retrospective);
    }

    @Test
    void Should_GetTwoRetrospectives_WhenGetRetrospectiveInSpecificSprint() throws GatewayCheckException {
        createRetrospectiveData();
        final long sprintId = 1;

        List<RetrospectiveObject> retrospectives = retrospectiveGateway.getRetrospectivesBySprintId(sprintId);

        assertEquals(2, retrospectives.size());
        assertEquals(1, retrospectives.get(0).getId());
        assertEquals(2, retrospectives.get(1).getId());
    }
}
