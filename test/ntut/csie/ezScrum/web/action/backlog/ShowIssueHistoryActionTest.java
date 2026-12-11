package ntut.csie.ezScrum.web.action.backlog;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.google.gson.Gson;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;

public class ShowIssueHistoryActionTest {

	@Test
	public void testTaskHistoryFiltersOutUnknownAndFormatsStatusAndPartners() {
		List<HistoryObject> histories = Arrays.asList(
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.CREATE_TASK)
						.setNewValue("0")
						.setCreateTime(1794500000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.UNKNOWN)
						.setNewValue("0")
						.setCreateTime(1794600000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.PARTNERS)
						.setNewValue("alice")
						.setCreateTime(1794650000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.PARTNERS)
						.setNewValue("")
						.setCreateTime(1794660000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.STATUS)
						.setNewValue("50")
						.setCreateTime(1794670000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.STATUS)
						.setNewValue("90")
						.setCreateTime(1794680000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.HOWTODEMO)
						.setNewValue("verify login")
						.setCreateTime(1794690000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setIssueType(IssueType.TASK)
						.setHistoryType(HistoryType.ESTIMATION)
						.setNewValue("16")
						.setCreateTime(1794700000000L));

		TaskObject task = new TaskObject() {
			@Override
			public List<HistoryObject> getHistories() {
				return histories;
			}
		};
		task.setName("Review BMC 299 changes");

		ShowIssueHistoryAction action = new ShowIssueHistoryAction();
		ShowIssueHistoryAction.IssueHistoryUI ui = action.new IssueHistoryUI(task);
		String json = new Gson().toJson(ui);

		assertTrue("Expected Create Task entry: " + json, json.contains("Create Task #18642"));
		assertTrue("Expected Estimation entry: " + json, json.contains("Change [Estimation] to 16"));
		assertTrue("Expected Partners entry: " + json, json.contains("\"HistoryType\":\"Partners\""));
		assertTrue("Expected Partners value: " + json, json.contains("Change [Partners] to \\\"alice\\\""));
		assertTrue("Expected Remove Partners entry: " + json, json.contains("Remove Partners"));
		assertTrue("Expected readable assigned status: " + json, json.contains("Change [Status] to assigned"));
		assertTrue("Expected readable closed status: " + json, json.contains("Change [Status] to closed"));
		assertTrue("Expected How To Demo entry: " + json, json.contains("Change [How To Demo] to \\\"verify login\\\""));
		assertFalse("Raw Mantis code 50 must not appear: " + json, json.contains("Change [Status] to 50"));
		assertFalse("Raw Mantis code 90 must not appear: " + json, json.contains("Change [Status] to 90"));
		assertFalse("Unknown history must be excluded: " + json, json.contains("\"Unknown\""));
		assertFalse("Empty description entries must be excluded: " + json, json.contains("\"Description\":\"\""));
		assertFalse("Empty HistoryType entries must be excluded: " + json, json.contains("\"HistoryType\":\"\""));
	}
}
