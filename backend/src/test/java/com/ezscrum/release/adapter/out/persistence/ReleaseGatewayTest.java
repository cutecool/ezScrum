package com.ezscrum.release.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.project.domain.model.SequenceObject;

class ReleaseGatewayTest extends BaseGatewayTest {

    @Autowired
    private ReleaseGateway releaseGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateRelease() throws GatewayCheckException {
        final long releaseId = 1;
        final long projectId = 1;
        final String name = "TEST_RELEASE_NAME";
        final String description = "TEST_RELEASE_DESCRIPTION";
        final String startDate = "2015/05/28";
        final String endDate = "2015/06/11";

        ReleaseObject release = new ReleaseObject();
        release.setProjectId(projectId).setName(name).setDescription(description)
                .setStartDate(startDate).setDueDate(endDate);

        long id = releaseGateway.create(release);

        ReleaseObject actualRelease = getReleaseById(id);
        Objects.requireNonNull(actualRelease);
        assertEquals(id, actualRelease.getId());
        assertEquals(releaseId, actualRelease.getReleaseId());
        assertEquals(projectId, actualRelease.getProjectId());
        assertEquals(name, actualRelease.getName());
        assertEquals(description, actualRelease.getDescription());
        assertEquals(startDate, actualRelease.getStartDateString());
        assertEquals(endDate, actualRelease.getEndDateString());
        assertTrue(actualRelease.getCreateTime() > 0);
        assertTrue(actualRelease.getUpdateTime() > 0);

        SequenceObject actualSequence = getSequenceByPid(projectId);
        Objects.requireNonNull(actualSequence);
        assertEquals(projectId, actualSequence.getProjectId());
        assertEquals(1, actualSequence.getReleaseIndex());
        assertEquals(0, actualSequence.getSprintIndex());
        assertEquals(0, actualSequence.getIssueIndex());
        assertEquals(0, actualSequence.getTagIndex());
        assertEquals(1, actualSequence.getIncrement());
    }

    @Test
    void Should_GetOneRelease_When_GetReleaseById() throws GatewayCheckException {
        final long id = 2;
        createReleaseData();

        ReleaseObject release = releaseGateway.get(id);

        assertNotNull(release);
        assertEquals(id, release.getId());
        assertEquals(222, release.getReleaseId());
        assertEquals(2, release.getProjectId());
        assertEquals("TEST_RELEASE_2", release.getName());
        assertEquals("TEST_DESC_2", release.getDescription());
        assertEquals("2022/05/02", release.getStartDateString());
        assertEquals("2023/05/02", release.getEndDateString());
        assertTrue(release.getCreateTime() > 0);
        assertTrue(release.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstRelease() throws InterruptedException, GatewayCheckException {
        final long id = 1;
        createReleaseData();

        ReleaseObject release = releaseGateway.get(id);
        Thread.sleep(100);
        release.setName("TEST_RELEASE_NAME_UPDATE")
                .setDescription("TEST_RELEASE_DESCRIPTION_UPDATE")
                .setStartDate("2015/06/11")
                .setDueDate("2015/06/24");
        boolean result = releaseGateway.update(release);
        assertTrue(result);

        ReleaseObject releaseFromDB = getReleaseById(id);
        Objects.requireNonNull(releaseFromDB);
        assertEquals(id, releaseFromDB.getId());
        assertEquals(111, releaseFromDB.getReleaseId());
        assertEquals(1, releaseFromDB.getProjectId());
        assertEquals("TEST_RELEASE_NAME_UPDATE", releaseFromDB.getName());
        assertEquals("TEST_RELEASE_DESCRIPTION_UPDATE", releaseFromDB.getDescription());
        assertEquals("2015/06/11", releaseFromDB.getStartDateString());
        assertEquals("2015/06/24", releaseFromDB.getEndDateString());
        assertEquals(release.getCreateTime(), releaseFromDB.getCreateTime());
        assertTrue(releaseFromDB.getUpdateTime() > release.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneRelease() throws GatewayCheckException {
        createReleaseData();

        boolean result = releaseGateway.delete(1);

        assertTrue(result);
        ReleaseObject release = releaseGateway.get(1);
        assertNull(release);
    }

    @Test
    void Should_GetTwoReleases_When_GetReleasesByProjectId() throws GatewayCheckException {
        final long projectId = 1;
        createReleaseData();

        List<ReleaseObject> releases = releaseGateway.getReleasesByProjectId(projectId);

        assertEquals(2, releases.size());
        assertEquals(1, releases.get(0).getId());
        assertEquals(111, releases.get(0).getReleaseId());
        assertEquals(3, releases.get(1).getId());
        assertEquals(333, releases.get(1).getReleaseId());
    }
}
