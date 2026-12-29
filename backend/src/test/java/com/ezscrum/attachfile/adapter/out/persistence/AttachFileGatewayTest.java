package com.ezscrum.attachfile.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.attachfile.domain.model.AttachFileObject;

class AttachFileGatewayTest extends BaseGatewayTest {

    @Autowired
    private AttachFileGateway attachFileGateway;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateAttachFile() throws IOException, GatewayCheckException {
        Path testFile = tempDir.resolve("test.txt");
        Files.write(testFile, "123".getBytes(StandardCharsets.UTF_8));

        final long projectId = 1;
        final long issueId = 123;
        final IssueType issueType = IssueType.TASK;
        final String fileName = "test.txt";
        final String diskFile = "THIS_IS_ENCODING_FILE_NAME";
        final long fileSize = Files.size(testFile);
        final String contentType = Files.probeContentType(testFile);

        AttachFileObject attachFile = new AttachFileObject();
        attachFile.setProjectId(projectId);
        attachFile.setIssueId(issueId);
        attachFile.setIssueType(issueType);
        attachFile.setFileName(fileName);
        attachFile.setDiskFile(diskFile);
        attachFile.setFileSize(fileSize);
        attachFile.setContentType(contentType);
        attachFile.setContent(testFile.toFile());

        long id = attachFileGateway.create(attachFile);

        AttachFileObject attachFileFromDB = getAttachFileById(id);
        Objects.requireNonNull(attachFileFromDB);
        assertEquals(id, attachFileFromDB.getId());
        assertEquals(projectId, attachFileFromDB.getProjectId());
        assertEquals(issueId, attachFileFromDB.getIssueId());
        assertEquals(issueType, attachFileFromDB.getIssueType());
        assertEquals(fileName, attachFileFromDB.getFileName());
        assertEquals(diskFile, attachFileFromDB.getDiskFile());
        assertEquals(fileSize, attachFileFromDB.getFileSize());
        assertEquals(contentType, attachFileFromDB.getContentType());
        assertTrue(attachFileFromDB.getCreateTime() > 0);
    }

    @Test
    void Should_GetOneAttachFile_When_GetAttachFileById() throws GatewayCheckException {
        final long id = 2;
        createAttachFileData();

        AttachFileObject attachFile = attachFileGateway.get(id);

        assertNotNull(attachFile);
        assertEquals(id, attachFile.getId());
        assertEquals(1, attachFile.getProjectId());
        assertEquals(111, attachFile.getIssueId());
        assertEquals(IssueType.TASK, attachFile.getIssueType());
        assertEquals("test2.txt", attachFile.getFileName());
        assertEquals("THIS_IS_ENCODING_FILE_NAME2", attachFile.getDiskFile());
        assertEquals(5, attachFile.getFileSize());
        assertEquals("text/plain", attachFile.getContentType());
        assertTrue(attachFile.getCreateTime() > 0);
    }

    @Test
    void Should_GetOneAttachFile_When_GetAttachFileByStoryId() throws GatewayCheckException {
        final long storyUniqueId = 333;
        createAttachFileData();

        List<AttachFileObject> attachFiles = attachFileGateway.getAttachFilesByStoryId(storyUniqueId);

        assertEquals(1, attachFiles.size());
        assertEquals(3, attachFiles.get(0).getId());
    }

    @Test
    void Should_GetTwoAttachFile_When_GetAttachFileByTaskId() throws GatewayCheckException {
        final long taskUniqueId = 111;
        createAttachFileData();

        List<AttachFileObject> attachFiles = attachFileGateway.getAttachFilesByTaskId(taskUniqueId);

        assertEquals(2, attachFiles.size());
        assertEquals(1, attachFiles.get(0).getId());
        assertEquals(2, attachFiles.get(1).getId());
    }

    @Test
    void Should_NotSupportedAction_When_UpdateAttachFile() {
        AttachFileObject attachFile = new AttachFileObject();

        assertThrows(UnsupportedOperationException.class, () -> attachFileGateway.update(attachFile));
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneAttachFile() throws GatewayCheckException {
        createAttachFileData();

        boolean result = attachFileGateway.delete(1);

        assertTrue(result);
        AttachFileObject attachFile = attachFileGateway.get(1);
        assertNull(attachFile);
    }
}
