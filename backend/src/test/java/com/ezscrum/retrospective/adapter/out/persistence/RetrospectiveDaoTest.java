package com.ezscrum.retrospective.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseDaoTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;

class RetrospectiveDaoTest extends BaseDaoTest {

    @Autowired
    private RetrospectiveDao retrospectiveDao;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateRetrospective() throws DaoCheckException {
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

        long id = retrospectiveDao.create(retrospective);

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
    void Should_GetOneRetrospective_When_GetRetrospectiveById() throws DaoCheckException {
        final long id = 2;
        createRetrospectiveData();

        RetrospectiveObject retrospective = retrospectiveDao.get(id);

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
    void Should_UpdateSuccess_When_UpdateFirstRetrospective() throws DaoCheckException, InterruptedException {
        final long id = 1;
        createRetrospectiveData();

        final String name = "Update_Retrospective";
        final String description = "Update_Description";
        final String type = RetrospectiveObject.TYPE_IMPROVEMENT;
        final String status = RetrospectiveObject.STATUS_CLOSED;

        RetrospectiveObject retrospective = retrospectiveDao.get(id);
        Thread.sleep(100);
        retrospective.setName(name).setDescription(description)
                .setType(type).setStatus(status);
        boolean result = retrospectiveDao.update(retrospective);
        assertTrue(result);

        RetrospectiveObject retrospectiveFromDB = retrospectiveDao.get(id);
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
    void Should_DeleteSuccess_When_DeleteOneRetrospective() throws DaoCheckException {
        createRetrospectiveData();

        boolean result = retrospectiveDao.delete(1);

        assertTrue(result);
        RetrospectiveObject retrospective = retrospectiveDao.get(1);
        assertNull(retrospective);
    }

    @Test
    void Should_GetTwoRetrospectives_WhenGetRetrospectiveInSpecificSprint() throws DaoCheckException {
        createRetrospectiveData();
        final long sprintId = 1;

        List<RetrospectiveObject> retrospectives = retrospectiveDao.getRetrospectivesBySprintId(sprintId);

        assertEquals(2, retrospectives.size());
        assertEquals(1, retrospectives.get(0).getId());
        assertEquals(2, retrospectives.get(1).getId());
    }
}
