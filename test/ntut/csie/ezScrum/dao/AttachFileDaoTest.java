package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;

public class AttachFileDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(AttachFileDaoTest.class);

	@Rule
	public TestName testname = new TestName();
	
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}
	
	@Test
	public void Should_CreateSuccess_When_CreateAttachFile() throws IOException, DaoCheckException {
		// Given
		Path testFile = Paths.get("./TestData/test.txt");
		Files.createDirectories(testFile.getParent());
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
		
		// When
		long id = AttachFileDao.getInstance().create(attachFile);
		
		// Then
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
	public void Should_GetOneAttachFile_When_GetAttachFileById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createAttachFileData();
		
		// When
		AttachFileObject attachFile = AttachFileDao.getInstance().get(ID);
		
		// Then
		assertNotNull(attachFile);
		assertEquals(ID, attachFile.getId());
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
	public void Should_GetOneAttachFile_When_GetAttachFileByStoryId() throws SQLException, DaoCheckException {
		// Given
		final long storyUniqueId = 333;
		initialSql.createAttachFileData();
		
		// When
		List<AttachFileObject> attachFiles = AttachFileDao.getInstance().getAttachFilesByStoryId(storyUniqueId);
		
		// Then
		assertEquals(1, attachFiles.size());
		assertEquals(3, attachFiles.get(0).getId());
	}
	
	@Test
	public void Should_GetTwoAttachFile_When_GetAttachFileByTaskId() throws SQLException, DaoCheckException {
		// Given
		final long taskUniqueId = 111;
		initialSql.createAttachFileData();
		
		// When
		List<AttachFileObject> attachFiles = AttachFileDao.getInstance().getAttachFilesByTaskId(taskUniqueId);
		
		// Then
		assertEquals(2, attachFiles.size());
		assertEquals(1, attachFiles.get(0).getId());
		assertEquals(2, attachFiles.get(1).getId());
	}
	
	@Test
	public void Should_NotSupportedAction_When_UpdateAttachFile() {
		// Given
		AttachFileObject attachFile = new AttachFileObject();
		
		try {
			// When
			AttachFileDao.getInstance().update(attachFile);
			fail();
		} catch (UnsupportedOperationException ex) {
			// pass
		} catch (Exception ex) {
			fail();
		}
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneAttachFile() throws SQLException, DaoCheckException {
		// Given
		initialSql.createAttachFileData();

		// When
		boolean result = AttachFileDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		AttachFileObject attachFile = AttachFileDao.getInstance().get(1);
		assertNull(attachFile);
	}
}
