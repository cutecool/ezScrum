package com.ezscrum.dao;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

import com.ezscrum.dao.consts.AccountFieldsConsts;
import com.ezscrum.dao.consts.AttachFileConsts;
import com.ezscrum.dao.consts.HistoryFieldConsts;
import com.ezscrum.dao.consts.ProjectFieldsConsts;
import com.ezscrum.dao.consts.ProjectRoleFieldConsts;
import com.ezscrum.dao.consts.ReleaseFieldConsts;
import com.ezscrum.dao.consts.RetrospectiveFieldConsts;
import com.ezscrum.dao.consts.ScrumRoleFieldConsts;
import com.ezscrum.dao.consts.SequenceFieldConsts;
import com.ezscrum.dao.consts.SprintFieldConsts;
import com.ezscrum.dao.consts.StoryFieldConsts;
import com.ezscrum.dao.consts.SystemFieldConsts;
import com.ezscrum.dao.consts.TagFieldConsts;
import com.ezscrum.dao.consts.TaskFieldConsts;
import com.ezscrum.dao.consts.TokenFieldConsts;
import com.ezscrum.dao.consts.UnplannedFieldConsts;
import com.ezscrum.dao.enums.HistoryType;
import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.enums.RoleEnum;
import com.ezscrum.dao.enums.TaskStatus;
import com.ezscrum.dao.enums.UnplannedStatus;
import com.ezscrum.dao.vo.AccountObject;
import com.ezscrum.dao.vo.AttachFileObject;
import com.ezscrum.dao.vo.HistoryObject;
import com.ezscrum.dao.vo.ProjectObject;
import com.ezscrum.dao.vo.ProjectRole;
import com.ezscrum.dao.vo.ReleaseObject;
import com.ezscrum.dao.vo.RetrospectiveObject;
import com.ezscrum.dao.vo.ScrumRole;
import com.ezscrum.dao.vo.SequenceObject;
import com.ezscrum.dao.vo.SprintObject;
import com.ezscrum.dao.vo.StoryObject;
import com.ezscrum.dao.vo.SystemRole;
import com.ezscrum.dao.vo.TagObject;
import com.ezscrum.dao.vo.TaskObject;
import com.ezscrum.dao.vo.TokenObject;
import com.ezscrum.dao.vo.UnplannedObject;
import com.ezscrum.util.DateUtil;

@SpringBootTest
@ActiveProfiles("test")
public abstract class BaseDaoTest {

    private static volatile boolean schemaInitialized = false;

    @Autowired
    protected DataSource dataSource;

    @Autowired
    protected JdbcClient jdbcClient;

    @BeforeEach
    void ensureSchemaInitialized() throws IOException, SQLException {
        if (!schemaInitialized) {
            synchronized (BaseDaoTest.class) {
                if (!schemaInitialized) {
                    initializeSchema();
                    schemaInitialized = true;
                }
            }
        }
    }

    private void initializeSchema() throws IOException, SQLException {
        ClassPathResource resource = new ClassPathResource("schema-test.sql");
        String content;
        try (InputStream is = resource.getInputStream()) {
            content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            for (String line : content.split("\\R")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    protected void clearAllData() {
        List<String> tables = List.of(
                "account", "attach_file", "history", "issue_partner_relation",
                "project_role", "project", "release", "release_tl_sprint",
                "retrospective", "scrum_role", "sprint", "story",
                "story_tag_relation", "tag", "task", "unplanned",
                "token", "system", "sequence"
        );
        for (String table : tables) {
            jdbcClient.sql("TRUNCATE `" + table + "`").update();
        }
    }

    protected void insertDataToDB(List<String> sqlStatements) {
        for (String sql : sqlStatements) {
            jdbcClient.sql(sql).update();
        }
    }

    protected void createProjectData() {
        insertDataToDB(List.of(
                "INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883)",
                "INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884)",
                "INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885)",
                "INSERT INTO `sequence` VALUES(1, 0, 0, 0, 0, 1)"
        ));
    }

    protected void createProjectRoleData() {
        insertDataToDB(List.of(
                "INSERT INTO `project_role` VALUES(1, 2, 2, 4, 1650806920883, 1650806920883)",
                "INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884)",
                "INSERT INTO `project_role` VALUES(3, 3, 2, 2, 1650806920885, 1650806920885)"
        ));
    }

    protected void createSystemData() {
        insertDataToDB(List.of(
                "INSERT INTO `system` VALUES(1, 2, 'user')",
                "INSERT INTO `system` VALUES(2, 3, 'admin,user')",
                "INSERT INTO `system` VALUES(3, 4, 'user')"
        ));
    }

    protected void createAccountData() {
        insertDataToDB(List.of(
                "INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883)",
                "INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884)",
                "INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void createReleaseData() {
        insertDataToDB(List.of(
                "INSERT INTO `release` VALUES(1, 111, 'TEST_RELEASE_1', 'TEST_DESC_1', '2022-05-01 00:00:00', '2023-05-01 00:00:00', 1, 1650806920883, 1650806920883)",
                "INSERT INTO `release` VALUES(2, 222, 'TEST_RELEASE_2', 'TEST_DESC_2', '2022-05-02 00:00:00', '2023-05-02 00:00:00', 2, 1650806920884, 1650806920884)",
                "INSERT INTO `release` VALUES(3, 333, 'TEST_RELEASE_3', 'TEST_DESC_3', '2022-05-03 00:00:00', '2023-05-03 00:00:00', 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void createSprintData() {
        insertDataToDB(List.of(
                "INSERT INTO `sprint` VALUES(1, 111, 'TEST_SPRINT_1', 2, 5, 150, 60, '2022-05-01 00:00:00', '2022-05-14 00:00:00', '2022-05-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920883, 1650806920883)",
                "INSERT INTO `sprint` VALUES(2, 222, 'TEST_SPRINT_2', 3, 6, 200, 70, '2022-05-15 00:00:00', '2022-06-04 00:00:00', '2022-06-13 09:00:00', 'Room 222', 'DAILY INFO', 2, 1650806920884, 1650806920884)",
                "INSERT INTO `sprint` VALUES(3, 333, 'TEST_SPRINT_3', 4, 7, 300, 80, '2022-06-05 00:00:00', '2022-07-02 00:00:00', '2022-07-01 09:00:00', 'Room 333', 'DAILY INFO', 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void create9SprintData() {
        insertDataToDB(List.of(
                "INSERT INTO `sprint` VALUES(1, 111, 'TEST_SPRINT_1', 2, 10, 200, 60, '2021-05-01 00:00:00', '2021-05-14 00:00:00', '2021-05-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920883, 1650806920883)",
                "INSERT INTO `sprint` VALUES(2, 222, 'TEST_SPRINT_2', 2, 10, 200, 70, '2021-05-15 00:00:00', '2021-05-30 00:00:00', '2021-05-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920884, 1650806920884)",
                "INSERT INTO `sprint` VALUES(3, 333, 'TEST_SPRINT_3', 2, 10, 200, 60, '2021-06-01 00:00:00', '2021-06-14 00:00:00', '2021-06-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920885, 1650806920885)",
                "INSERT INTO `sprint` VALUES(4, 444, 'TEST_SPRINT_4', 2, 10, 200, 70, '2021-06-15 00:00:00', '2021-06-30 00:00:00', '2021-06-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920886, 1650806920886)",
                "INSERT INTO `sprint` VALUES(5, 555, 'TEST_SPRINT_5', 2, 10, 200, 60, '2021-07-01 00:00:00', '2021-07-14 00:00:00', '2021-07-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920887, 1650806920887)",
                "INSERT INTO `sprint` VALUES(6, 666, 'TEST_SPRINT_6', 2, 10, 200, 70, '2021-07-15 00:00:00', '2021-07-30 00:00:00', '2021-07-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920888, 1650806920888)",
                "INSERT INTO `sprint` VALUES(7, 777, 'TEST_SPRINT_7', 2, 10, 200, 60, '2021-08-01 00:00:00', '2021-08-14 00:00:00', '2021-08-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920889, 1650806920889)",
                "INSERT INTO `sprint` VALUES(8, 888, 'TEST_SPRINT_8', 2, 10, 200, 70, '2021-08-15 00:00:00', '2021-08-30 00:00:00', '2021-08-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920890, 1650806920890)",
                "INSERT INTO `sprint` VALUES(9, 999, 'TEST_SPRINT_9', 2, 10, 200, 70, '2021-09-15 00:00:00', '2021-09-30 00:00:00', '2021-09-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920891, 1650806920891)"
        ));
    }

    protected void createStoryData() {
        insertDataToDB(List.of(
                "INSERT INTO `story` VALUES(1, 111, 'TEST_STORY_1', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, '1', 1650806920883, 1650806920883)",
                "INSERT INTO `story` VALUES(2, 222, 'TEST_STORY_2', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 2, null, 1650806920884, 1650806920884)",
                "INSERT INTO `story` VALUES(3, 333, 'TEST_STORY_3', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 1, '2', 1650806920885, 1650806920885)"
        ));
    }

    protected void create9StoryData() {
        insertDataToDB(List.of(
                "INSERT INTO `story` VALUES(1, 1, 'TEST_STORY_1', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, 1, 1650806920883, 1650806920883)",
                "INSERT INTO `story` VALUES(2, 2, 'TEST_STORY_2', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, null, 1650806920884, 1650806920884)",
                "INSERT INTO `story` VALUES(3, 3, 'TEST_STORY_3', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 1, 1, 1650806920885, 1650806920885)",
                "INSERT INTO `story` VALUES(4, 1, 'TEST_STORY_4', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 2, 2, 1650806920883, 1650806920883)",
                "INSERT INTO `story` VALUES(5, 2, 'TEST_STORY_5', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 2, 2, 1650806920884, 1650806920884)",
                "INSERT INTO `story` VALUES(6, 3, 'TEST_STORY_6', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 2, 2, 1650806920885, 1650806920885)",
                "INSERT INTO `story` VALUES(7, 4, 'TEST_STORY_7', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, 3, 1650806920883, 1650806920883)",
                "INSERT INTO `story` VALUES(8, 5, 'TEST_STORY_8', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, null, 1650806920884, 1650806920884)",
                "INSERT INTO `story` VALUES(9, 6, 'TEST_STORY_9', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 1, 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void createTaskData() {
        insertDataToDB(List.of(
                "INSERT INTO `task` VALUES(1, 111, 'TEST_TASK_1', 123, 13, 3, 1, 'TEST_NOTE', 'new', 1, '1', 1650806920883, 1650806920883)",
                "INSERT INTO `task` VALUES(2, 222, 'TEST_TASK_2', 234, 15, 5, 3, 'TEST_NOTE', 'assigned', 2, null, 1650806920884, 1650806920884)",
                "INSERT INTO `task` VALUES(3, 333, 'TEST_TASK_3', 345, 18, 8, 5, 'TEST_NOTE', 'closed', 1, '2', 1650806920885, 1650806920885)"
        ));
    }

    protected void create9TaskData() {
        insertDataToDB(List.of(
                "INSERT INTO `task` VALUES(1, 1, 'TEST_TASK_1', 123, 5, 1, 1, 'TEST_NOTE', 'new', 1, 1, 1650806920883, 1650806920883)",
                "INSERT INTO `task` VALUES(2, 2, 'TEST_TASK_2', 234, 8, 2, 3, 'TEST_NOTE', 'assigned', 1, null, 1650806920884, 1650806920884)",
                "INSERT INTO `task` VALUES(3, 3, 'TEST_TASK_3', 345, 13, 3, 5, 'TEST_NOTE', 'closed', 1, 1, 1650806920885, 1650806920885)",
                "INSERT INTO `task` VALUES(4, 1, 'TEST_TASK_4', 123, 5, 1, 1, 'TEST_NOTE', 'new', 2, 3, 1650806920883, 1650806920883)",
                "INSERT INTO `task` VALUES(5, 2, 'TEST_TASK_5', 234, 8, 2, 3, 'TEST_NOTE', 'assigned', 2, 3, 1650806920884, 1650806920884)",
                "INSERT INTO `task` VALUES(6, 3, 'TEST_TASK_6', 345, 13, 3, 5, 'TEST_NOTE', 'closed', 2, 3, 1650806920885, 1650806920885)",
                "INSERT INTO `task` VALUES(7, 4, 'TEST_TASK_7', 123, 5, 1, 1, 'TEST_NOTE', 'new', 1, 2, 1650806920883, 1650806920883)",
                "INSERT INTO `task` VALUES(8, 5, 'TEST_TASK_8', 234, 8, 2, 3, 'TEST_NOTE', 'assigned', 1, null, 1650806920884, 1650806920884)",
                "INSERT INTO `task` VALUES(9, 6, 'TEST_TASK_9', 345, 13, 3, 5, 'TEST_NOTE', 'closed', 1, 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void createIssuePartnersData() {
        insertDataToDB(List.of(
                "INSERT INTO `issue_partner_relation` VALUES(1, 1, 111, 1, 1)",
                "INSERT INTO `issue_partner_relation` VALUES(2, 1, 111, 1, 2)",
                "INSERT INTO `issue_partner_relation` VALUES(3, 2, 222, 2, 3)",
                "INSERT INTO `issue_partner_relation` VALUES(4, 1, 333, 1, 1)",
                "INSERT INTO `issue_partner_relation` VALUES(5, 1, 444, 2, 4)",
                "INSERT INTO `issue_partner_relation` VALUES(6, 1, 444, 2, 3)",
                "INSERT INTO `issue_partner_relation` VALUES(7, 2, 555, 3, 2)",
                "INSERT INTO `issue_partner_relation` VALUES(8, 1, 666, 4, 1)"
        ));
    }

    protected void createAttachFileData() {
        insertDataToDB(List.of(
                "INSERT INTO `attach_file` VALUES(1, 1, 111, 1, 'test1.txt', 'THIS_IS_ENCODING_FILE_NAME1', 5, 'text/plain', '123', 1656601087768)",
                "INSERT INTO `attach_file` VALUES(2, 1, 111, 1, 'test2.txt', 'THIS_IS_ENCODING_FILE_NAME2', 5, 'text/plain', '456', 1656601087769)",
                "INSERT INTO `attach_file` VALUES(3, 2, 333, 3, 'test3.txt', 'THIS_IS_ENCODING_FILE_NAME3', 5, 'text/plain', '789', 1656601087770)",
                "INSERT INTO `attach_file` VALUES(4, 1, 444, 1, 'test4.txt', 'THIS_IS_ENCODING_FILE_NAME4', 5, 'text/plain', '159', 1656601087771)"
        ));
    }

    protected void createRetrospectiveData() {
        insertDataToDB(List.of(
                "INSERT INTO `retrospective` VALUES(1, 111, 'RETROSPECTIVE_1', 'TEST_DESC', 'Good', 'new', 1, 1, 1650806920883, 1650806920883)",
                "INSERT INTO `retrospective` VALUES(2, 222, 'RETROSPECTIVE_2', 'TEST_DESC', 'Good', 'closed', 1, 1, 1650806920884, 1650806920884)",
                "INSERT INTO `retrospective` VALUES(3, 333, 'RETROSPECTIVE_3', 'TEST_DESC', 'Improvement', 'resolved', 2, 2, 1650806920885, 1650806920885)"
        ));
    }

    protected void createUnplannedData() {
        insertDataToDB(List.of(
                "INSERT INTO `unplanned` VALUES(1, 111, 'UNPLANNED_1', 1, 8, 8, 'TEST_NOTE', 'new', 1, 1, 1650806920883, 1650806920883)",
                "INSERT INTO `unplanned` VALUES(2, 222, 'UNPLANNED_2', 2, 5, 5, 'TEST_NOTE', 'assigned', 1, 1, 1650806920884, 1650806920884)",
                "INSERT INTO `unplanned` VALUES(3, 333, 'UNPLANNED_3', 1, 3, 3, 'TEST_NOTE', 'closed', 2, 2, 1650806920885, 1650806920885)"
        ));
    }

    protected void create9UnplannedData() {
        insertDataToDB(List.of(
                "INSERT INTO `unplanned` VALUES(1, 1, 'UNPLANNED_1', 123, 5, 1, 'TEST_NOTE', 'new', 1, 1, 1650806920883, 1650806920883)",
                "INSERT INTO `unplanned` VALUES(2, 2, 'UNPLANNED_2', 234, 8, 2, 'TEST_NOTE', 'assigned', 1, 0, 1650806920884, 1650806920884)",
                "INSERT INTO `unplanned` VALUES(3, 3, 'UNPLANNED_3', 345, 13, 3, 'TEST_NOTE', 'closed', 1, 1, 1650806920885, 1650806920885)",
                "INSERT INTO `unplanned` VALUES(4, 1, 'UNPLANNED_4', 123, 5, 1, 'TEST_NOTE', 'new', 2, 3, 1650806920883, 1650806920883)",
                "INSERT INTO `unplanned` VALUES(5, 2, 'UNPLANNED_5', 234, 8, 2, 'TEST_NOTE', 'assigned', 2, 3, 1650806920884, 1650806920884)",
                "INSERT INTO `unplanned` VALUES(6, 3, 'UNPLANNED_6', 345, 13, 3, 'TEST_NOTE', 'closed', 2, 3, 1650806920885, 1650806920885)",
                "INSERT INTO `unplanned` VALUES(7, 4, 'UNPLANNED_7', 123, 5, 1, 'TEST_NOTE', 'new', 1, 2, 1650806920883, 1650806920883)",
                "INSERT INTO `unplanned` VALUES(8, 5, 'UNPLANNED_8', 234, 8, 2, 'TEST_NOTE', 'assigned', 1, 0, 1650806920884, 1650806920884)",
                "INSERT INTO `unplanned` VALUES(9, 6, 'UNPLANNED_9', 345, 13, 3, 'TEST_NOTE', 'closed', 1, 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void createTagData() {
        insertDataToDB(List.of(
                "INSERT INTO `tag` VALUES(1, 111, 'TEST_TAG_1', 1, 1650806920883, 1650806920883)",
                "INSERT INTO `tag` VALUES(2, 222, 'TEST_TAG_2', 2, 1650806920884, 1650806920884)",
                "INSERT INTO `tag` VALUES(3, 333, 'TEST_TAG_3', 1, 1650806920885, 1650806920885)"
        ));
    }

    protected void create9TagData() {
        insertDataToDB(List.of(
                "INSERT INTO `tag` VALUES(1, 111, 'TEST_TAG_1', 1, 1650806920883, 1650806920883)",
                "INSERT INTO `tag` VALUES(2, 222, 'TEST_TAG_2', 2, 1650806920884, 1650806920884)",
                "INSERT INTO `tag` VALUES(3, 333, 'TEST_TAG_3', 1, 1650806920885, 1650806920885)",
                "INSERT INTO `tag` VALUES(4, 444, 'TEST_TAG_4', 1, 1650806920886, 1650806920886)",
                "INSERT INTO `tag` VALUES(5, 555, 'TEST_TAG_5', 2, 1650806920887, 1650806920887)",
                "INSERT INTO `tag` VALUES(6, 666, 'TEST_TAG_6', 1, 1650806920888, 1650806920888)",
                "INSERT INTO `tag` VALUES(7, 777, 'TEST_TAG_7', 1, 1650806920889, 1650806920889)",
                "INSERT INTO `tag` VALUES(8, 888, 'TEST_TAG_8', 2, 1650806920880, 1650806920880)",
                "INSERT INTO `tag` VALUES(9, 999, 'TEST_TAG_9', 1, 1650806920881, 1650806920881)"
        ));
    }

    protected void createStoryTagRelationData() {
        insertDataToDB(List.of(
                "INSERT INTO `story_tag_relation` VALUES(1, 1, 111, 1)",
                "INSERT INTO `story_tag_relation` VALUES(2, 2, 222, 2)",
                "INSERT INTO `story_tag_relation` VALUES(3, 3, 333, 1)",
                "INSERT INTO `story_tag_relation` VALUES(4, 4, 333, 1)",
                "INSERT INTO `story_tag_relation` VALUES(5, 3, 444, 1)",
                "INSERT INTO `story_tag_relation` VALUES(6, 4, 444, 1)",
                "INSERT INTO `story_tag_relation` VALUES(7, 5, 555, 2)",
                "INSERT INTO `story_tag_relation` VALUES(8, 6, 222, 2)"
        ));
    }

    protected void createTokenData() {
        insertDataToDB(List.of(
                "INSERT INTO `token` VALUES(1, 11, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM', 1650806920883, 1650806920883)",
                "INSERT INTO `token` VALUES(2, 22, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM', 1650806920884, 1650806920884)",
                "INSERT INTO `token` VALUES(3, 33, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM', 1650806920885, 1650806920885)",
                "INSERT INTO `token` VALUES(4, 22, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM2', 1650806920886, 1650806920886)"
        ));
    }

    protected void createHistoryData() {
        insertDataToDB(List.of(
                "INSERT INTO `history` VALUES(1, 11, 1, 51, null, 1, 123, 1650806920883)",
                "INSERT INTO `history` VALUES(2, 11, 1, 2, '13', 1, 123, 1650806920884)",
                "INSERT INTO `history` VALUES(3, 11, 1, 4, '13', 1, 123, 1650806920885)",
                "INSERT INTO `history` VALUES(4, 12, 2, 50, null, 1, 124, 1650806920883)",
                "INSERT INTO `history` VALUES(5, 12, 2, 1, 'Test', 1, 124, 1650806920884)",
                "INSERT INTO `history` VALUES(6, 13, 3, 52, null, 1, 125, 1650806920885)"
        ));
    }

    protected AccountObject getAccountById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + AccountFieldsConsts.TABLE_NAME + "` WHERE `" + AccountFieldsConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new AccountObject()
                        .setId(rs.getLong(AccountFieldsConsts.ID))
                        .setUsername(rs.getString(AccountFieldsConsts.ACCOUNT))
                        .setNickName(rs.getString(AccountFieldsConsts.NICK_NAME))
                        .setEmail(rs.getString(AccountFieldsConsts.EMAIL))
                        .setPassword(rs.getString(AccountFieldsConsts.PASSWORD))
                        .setEnable(rs.getBoolean(AccountFieldsConsts.ENABLE))
                        .setCreateTime(rs.getLong(AccountFieldsConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(AccountFieldsConsts.UPDATE_TIME)))
                .optional()
                .orElseGet(AccountObject::new);
    }

    protected ProjectObject getProjectByName(String name) {
        return jdbcClient.sql("SELECT * FROM `" + ProjectFieldsConsts.TABLE_NAME + "` WHERE `" + ProjectFieldsConsts.NAME + "` = ?")
                .param(name)
                .query((rs, rowNum) -> new ProjectObject()
                        .setId(rs.getLong(ProjectFieldsConsts.ID))
                        .setName(rs.getString(ProjectFieldsConsts.NAME))
                        .setComment(rs.getString(ProjectFieldsConsts.COMMENT))
                        .setManager(rs.getString(ProjectFieldsConsts.PRODUCT_OWNER))
                        .setAttachFileSize(rs.getLong(ProjectFieldsConsts.ATTATCH_MAX_SIZE))
                        .setCreateTime(rs.getLong(ProjectFieldsConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(ProjectFieldsConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected ProjectRole getProjectRoleById(long roleId) {
        return jdbcClient.sql("SELECT * FROM `" + ProjectRoleFieldConsts.TABLE_NAME + "` WHERE `" + ProjectRoleFieldConsts.ID + "` = ?")
                .param(roleId)
                .query((rs, rowNum) -> {
                    ProjectRole projectRole = new ProjectRole();
                    projectRole.setId(rs.getLong(ProjectRoleFieldConsts.ID));
                    projectRole.setProjectId(rs.getLong(ProjectRoleFieldConsts.PROJECT_ID));
                    projectRole.setAccountId(rs.getLong(ProjectRoleFieldConsts.ACCOUNT_ID));
                    projectRole.setRole(RoleEnum.getRoleByIndex(rs.getInt(ProjectRoleFieldConsts.ROLE)));
                    projectRole.setCreateTime(rs.getLong(ProjectRoleFieldConsts.CREATE_TIME));
                    projectRole.setUpdateTime(rs.getLong(ProjectRoleFieldConsts.UPDATE_TIME));
                    return projectRole;
                })
                .optional()
                .orElseGet(ProjectRole::new);
    }

    protected SystemRole getSystemRoleById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + SystemFieldConsts.TABLE_NAME + "` WHERE `" + SystemFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> {
                    SystemRole role = new SystemRole();
                    role.setId(rs.getLong(SystemFieldConsts.ID));
                    role.setAccountId(rs.getLong(SystemFieldConsts.ACCOUNT_ID));
                    role.setRole(rs.getString(SystemFieldConsts.ROLE));
                    return role;
                })
                .optional()
                .orElseGet(SystemRole::new);
    }

    protected List<ScrumRole> getScrumRoleByPid(long pid, String projectName) {
        return jdbcClient.sql("SELECT * FROM `" + ScrumRoleFieldConsts.TABLE_NAME + "` WHERE `" + ScrumRoleFieldConsts.PROJECT_ID + "` = ? ORDER BY `" + ScrumRoleFieldConsts.ID + "` ASC")
                .param(pid)
                .query((rs, rowNum) -> {
                    RoleEnum roleEnum = RoleEnum.getRoleByIndex(rs.getInt(ScrumRoleFieldConsts.ROLE));
                    return convertScrumRole(projectName, roleEnum.name(), rs);
                })
                .list();
    }

    private ScrumRole convertScrumRole(String projectName, String role, ResultSet result) throws SQLException {
        ScrumRole scrumRole = new ScrumRole();
        scrumRole.setProjectName(projectName);
        scrumRole.setRoleName(role);
        scrumRole.setisGuest(RoleEnum.Guest == RoleEnum.valueOf(role));
        scrumRole.setAccessProductBacklog(result.getBoolean(ScrumRoleFieldConsts.ACCESS_PRODUCT_BACKLOG));
        scrumRole.setAccessReleasePlan(result.getBoolean(ScrumRoleFieldConsts.ACCESS_RELEASE_PLAN));
        scrumRole.setReadReport(result.getBoolean(ScrumRoleFieldConsts.ACCESS_REPORT));
        scrumRole.setAccessRetrospective(result.getBoolean(ScrumRoleFieldConsts.ACCESS_RETROSPECTIVE));
        scrumRole.setAccessSprintBacklog(result.getBoolean(ScrumRoleFieldConsts.ACCESS_SPRINT_BACKLOG));
        scrumRole.setAccessSprintPlan(result.getBoolean(ScrumRoleFieldConsts.ACCESS_SPRINT_PLAN));
        scrumRole.setAccessUnplannedItem(result.getBoolean(ScrumRoleFieldConsts.ACCESS_UNPLANNED));
        scrumRole.setAccessTaskBoard(result.getBoolean(ScrumRoleFieldConsts.ACCESS_TASKBOARD));
        scrumRole.setEditProject(result.getBoolean(ScrumRoleFieldConsts.ACCESS_EDIT_PROJECT));
        return scrumRole;
    }

    protected SequenceObject getSequenceByPid(long pid) {
        return jdbcClient.sql("SELECT * FROM `" + SequenceFieldConsts.TABLE_NAME + "` WHERE `" + SequenceFieldConsts.PROJECT_ID + "` = ?")
                .param(pid)
                .query((rs, rowNum) -> {
                    SequenceObject sequence = new SequenceObject();
                    sequence.setProjectId(rs.getLong(SequenceFieldConsts.PROJECT_ID));
                    sequence.setReleaseIndex(rs.getLong(SequenceFieldConsts.RELEASE_ID));
                    sequence.setSprintIndex(rs.getLong(SequenceFieldConsts.SPRINT_ID));
                    sequence.setIssueIndex(rs.getLong(SequenceFieldConsts.ISSUE_ID));
                    sequence.setTagIndex(rs.getLong(SequenceFieldConsts.TAG_ID));
                    sequence.setIncrement(rs.getLong(SequenceFieldConsts.INCREMENT));
                    return sequence;
                })
                .single();
    }

    protected ReleaseObject getReleaseById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + ReleaseFieldConsts.TABLE_NAME + "` WHERE `" + ReleaseFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new ReleaseObject()
                        .setId(rs.getLong(ReleaseFieldConsts.ID))
                        .setReleaseId(rs.getLong(ReleaseFieldConsts.RELEASE_ID))
                        .setProjectId(rs.getLong(ReleaseFieldConsts.PROJECT_ID))
                        .setName(rs.getString(ReleaseFieldConsts.NAME))
                        .setDescription(rs.getString(ReleaseFieldConsts.DESCRIPTION))
                        .setStartDate(DateUtil.dateToString(rs.getDate(ReleaseFieldConsts.START_DATE)))
                        .setDueDate(DateUtil.dateToString(rs.getDate(ReleaseFieldConsts.END_DATE)))
                        .setCreateTime(rs.getLong(ReleaseFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(ReleaseFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected SprintObject getSprintById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + SprintFieldConsts.TABLE_NAME + "` WHERE `" + SprintFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new SprintObject()
                        .setId(rs.getLong(SprintFieldConsts.ID))
                        .setProjectId(rs.getLong(SprintFieldConsts.PROJECT_ID))
                        .setSprintId(rs.getLong(SprintFieldConsts.SPRINT_ID))
                        .setGoal(rs.getString(SprintFieldConsts.GOAL))
                        .setInterval(rs.getInt(SprintFieldConsts.INTERVAL))
                        .setMembers(rs.getInt(SprintFieldConsts.MEMBERS))
                        .setAvailableHours(rs.getInt(SprintFieldConsts.AVAILABLE_HOURS))
                        .setFocusFactor(rs.getInt(SprintFieldConsts.FOCUS_FACTOR))
                        .setStartDate(DateUtil.convertDBDateToJavaDate(rs.getDate(SprintFieldConsts.START_DATE)))
                        .setEndDate(DateUtil.convertDBDateToJavaDate(rs.getDate(SprintFieldConsts.END_DATE)))
                        .setDemoDate(DateUtil.convertDBDateToJavaDate(rs.getDate(SprintFieldConsts.DEMO_DATE)))
                        .setDemoPlace(rs.getString(SprintFieldConsts.DEMO_PLACE))
                        .setDailyInfo(rs.getString(SprintFieldConsts.DAILY_INFO))
                        .setCreateTime(rs.getLong(SprintFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(SprintFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected StoryObject getStoryById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + StoryFieldConsts.TABLE_NAME + "` WHERE `" + StoryFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new StoryObject()
                        .setId(rs.getLong(StoryFieldConsts.ID))
                        .setStoryId(rs.getLong(StoryFieldConsts.STORY_ID))
                        .setProjectId(rs.getLong(StoryFieldConsts.PROJECT_ID))
                        .setName(rs.getString(StoryFieldConsts.NAME))
                        .setStatus(rs.getInt(StoryFieldConsts.STATUS))
                        .setEstimate(rs.getInt(StoryFieldConsts.ESTIMATION))
                        .setImportance(rs.getInt(StoryFieldConsts.IMPORTANCE))
                        .setValue(rs.getInt(StoryFieldConsts.VALUE))
                        .setNotes(rs.getString(StoryFieldConsts.NOTES))
                        .setHowToDemo(rs.getString(StoryFieldConsts.HOW_TO_DEMO))
                        .setSprintId(toLong(rs.getObject(StoryFieldConsts.SPRINT_ID)))
                        .setCreateTime(rs.getLong(StoryFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(StoryFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected TaskObject getTaskById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + TaskFieldConsts.TABLE_NAME + "` WHERE `" + TaskFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new TaskObject()
                        .setId(rs.getLong(TaskFieldConsts.ID))
                        .setTaskId(rs.getLong(TaskFieldConsts.TASK_ID))
                        .setProjectId(rs.getLong(TaskFieldConsts.PROJECT_ID))
                        .setName(rs.getString(TaskFieldConsts.NAME))
                        .setHandlerId(rs.getLong(TaskFieldConsts.HANDLER))
                        .setEstimate(rs.getDouble(TaskFieldConsts.ESTIMATION))
                        .setRemains(rs.getDouble(TaskFieldConsts.REMAIN))
                        .setActual(rs.getDouble(TaskFieldConsts.ACTUAL))
                        .setStatus(TaskStatus.parse(rs.getString(TaskFieldConsts.STATUS)))
                        .setNotes(rs.getString(TaskFieldConsts.NOTES))
                        .setStoryId(toLong(rs.getObject(TaskFieldConsts.STORY_ID)))
                        .setCreateTime(rs.getLong(TaskFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(TaskFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected AttachFileObject getAttachFileById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + AttachFileConsts.TABLE_NAME + "` WHERE `" + AttachFileConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new AttachFileObject()
                        .setId(rs.getLong(AttachFileConsts.ID))
                        .setProjectId(rs.getLong(AttachFileConsts.PROJECT_ID))
                        .setIssueId(rs.getLong(AttachFileConsts.ISSUE_ID))
                        .setIssueType(IssueType.getTypeByIndex(rs.getInt(AttachFileConsts.ISSUE_TYPE)))
                        .setFileName(rs.getString(AttachFileConsts.FILE_NAME))
                        .setDiskFile(rs.getString(AttachFileConsts.DISK_FILE))
                        .setFileSize(rs.getLong(AttachFileConsts.FILE_SIZE))
                        .setContentType(rs.getString(AttachFileConsts.CONTENT_TYPE))
                        .setCreateTime(rs.getLong(AttachFileConsts.CREATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected RetrospectiveObject getRetrospectiveById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + RetrospectiveFieldConsts.TABLE_NAME + "` WHERE `" + RetrospectiveFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new RetrospectiveObject()
                        .setId(rs.getLong(RetrospectiveFieldConsts.ID))
                        .setRetrospectiveId(rs.getLong(RetrospectiveFieldConsts.RETROSPECTIVE_ID))
                        .setProjectId(rs.getLong(RetrospectiveFieldConsts.PROJECT_ID))
                        .setName(rs.getString(RetrospectiveFieldConsts.NAME))
                        .setDescription(rs.getString(RetrospectiveFieldConsts.DESCRIPTION))
                        .setType(rs.getString(RetrospectiveFieldConsts.TYPE))
                        .setStatus(rs.getString(RetrospectiveFieldConsts.STATUS))
                        .setSprintId(rs.getLong(RetrospectiveFieldConsts.SPRINT_ID))
                        .setCreateTime(rs.getLong(RetrospectiveFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(RetrospectiveFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected UnplannedObject getUnplannedById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + UnplannedFieldConsts.TABLE_NAME + "` WHERE `" + UnplannedFieldConsts.ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new UnplannedObject()
                        .setObjectId(rs.getLong(UnplannedFieldConsts.ID))
                        .setViewId(rs.getLong(UnplannedFieldConsts.UNPLANNED_ID))
                        .setProjectObjectId(rs.getLong(UnplannedFieldConsts.PROJECT_ID))
                        .setName(rs.getString(UnplannedFieldConsts.NAME))
                        .setHandlerId(rs.getLong(UnplannedFieldConsts.HANDLER_ID))
                        .setEstimation(rs.getInt(UnplannedFieldConsts.ESTIMATION))
                        .setActual(rs.getInt(UnplannedFieldConsts.ACTUAL))
                        .setStatus(UnplannedStatus.getStatusByName(rs.getString(UnplannedFieldConsts.STATUS)))
                        .setNotes(rs.getString(UnplannedFieldConsts.NOTES))
                        .setSprintObjectId(rs.getLong(UnplannedFieldConsts.SPRINT_ID))
                        .setCreateTime(rs.getLong(UnplannedFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(UnplannedFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected TagObject getTagById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + TagFieldConsts.TABLE_NAME + "` WHERE `" + TagFieldConsts.OBJECT_ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new TagObject()
                        .setObjectId(rs.getLong(TagFieldConsts.OBJECT_ID))
                        .setViewId(rs.getLong(TagFieldConsts.VIEW_ID))
                        .setProjectId(rs.getLong(TagFieldConsts.PROJECT_ID))
                        .setName(rs.getString(TagFieldConsts.NAME))
                        .setCreateTime(rs.getLong(TagFieldConsts.CREATE_TIME))
                        .setUpdateTime(rs.getLong(TagFieldConsts.UPDATE_TIME)))
                .optional()
                .orElse(null);
    }

    protected TokenObject getTokenById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + TokenFieldConsts.TABLE_NAME + "` WHERE `" + TokenFieldConsts.OBJECT_ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> {
                    TokenObject token = new TokenObject();
                    token.setObjectId(rs.getLong(TokenFieldConsts.OBJECT_ID));
                    token.setAccountObjectId(rs.getLong(TokenFieldConsts.ACCOUNT_OBJECT_ID));
                    token.setPublicToken(rs.getString(TokenFieldConsts.PUBLIC_TOKEN));
                    token.setPrivateToken(rs.getString(TokenFieldConsts.PRIVATE_TOKEN));
                    token.setPlatformType(rs.getString(TokenFieldConsts.PLATFORM_TYPE));
                    token.setCreateTime(rs.getLong(TokenFieldConsts.CREATE_TIME));
                    token.setUpdateTime(rs.getLong(TokenFieldConsts.UPDATE_TIME));
                    return token;
                })
                .optional()
                .orElse(null);
    }

    protected HistoryObject getHistoryById(long id) {
        return jdbcClient.sql("SELECT * FROM `" + HistoryFieldConsts.TABLE_NAME + "` WHERE `" + HistoryFieldConsts.OBJECT_ID + "` = ?")
                .param(id)
                .query((rs, rowNum) -> new HistoryObject()
                        .setObjectId(rs.getLong(HistoryFieldConsts.OBJECT_ID))
                        .setIssueObjectId(rs.getLong(HistoryFieldConsts.ISSUE_OBJECT_ID))
                        .setIssueType(IssueType.getTypeByIndex(rs.getInt(HistoryFieldConsts.ISSUE_TYPE)))
                        .setHistoryType(HistoryType.getTypeByIndex(rs.getInt(HistoryFieldConsts.HISTORY_TYPE)))
                        .setNewValue(rs.getString(HistoryFieldConsts.NEW_VALUE))
                        .setProjectObjectId(rs.getLong(HistoryFieldConsts.PROJECT_OBJECT_ID))
                        .setAccountObjectId(rs.getLong(HistoryFieldConsts.ACCOUNT_OBJECT_ID))
                        .setCreateTime(rs.getLong(HistoryFieldConsts.CREATE_TIME)))
                .optional()
                .orElse(null);
    }

    private static Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long l) {
            return l;
        }
        if (value instanceof BigInteger bi) {
            return bi.longValue();
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        return Long.valueOf(value.toString());
    }
}
