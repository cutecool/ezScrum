package com.ezscrum.sprint.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.project.domain.model.SequenceObject;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.infrastructure.util.DateUtil;

class SprintGatewayTest extends BaseGatewayTest {

    @Autowired
    private SprintGateway sprintGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    private Date convertDate(String dateStr) {
        return DateUtil.stringToDate(dateStr);
    }

    @Test
    void Should_CreateSuccess_When_CreateSprint() throws GatewayCheckException {
        final long projectId = 1;
        final int sprintInterval = 2;
        final int membersNumber = 4;
        final int hoursCanCommit = 150;
        final int focusFactor = 80;
        final String goal = "TEST_SPRINT_GOAL";
        final String dailyInfo = "TEST_SPRINT_DAILY_INFO";
        final String demoPlace = "TEST_SPRINT_DEMO_PLACE";
        final String startDate = "2015/05/28";
        final String endDate = "2015/06/12";
        final String demoDate = "2015/06/11";

        SprintObject sprint = new SprintObject();
        sprint.setProjectId(projectId).setInterval(sprintInterval).setMembers(membersNumber)
                .setAvailableHours(hoursCanCommit).setFocusFactor(focusFactor).setGoal(goal)
                .setStartDate(convertDate(startDate)).setEndDate(convertDate(endDate))
                .setDailyInfo(dailyInfo).setDemoDate(convertDate(demoDate)).setDemoPlace(demoPlace);

        long id = sprintGateway.create(sprint);

        SprintObject sprintFromDB = getSprintById(id);
        Objects.requireNonNull(sprintFromDB);
        assertEquals(1, sprintFromDB.getSprintId());
        assertEquals(goal, sprintFromDB.getGoal());
        assertEquals(sprintInterval, sprintFromDB.getInterval());
        assertEquals(membersNumber, sprintFromDB.getMembers());
        assertEquals(hoursCanCommit, sprintFromDB.getAvailableHours());
        assertEquals(focusFactor, sprintFromDB.getFocusFactor());
        assertEquals(dailyInfo, sprintFromDB.getDailyInfo());
        assertEquals(demoPlace, sprintFromDB.getDemoPlace());
        assertEquals(startDate, DateUtil.dateToString(sprintFromDB.getStartDate()));
        assertEquals(endDate, DateUtil.dateToString(sprintFromDB.getEndDate()));
        assertEquals(demoDate, DateUtil.dateToString(sprintFromDB.getDemoDate()));
        assertEquals(projectId, sprintFromDB.getProjectId());
        assertTrue(sprintFromDB.getCreateTime() > 0);
        assertTrue(sprintFromDB.getUpdateTime() > 0);

        SequenceObject actualSequence = getSequenceByPid(projectId);
        Objects.requireNonNull(actualSequence);
        assertEquals(projectId, actualSequence.getProjectId());
        assertEquals(0, actualSequence.getReleaseIndex());
        assertEquals(1, actualSequence.getSprintIndex());
        assertEquals(0, actualSequence.getIssueIndex());
        assertEquals(0, actualSequence.getTagIndex());
        assertEquals(1, actualSequence.getIncrement());
    }

    @Test
    void Should_GetOneSprint_When_GetSprintById() throws GatewayCheckException {
        final long id = 2;
        createSprintData();

        SprintObject sprint = sprintGateway.get(id);

        assertNotNull(sprint);
        assertEquals(222, sprint.getSprintId());
        assertEquals("TEST_SPRINT_2", sprint.getGoal());
        assertEquals(3, sprint.getInterval());
        assertEquals(6, sprint.getMembers());
        assertEquals(200, sprint.getAvailableHours());
        assertEquals(70, sprint.getFocusFactor());
        assertEquals("2022/05/15", DateUtil.dateToString(sprint.getStartDate()));
        assertEquals("2022/06/04", DateUtil.dateToString(sprint.getEndDate()));
        assertEquals("2022/06/13-09:00:00", DateUtil.format16ByDate(sprint.getDemoDate()));
        assertEquals("Room 222", sprint.getDemoPlace());
        assertEquals("DAILY INFO", sprint.getDailyInfo());
        assertEquals(2, sprint.getProjectId());
        assertTrue(sprint.getCreateTime() > 0);
        assertTrue(sprint.getUpdateTime() > 0);
    }

    @Test
    void Should_GetTwoSprints_When_GetByProjectId() throws GatewayCheckException {
        final long projectId = 1;
        createSprintData();

        List<SprintObject> sprints = sprintGateway.getSprintsByProjectId(projectId);

        assertEquals(2, sprints.size());
        sprints.forEach(sprint -> assertEquals(projectId, sprint.getProjectId()));
    }

    @Test
    void Should_GetFourSprints_When_GetByProjectIdAndDuration() throws GatewayCheckException {
        final long projectId = 1;
        final Date date1 = convertDate("2021/06/20");
        final Date date2 = convertDate("2021/08/31");
        create9SprintData();

        List<SprintObject> sprints = sprintGateway.getDurationSprints(projectId, date1, date2);

        assertEquals(4, sprints.size());
        sprints.forEach(sprint -> assertEquals(projectId, sprint.getProjectId()));
        assertEquals(555, sprints.get(0).getSprintId());
        assertEquals(666, sprints.get(1).getSprintId());
        assertEquals(777, sprints.get(2).getSprintId());
        assertEquals(888, sprints.get(3).getSprintId());
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstSprint() throws InterruptedException, GatewayCheckException {
        final long id = 1;
        createSprintData();

        final int sprintInterval = 3;
        final int membersNumber = 5;
        final int hoursCanCommit = 180;
        final int focusFactor = 49;
        final String goal = "TEST_SPRINT_GOAL";
        final String dailyInfo = "TEST_SPRINT_DAILY_INFO";
        final String demoPlace = "TEST_SPRINT_DEMO_PLACE";
        final String startDate = "2015/05/28";
        final String endDate = "2015/06/11";
        final String demoDate = "2015/06/11";

        SprintObject sprint = sprintGateway.get(id);
        Thread.sleep(100);
        sprint.setInterval(sprintInterval)
                .setMembers(membersNumber)
                .setAvailableHours(hoursCanCommit)
                .setFocusFactor(focusFactor)
                .setGoal(goal)
                .setStartDate(convertDate(startDate))
                .setEndDate(convertDate(endDate))
                .setDemoDate(convertDate(demoDate))
                .setDailyInfo(dailyInfo)
                .setDemoPlace(demoPlace);
        boolean result = sprintGateway.update(sprint);
        assertTrue(result);

        SprintObject sprintFromDB = sprintGateway.get(id);
        Objects.requireNonNull(sprintFromDB);
        assertEquals(id, sprintFromDB.getId());
        assertEquals(111, sprintFromDB.getSprintId());
        assertEquals(goal, sprintFromDB.getGoal());
        assertEquals(sprintInterval, sprintFromDB.getInterval());
        assertEquals(membersNumber, sprintFromDB.getMembers());
        assertEquals(hoursCanCommit, sprintFromDB.getAvailableHours());
        assertEquals(focusFactor, sprintFromDB.getFocusFactor());
        assertEquals(startDate, sprintFromDB.getStartDateString());
        assertEquals(endDate, sprintFromDB.getEndDateString());
        assertEquals(demoDate, sprintFromDB.getDemoDateString());
        assertEquals(dailyInfo, sprintFromDB.getDailyInfo());
        assertEquals(demoPlace, sprintFromDB.getDemoPlace());
        assertEquals(sprint.getCreateTime(), sprintFromDB.getCreateTime());
        assertTrue(sprintFromDB.getUpdateTime() > sprint.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneSprint() throws GatewayCheckException {
        createSprintData();

        boolean result = sprintGateway.delete(1);

        assertTrue(result);
        SprintObject sprint = sprintGateway.get(1);
        assertNull(sprint);
    }

    @Test
    void Should_GetLastOneSprint_When_getLatestSprintByProjectId() throws GatewayCheckException {
        createSprintData();

        SprintObject sprint1 = sprintGateway.getLatestSprintByProjectId(1);
        assertNotNull(sprint1);
        assertEquals(333, sprint1.getSprintId());

        SprintObject sprint2 = sprintGateway.getLatestSprintByProjectId(2);
        assertNotNull(sprint2);
        assertEquals(222, sprint2.getSprintId());

        SprintObject sprint3 = sprintGateway.getLatestSprintByProjectId(3);
        assertNull(sprint3);
    }

    @Test
    void Should_GetCurrentSprint_When_GetByCurrentDateAndProjectId() throws GatewayCheckException {
        final long projectId = 1;
        final Date now = convertDate("2021/06/20");
        create9SprintData();

        SprintObject sprint = sprintGateway.getCurrentSprintByProjectId(projectId, now);

        assertEquals(444, sprint.getSprintId());
    }
}
