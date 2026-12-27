package com.ezscrum.unplanned.adapter.out.persistence;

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
import com.ezscrum.unplanned.domain.model.UnplannedObject;

class UnplannedDaoTest extends BaseDaoTest {

    @Autowired
    private UnplannedDao unplannedDao;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateUnplanned() throws DaoCheckException {
        final long projectId = 1;
        final long sprintId = 2;
        final String name = "TEST_TASK";
        final String note = "TEST_NOTE";
        final int estimation = 13;
        final int actual = 0;

        UnplannedObject unplanned = new UnplannedObject();
        unplanned.setProjectObjectId(projectId)
                .setSprintObjectId(sprintId)
                .setName(name)
                .setNotes(note)
                .setEstimation(estimation)
                .setActual(actual);

        long id = unplannedDao.create(unplanned);

        UnplannedObject unplannedFromDB = getUnplannedById(id);
        Objects.requireNonNull(unplannedFromDB);

        assertEquals(1, unplannedFromDB.getObjectId());
        assertEquals(1, unplannedFromDB.getViewId());
        assertEquals(projectId, unplannedFromDB.getProjectObjectId());
        assertEquals(sprintId, unplannedFromDB.getSprintObjectId());
        assertEquals(name, unplannedFromDB.getName());
        assertEquals(note, unplannedFromDB.getNotes());
        assertEquals(estimation, unplannedFromDB.getEstimation());
        assertEquals(actual, unplannedFromDB.getActual());
        assertTrue(unplannedFromDB.getCreateTime() > 0);
        assertTrue(unplannedFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneUnplanned_When_GetUnplannedById() throws DaoCheckException {
        final long id = 2;
        createUnplannedData();

        UnplannedObject unplanned = unplannedDao.get(id);

        assertEquals(id, unplanned.getObjectId());
        assertEquals(222, unplanned.getViewId());
        assertEquals("UNPLANNED_2", unplanned.getName());
        assertEquals("TEST_NOTE", unplanned.getNotes());
        assertEquals(2, unplanned.getHandlerId());
        assertEquals(1, unplanned.getProjectObjectId());
        assertEquals(1, unplanned.getSprintObjectId());
        assertEquals(5, unplanned.getEstimation());
        assertEquals(5, unplanned.getActual());
        assertTrue(unplanned.getCreateTime() > 0);
        assertTrue(unplanned.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstUnplanned() throws DaoCheckException, InterruptedException {
        final long id = 1;
        createUnplannedData();

        final String name = "Update_Unplanned";
        final String note = "Update_Note";
        final int estimation = 20;
        final int actual = 1;

        UnplannedObject unplanned = unplannedDao.get(id);
        Thread.sleep(100);
        unplanned.setName(name)
                .setNotes(note)
                .setEstimation(estimation)
                .setActual(actual);
        boolean result = unplannedDao.update(unplanned);
        assertTrue(result);

        UnplannedObject unplannedFromDB = unplannedDao.get(id);
        assertEquals(id, unplannedFromDB.getObjectId());
        assertEquals(unplanned.getViewId(), unplannedFromDB.getViewId());
        assertEquals(name, unplannedFromDB.getName());
        assertEquals(note, unplannedFromDB.getNotes());
        assertEquals(unplanned.getProjectObjectId(), unplannedFromDB.getProjectObjectId());
        assertEquals(unplanned.getSprintObjectId(), unplannedFromDB.getSprintObjectId());
        assertEquals(estimation, unplannedFromDB.getEstimation());
        assertEquals(actual, unplannedFromDB.getActual());
        assertEquals(unplanned.getCreateTime(), unplannedFromDB.getCreateTime());
        assertTrue(unplannedFromDB.getUpdateTime() > unplanned.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneUnplanned() throws DaoCheckException {
        createUnplannedData();

        boolean result = unplannedDao.delete(1);

        assertTrue(result);
        UnplannedObject unplanned = unplannedDao.get(1);
        assertNull(unplanned);
    }

    @Test
    void Should_GetThreeUnplanneds_WhenGetPlanInSpecificSprint() throws DaoCheckException {
        create9UnplannedData();
        final long sprintUniqueId = 1L;

        List<UnplannedObject> unplanneds = unplannedDao.getUnplannedBySprintId(sprintUniqueId);

        assertEquals(3, unplanneds.size());
        assertEquals(1, unplanneds.get(0).getObjectId());
        assertEquals(3, unplanneds.get(1).getObjectId());
        assertEquals(9, unplanneds.get(2).getObjectId());
    }

    @Test
    void Should_GetSixUnplanneds_WhenGetAllPlansInSpecificProject() throws DaoCheckException {
        create9UnplannedData();
        final long projectId = 1L;

        List<UnplannedObject> unplanneds = unplannedDao.getUnplannedsInProject(projectId);

        assertEquals(6, unplanneds.size());
        assertEquals(1, unplanneds.get(0).getObjectId());
        assertEquals(2, unplanneds.get(1).getObjectId());
        assertEquals(3, unplanneds.get(2).getObjectId());
        assertEquals(7, unplanneds.get(3).getObjectId());
        assertEquals(8, unplanneds.get(4).getObjectId());
        assertEquals(9, unplanneds.get(5).getObjectId());
    }

    @Test
    void Should_GetTwoPartnersId_WhenGetPartnersIdOfUnplanned() throws DaoCheckException {
        createIssuePartnersData();
        final long unplannedUniqueId = 444;

        List<Long> partnersId = unplannedDao.getPartnersIdOfUnplanned(unplannedUniqueId);

        assertEquals(2, partnersId.size());
        assertEquals(4L, partnersId.get(0));
        assertEquals(3L, partnersId.get(1));
    }

    @Test
    void Should_AddSuccess_When_AddPartnerToUnplanned() throws DaoCheckException {
        final long issueId = 3;
        final long partner1Id = 123;
        final long partner2Id = 456;
        final long projectId = 1;

        unplannedDao.addPartner(issueId, partner1Id, projectId);
        unplannedDao.addPartner(issueId, partner2Id, projectId);

        List<Long> partnerIds = unplannedDao.getPartnersIdOfUnplanned(issueId);
        assertEquals(2, partnerIds.size());
        assertEquals(partner1Id, partnerIds.get(0));
        assertEquals(partner2Id, partnerIds.get(1));
    }

    @Test
    void Should_RemoveSuccess_When_RemoveUnplannedPartnerById() throws DaoCheckException {
        createIssuePartnersData();
        final long issueId = 444;
        final long partnerId = 3;

        boolean result = unplannedDao.removePartner(issueId, partnerId);

        assertTrue(result);
        List<Long> ids = unplannedDao.getPartnersIdOfUnplanned(issueId);
        assertFalse(ids.contains(partnerId));
    }

    @Test
    void Should_CheckSuccess_WhenPartnerExists() throws DaoCheckException {
        createIssuePartnersData();
        final long issueId = 444;
        final long projectId = 1;

        assertTrue(unplannedDao.partnerExists(issueId, 3, projectId));
        assertFalse(unplannedDao.partnerExists(issueId, 1, projectId));
    }
}
