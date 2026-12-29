package com.ezscrum.project.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.project.domain.model.ScrumRole;
import com.ezscrum.project.domain.model.SequenceObject;

class ProjectGatewayTest extends BaseGatewayTest {

    @Autowired
    private ProjectGateway projectGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
    }

    @Test
    void Should_CreateSuccessAndInitData_When_CreateProject() throws GatewayCheckException {
        final String name = "TEST_PROJECT_1";
        final String comment = "TEST_COMMON_1";
        final String manager = "TEST_MANAGER";
        final int attachFileSize = 2;

        ProjectObject project = new ProjectObject();
        project.setName(name)
                .setComment(comment)
                .setManager(manager)
                .setAttachFileSize(attachFileSize);

        long projectId = projectGateway.create(project);
        assertNotEquals(-1, projectId);

        ProjectObject actualProject = getProjectByName(name);
        Objects.requireNonNull(actualProject);
        assertEquals(1, actualProject.getId());
        assertEquals(name, actualProject.getName());
        assertEquals(comment, actualProject.getComment());
        assertEquals(manager, actualProject.getManager());
        assertEquals(attachFileSize, actualProject.getAttachFileSize());
        assertTrue(actualProject.getCreateTime() > 0);
        assertTrue(actualProject.getUpdateTime() > 0);

        List<ScrumRole> scrumRoles = getScrumRoleByPid(projectId, name);
        assertEquals(6, scrumRoles.size());
        // ProductOwner
        assertTrue(scrumRoles.get(0).getAccessProductBacklog());
        assertTrue(scrumRoles.get(0).getAccessReleasePlan());
        assertTrue(scrumRoles.get(0).getAccessRetrospective());
        assertTrue(scrumRoles.get(0).getAccessSprintBacklog());
        assertTrue(scrumRoles.get(0).getAccessSprintPlan());
        assertTrue(scrumRoles.get(0).getAccessTaskBoard());
        assertTrue(scrumRoles.get(0).getAccessUnplannedItem());
        assertTrue(scrumRoles.get(0).getEditProject());
        assertTrue(scrumRoles.get(0).getReadReport());
        // ScrumMaster
        assertTrue(scrumRoles.get(1).getAccessProductBacklog());
        assertTrue(scrumRoles.get(1).getAccessReleasePlan());
        assertTrue(scrumRoles.get(1).getAccessRetrospective());
        assertTrue(scrumRoles.get(1).getAccessSprintBacklog());
        assertTrue(scrumRoles.get(1).getAccessSprintPlan());
        assertTrue(scrumRoles.get(1).getAccessTaskBoard());
        assertTrue(scrumRoles.get(1).getAccessUnplannedItem());
        assertFalse(scrumRoles.get(1).getEditProject());
        assertTrue(scrumRoles.get(1).getReadReport());
        // ScrumTeam
        assertTrue(scrumRoles.get(2).getAccessProductBacklog());
        assertTrue(scrumRoles.get(2).getAccessReleasePlan());
        assertTrue(scrumRoles.get(2).getAccessRetrospective());
        assertTrue(scrumRoles.get(2).getAccessSprintBacklog());
        assertTrue(scrumRoles.get(2).getAccessSprintPlan());
        assertTrue(scrumRoles.get(2).getAccessTaskBoard());
        assertTrue(scrumRoles.get(2).getAccessUnplannedItem());
        assertFalse(scrumRoles.get(2).getEditProject());
        assertTrue(scrumRoles.get(2).getReadReport());
        // Stakeholder
        assertFalse(scrumRoles.get(3).getAccessProductBacklog());
        assertFalse(scrumRoles.get(3).getAccessReleasePlan());
        assertFalse(scrumRoles.get(3).getAccessRetrospective());
        assertFalse(scrumRoles.get(3).getAccessSprintBacklog());
        assertFalse(scrumRoles.get(3).getAccessSprintPlan());
        assertFalse(scrumRoles.get(3).getAccessTaskBoard());
        assertFalse(scrumRoles.get(3).getAccessUnplannedItem());
        assertFalse(scrumRoles.get(3).getEditProject());
        assertTrue(scrumRoles.get(3).getReadReport());
        // Guest
        assertFalse(scrumRoles.get(4).getAccessProductBacklog());
        assertFalse(scrumRoles.get(4).getAccessReleasePlan());
        assertFalse(scrumRoles.get(4).getAccessRetrospective());
        assertFalse(scrumRoles.get(4).getAccessSprintBacklog());
        assertFalse(scrumRoles.get(4).getAccessSprintPlan());
        assertFalse(scrumRoles.get(4).getAccessTaskBoard());
        assertFalse(scrumRoles.get(4).getAccessUnplannedItem());
        assertFalse(scrumRoles.get(4).getEditProject());
        assertFalse(scrumRoles.get(4).getReadReport());
        // Disable
        assertFalse(scrumRoles.get(5).getAccessProductBacklog());
        assertFalse(scrumRoles.get(5).getAccessReleasePlan());
        assertFalse(scrumRoles.get(5).getAccessRetrospective());
        assertFalse(scrumRoles.get(5).getAccessSprintBacklog());
        assertFalse(scrumRoles.get(5).getAccessSprintPlan());
        assertFalse(scrumRoles.get(5).getAccessTaskBoard());
        assertFalse(scrumRoles.get(5).getAccessUnplannedItem());
        assertFalse(scrumRoles.get(5).getEditProject());
        assertFalse(scrumRoles.get(5).getReadReport());

        SequenceObject actualSequence = getSequenceByPid(projectId);
        Objects.requireNonNull(actualSequence);
        assertEquals(projectId, actualSequence.getProjectId());
        assertEquals(0, actualSequence.getReleaseIndex());
        assertEquals(0, actualSequence.getSprintIndex());
        assertEquals(0, actualSequence.getIssueIndex());
        assertEquals(0, actualSequence.getTagIndex());
        assertEquals(1, actualSequence.getIncrement());
    }

    @Test
    void Should_GetOneProject_When_GetProjectById() {
        final long projectId = 2;
        createProjectData();

        ProjectObject project = projectGateway.get(projectId);

        assertNotNull(project);
        assertEquals(projectId, project.getId());
        assertEquals("TEST_PROJECT_2", project.getName());
        assertEquals("TEST_COMMON_2", project.getComment());
        assertEquals("TEST_MANAGER", project.getManager());
        assertEquals(2, project.getAttachFileSize());
        assertTrue(project.getCreateTime() > 0);
        assertTrue(project.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneProject_When_GetProjectByName() {
        final String projectName = "TEST_PROJECT_3";
        createProjectData();

        ProjectObject project = projectGateway.get(projectName);

        assertNotNull(project);
        assertEquals(3, project.getId());
        assertEquals(projectName, project.getName());
        assertEquals("TEST_COMMON_3", project.getComment());
        assertEquals("TEST_MANAGER", project.getManager());
        assertEquals(2, project.getAttachFileSize());
        assertTrue(project.getCreateTime() > 0);
        assertTrue(project.getUpdateTime() > 0);
    }

    @Test
    void Should_GetThreeProjects_When_GetAllProjects() {
        createProjectData();

        List<ProjectObject> projects = projectGateway.getAllProjects();

        assertEquals(3, projects.size());
    }

    @Test
    void Should_UpdateSuccess_When_UpdateThirdProject() throws InterruptedException {
        createProjectData();

        ProjectObject project = projectGateway.get(3);
        Thread.sleep(100);
        project.setComment("COMMENT")
                .setManager("QAQ")
                .setAttachFileSize(3);
        boolean result = projectGateway.update(project);
        assertTrue(result);

        ProjectObject actualProject = getProjectByName("TEST_PROJECT_3");
        Objects.requireNonNull(actualProject);
        assertEquals(project.getId(), actualProject.getId());
        assertEquals(project.getName(), actualProject.getName());
        assertEquals("COMMENT", actualProject.getComment());
        assertEquals("QAQ", actualProject.getManager());
        assertEquals(3, actualProject.getAttachFileSize());
        assertEquals(project.getCreateTime(), actualProject.getCreateTime());
        assertTrue(actualProject.getUpdateTime() > project.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneProject() {
        createProjectData();

        boolean result = projectGateway.delete(2);

        assertTrue(result);
        ProjectObject project = projectGateway.get(2);
        assertNull(project);
        List<ProjectObject> projects = projectGateway.getAllProjects();
        assertEquals(2, projects.size());
    }

    @Test
    void testGetScrumRole() {
        insertDataToDB(List.of(
                "INSERT INTO `scrum_role` VALUES(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 1, 1650806920883, 1650806920883)",
                "INSERT INTO `scrum_role` VALUES(2, 1, 0, 1, 0, 1, 0, 1, 0, 1, 2, 3, 1650806920884, 1650806920884)",
                "INSERT INTO `scrum_role` VALUES(3, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2, 5, 1650806920885, 1650806920885)"
        ));

        ScrumRole role = projectGateway.getScrumRole(2, "TEST_PROJECT_1", RoleEnum.ProductOwner);
        assertTrue(role.getAccessProductBacklog());
        assertTrue(role.getAccessReleasePlan());
        assertTrue(role.getAccessRetrospective());
        assertTrue(role.getAccessSprintBacklog());
        assertTrue(role.getAccessSprintPlan());
        assertTrue(role.getAccessTaskBoard());
        assertTrue(role.getAccessUnplannedItem());
        assertTrue(role.getEditProject());
        assertTrue(role.getReadReport());

        role = projectGateway.getScrumRole(2, "TEST_PROJECT_1", RoleEnum.ScrumTeam);
        assertTrue(role.getAccessProductBacklog());
        assertTrue(role.getAccessReleasePlan());
        assertFalse(role.getAccessRetrospective());
        assertFalse(role.getAccessSprintBacklog());
        assertFalse(role.getAccessSprintPlan());
        assertTrue(role.getAccessTaskBoard());
        assertTrue(role.getAccessUnplannedItem());
        assertTrue(role.getEditProject());
        assertFalse(role.getReadReport());

        role = projectGateway.getScrumRole(2, "TEST_PROJECT_1", RoleEnum.Guest);
        assertTrue(role.getAccessProductBacklog());
        assertFalse(role.getAccessReleasePlan());
        assertFalse(role.getAccessRetrospective());
        assertFalse(role.getAccessSprintBacklog());
        assertFalse(role.getAccessSprintPlan());
        assertFalse(role.getAccessTaskBoard());
        assertFalse(role.getAccessUnplannedItem());
        assertTrue(role.getEditProject());
        assertFalse(role.getReadReport());
    }

    @Test
    void testUpdateScrumRole() {
        insertDataToDB(List.of(
                "INSERT INTO `scrum_role` VALUES(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2, 5, 1650806920885, 1650806920885)"
        ));

        ScrumRole role = projectGateway.getScrumRole(2, "TEST_PROJECT_1", RoleEnum.Guest);
        role.setAccessProductBacklog(false);
        role.setAccessReleasePlan(false);
        role.setAccessRetrospective(false);
        role.setAccessSprintBacklog(false);
        role.setAccessSprintPlan(false);
        role.setAccessTaskBoard(false);
        role.setAccessUnplannedItem(false);
        role.setEditProject(false);
        role.setReadReport(false);
        assertTrue(projectGateway.updateScrumRole(2, RoleEnum.Guest, role));

        ScrumRole updated = projectGateway.getScrumRole(2, "TEST_PROJECT_1", RoleEnum.Guest);
        assertFalse(updated.getAccessProductBacklog());
        assertFalse(updated.getAccessReleasePlan());
        assertFalse(updated.getAccessRetrospective());
        assertFalse(updated.getAccessSprintBacklog());
        assertFalse(updated.getAccessSprintPlan());
        assertFalse(updated.getAccessTaskBoard());
        assertFalse(updated.getAccessUnplannedItem());
        assertFalse(updated.getEditProject());
        assertFalse(updated.getReadReport());
    }
}
