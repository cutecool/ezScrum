package ntut.csie.ezScrum.web.action.backlog;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.google.gson.Gson;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;

public class ShowIssueHistoryActionTest {

	@Test
	public void testTaskHistoryFiltersOutUnknownAndEmptyEntries() {
		List<HistoryObject> histories = Arrays.asList(
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setHistoryType(HistoryType.CREATE_TASK)
						.setNewValue("0")
						.setCreateTime(1794500000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setHistoryType(HistoryType.UNKNOWN)
						.setNewValue("0")
						.setCreateTime(1794600000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
						.setHistoryType(HistoryType.PARTNERS)
						.setNewValue("alice")
						.setCreateTime(1794650000000L),
				new HistoryObject()
						.setIssueObjectId(18642L)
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
		assertFalse("Unknown history must be excluded: " + json, json.contains("\"Unknown\""));
		assertFalse("Empty description entries must be excluded: " + json, json.contains("\"Description\":\"\""));
	}
}
