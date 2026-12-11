package ntut.csie.ezScrum.dao.vo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.codehaus.jettison.json.JSONObject;
import org.junit.Test;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.web.support.Translation;

public class HistoryObjectDescriptionTest {

	@Test
	public void testStatusDescriptionsMapLegacyMantisCodesToReadableNames() {
		assertEquals("Change [Status] to new", new HistoryObject()
				.setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setNewValue("10")
				.getDescription());
		assertEquals("Change [Status] to assigned", new HistoryObject()
				.setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setNewValue("50")
				.getDescription());
		assertEquals("Change [Status] to closed", new HistoryObject()
				.setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setNewValue("90")
				.getDescription());
		assertEquals("Change [Status] to closed", new HistoryObject()
				.setIssueType(IssueType.STORY)
				.setHistoryType(HistoryType.STATUS)
				.setNewValue("90")
				.getDescription());
		assertEquals("Change [Status] to resolved", new HistoryObject()
				.setIssueType(IssueType.RETROSPECTIVE)
				.setHistoryType(HistoryType.STATUS)
				.setNewValue("80")
				.getDescription());
	}

	@Test
	public void testPartnersHowToDemoAndUnassignedHandlerDescriptions() {
		assertEquals("Partners", HistoryType.PARTNERS.getDescription());
		assertEquals("Change [Partners] to \"Jess\"", new HistoryObject()
				.setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.PARTNERS)
				.setNewValue("Jess")
				.getDescription());
		assertEquals("Remove Partners", new HistoryObject()
				.setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.PARTNERS)
				.setNewValue("")
				.getDescription());
		assertEquals("Change [How To Demo] to \"Run smoke test\"", new HistoryObject()
				.setIssueType(IssueType.STORY)
				.setHistoryType(HistoryType.HOWTODEMO)
				.setNewValue("Run smoke test")
				.getDescription());
		assertEquals("Remove handler", new HistoryObject()
				.setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.HANDLER)
				.setNewValue("0")
				.getDescription());
	}

	@Test
	public void testTranslateStoriesToJsonHandlesNullSprintIdSafely() throws Exception {
		StoryObject story = new StoryObject() {
			@Override
			public java.util.List<TagObject> getTags() {
				return Collections.emptyList();
			}

			@Override
			public java.util.List<AttachFileObject> getAttachFiles() {
				return Collections.emptyList();
			}
		};
		story.setName("Null Sprint Story");
		story.setNotes("");
		story.setHowToDemo("");
		story.setSprintId(null);

		String json = Translation.translateStoriesToJson(Collections.singletonList(story));
		JSONObject root = new JSONObject(json);
		assertTrue(root.getBoolean("success"));
		assertEquals(1, root.getInt("Total"));
		JSONObject storyJson = root.getJSONArray("Stories").getJSONObject(0);
		assertEquals("None", storyJson.getString("Sprint"));
		assertFalse(storyJson.getBoolean("Attach"));
	}
}
