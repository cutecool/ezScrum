package ntut.csie.ezScrum.web.action.v180;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TagObject;

/**
 * Action-level integration tests for Product Backlog batch queries (tags & attachments),
 * null sprint_id handling, attachment FilePath projectName fix, and DB LONGBLOB download streaming.
 */
public class ProductBacklogAndAttachmentActionIntegrationTest extends AbstractV180ActionIntegrationTest {

	public ProductBacklogAndAttachmentActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testShowProductBacklogHandlesNullSprintIdBatchTagsAndAttachmentFilePath() throws Exception {
		ProjectObject project = createDbProject("PB_BATCH_PROJ", "Product Backlog Batch Project");
		AccountObject po = createProjectMember("po_user", "Product Owner", "PoPass123!", project, RoleEnum.ProductOwner);
		SprintObject sprint = createSprint(project, "Sprint 1", -1, 2);

		TagObject tagUrgent = createTag(project, "Urgent");
		TagObject tagBackend = createTag(project, "Backend");

		// Unscheduled unrefined story (estimate=0 -> FilterType=BACKLOG) with SQL NULL sprint_id, multiple tags, and DB LONGBLOB attachment
		StoryObject unscheduled = createStory(project, null, "Unscheduled Story", 0, 100, 80);
		unscheduled.addTag(tagUrgent.getObjectId());
		unscheduled.addTag(tagBackend.getObjectId());
		unscheduled.save();
		executeRawSql("UPDATE `story` SET `sprint_id` = NULL WHERE `id` = " + unscheduled.getId());

		// Scheduled story in sprint with a single tag
		StoryObject scheduled = createStory(project, sprint.getId(), "Scheduled Story", 8, 90, 50);
		scheduled.addTag(tagBackend.getObjectId());
		scheduled.save();

		// Store LONGBLOB attachment (with disk_file empty after persisting bytes)
		File tempFile = File.createTempFile("ezscrum_it_", ".txt");
		byte[] expectedPayload = "Hello DB LONGBLOB Attachment".getBytes(StandardCharsets.UTF_8);
		long attachId;
		try {
			Files.write(tempFile.toPath(), expectedPayload);
			AttachFileObject attach = new AttachFileObject()
					.setProjectId(project.getId())
					.setIssueId(unscheduled.getId())
					.setIssueType(IssueType.STORY)
					.setFileName("spec.txt")
					.setDiskFile("")
					.setFileSize(expectedPayload.length)
					.setContentType("text/plain")
					.setContent(tempFile);
			attachId = AttachFileDao.getInstance().create(attach);
		} finally {
			tempFile.delete();
		}

		// 1. /showProductBacklog2 with FilterType="" (all stories)
		loginSession(po);
		setRequestPathInfo("/showProductBacklog2");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("FilterType", "");
		actionPerform();

		verifyNoActionErrors();
		JSONObject json = new JSONObject(response.getWriterBuffer().toString());
		assertTrue(json.getBoolean("success"));
		assertEquals(2, json.getInt("Total"));

		JSONArray stories = json.getJSONArray("Stories");
		JSONObject unscheduledJson = null;
		JSONObject scheduledJson = null;
		for (int i = 0; i < stories.length(); i++) {
			JSONObject item = stories.getJSONObject(i);
			if (item.getLong("Id") == unscheduled.getId()) {
				unscheduledJson = item;
			} else if (item.getLong("Id") == scheduled.getId()) {
				scheduledJson = item;
			}
		}

		assertNotNull("Unscheduled story must be returned", unscheduledJson);
		assertNotNull("Scheduled story must be returned", scheduledJson);
		assertEquals("None", unscheduledJson.getString("Sprint"));
		assertTrue("Tags should include Urgent", unscheduledJson.getString("Tag").contains("Urgent"));
		assertTrue("Tags should include Backend", unscheduledJson.getString("Tag").contains("Backend"));
		assertTrue("Attach flag should be true", unscheduledJson.getBoolean("Attach"));

		JSONArray attachList = unscheduledJson.getJSONArray("AttachFileList");
		assertEquals(1, attachList.length());
		String filePath = attachList.getJSONObject(0).getString("FilePath");
		assertTrue("FilePath must include projectName=" + project.getName() + ", actual=" + filePath,
				filePath.contains("projectName=" + project.getName()));
		assertTrue("FilePath must include fileId=" + attachId + ", actual=" + filePath,
				filePath.contains("fileId=" + attachId));

		assertEquals(String.valueOf(sprint.getId()), scheduledJson.getString("Sprint"));
		assertEquals("Backend", scheduledJson.getString("Tag"));

		// 2. /showProductBacklog2 with FilterType=BACKLOG (only unscheduled stories)
		resetRequestForNextAction("/showProductBacklog2");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("FilterType", "BACKLOG");
		actionPerform();

		verifyNoActionErrors();
		JSONObject backlogOnly = new JSONObject(response.getWriterBuffer().toString());
		assertTrue(backlogOnly.getBoolean("success"));
		assertEquals(1, backlogOnly.getInt("Total"));
		assertEquals(unscheduled.getId(), backlogOnly.getJSONArray("Stories").getJSONObject(0).getLong("Id"));
	}

	public void testFileDownloadStreamsLongBlobFromDatabaseAndBlocksUnauthorizedUser() throws Exception {
		ProjectObject project = createDbProject("DL_PROJ", "Download Project");
		AccountObject member = createProjectMember("dl_member", "Member User", "MemPass123!", project, RoleEnum.ScrumTeam);
		AccountObject outsider = createDbAccount("dl_outsider", "Outsider User", "OutPass123!", true);
		StoryObject story = createStory(project, null, "Story With Blob", 3, 80, 50);

		File tempFile = File.createTempFile("ezscrum_dl_", ".bin");
		byte[] expectedBytes = "Binary-Payload-From-MySQL-LONGBLOB-12345".getBytes(StandardCharsets.UTF_8);
		long attachId;
		try {
			Files.write(tempFile.toPath(), expectedBytes);
			AttachFileObject attach = new AttachFileObject()
					.setProjectId(project.getId())
					.setIssueId(story.getId())
					.setIssueType(IssueType.STORY)
					.setFileName("design-doc.txt")
					.setDiskFile("/non/existent/migrated/path/design-doc.txt")
					.setFileSize(expectedBytes.length)
					.setContentType("text/plain")
					.setContent(tempFile);
			attachId = AttachFileDao.getInstance().create(attach);
		} finally {
			tempFile.delete();
		}

		// 1. Authorized project member downloads directly from DB LONGBLOB
		ByteArrayOutputStream downloadedBytes = new ByteArrayOutputStream();
		response.setOutputStream(downloadedBytes);
		loginSession(member);
		setRequestPathInfo("/fileDownload");
		addRequestParameter("fileId", String.valueOf(attachId));
		addRequestParameter("fileName", "design-doc.txt");
		addRequestParameter("projectName", project.getName());
		actionPerform();

		verifyNoActionErrors();
		assertEquals(expectedBytes.length, response.getContentLength());
		String contentDisposition = response.getHeader("Content-disposition");
		assertNotNull(contentDisposition);
		assertTrue("Content-disposition should include filename", contentDisposition.contains("design-doc.txt"));
		assertEquals(new String(expectedBytes, StandardCharsets.UTF_8),
				new String(downloadedBytes.toByteArray(), StandardCharsets.UTF_8));

		// 2. Unauthorized user gets 403
		resetRequestForNextAction("/fileDownload");
		loginSession(outsider);
		addRequestParameter("fileId", String.valueOf(attachId));
		addRequestParameter("fileName", "design-doc.txt");
		addRequestParameter("projectName", project.getName());
		actionPerform();

		assertEquals(403, response.getStatusCode());
		assertTrue(response.getWriterBuffer().toString().contains("Can not download this file!"));
	}
}
