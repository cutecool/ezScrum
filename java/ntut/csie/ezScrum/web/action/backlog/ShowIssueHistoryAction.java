package ntut.csie.ezScrum.web.action.backlog;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.po.HistoryObject;
import ntut.csie.ezScrum.dao.po.StoryObject;
import ntut.csie.ezScrum.dao.po.TaskObject;
import ntut.csie.ezScrum.dao.po.UnplannedObject;
import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.jcis.core.util.DateUtil;

public class ShowIssueHistoryAction extends PermissionAction {
	private static Log log = LogFactory.getLog(ShowIssueHistoryAction.class);

	@Override
	public boolean isValidAction() {
		return super.getScrumRole().getAccessProductBacklog();
	}

	@Override
	public boolean isXML() {
		return false;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		log.info(" Show Issue History. ");

		long issueId = Long.parseLong(request.getParameter("issueID"));
		String issueType = request.getParameter("issueType");

		IssueHistoryUI ihui = null;
		if (issueType.equals(IssueType.TASK.getName())) {
			TaskObject task = TaskObject.get(issueId);
			if (task != null) {
				ihui = new IssueHistoryUI(task);
			}
		} else if (issueType.equals(IssueType.STORY.getName())){
			StoryObject story = StoryObject.get(issueId);
			if (story != null) {
				ihui = new IssueHistoryUI(story);
			}
		} else {
			UnplannedObject unplanned = UnplannedObject.get(issueId);
			if (unplanned != null) {
				ihui = new IssueHistoryUI(unplanned);
			}
		}
		Gson gson = new Gson();
		return new StringBuilder(gson.toJson(ihui));
	}

	class IssueHistoryUI {
		@SerializedName(value="Id")
		long id = -1L;
		
		@SerializedName(value="Link")
		String link = "";
		
		@SerializedName(value="Name")
		String name = "";
		
		@SerializedName(value="IssueType")
		String issueType = "";

		@SerializedName(value="IssueHistories")
		private List<IssueHistoryList> issueHistories = new LinkedList<>();
		
		public IssueHistoryUI(UnplannedObject unplanned) {
			if (unplanned != null) {
				id = unplanned.getObjectId();
				link = "";
				name = unplanned.getName();
				issueType = IssueType.UNPLANNED.getName();

				if (!unplanned.getHistories().isEmpty()) {
					for (HistoryObject history : unplanned.getHistories()) {
						if (history.getDescription().length() > 0) {
							issueHistories.add(new IssueHistoryList(history));
						}
					}
				}
			}
		}

		public IssueHistoryUI(StoryObject story) {
			if (story != null) {
				id = story.getId();
				link = "";
				name = story.getName();
				issueType = IssueType.STORY.getName();

				if (!story.getHistories().isEmpty()) {
					for (HistoryObject history : story.getHistories()) {
						if (history.getDescription().length() > 0) {
							issueHistories.add(new IssueHistoryList(history));
						}
					}
				}
			}
		}

		public IssueHistoryUI(TaskObject task) {
			id = task.getId();
			link = "";
			name = task.getName();
			issueType = IssueType.TASK.getName();

			for (HistoryObject history : task.getHistories()) {
				issueHistories.add(new IssueHistoryList(history));
			}
		}
	}

	class IssueHistoryList {
		@SerializedName(value="Description")
		String description = "";
		
		@SerializedName(value="HistoryType")
		String historyType = "";
		
		@SerializedName(value="ModifiedDate")
		String modifiedDate = "";

		public IssueHistoryList(HistoryObject history) {
			parseDate(history.getCreateTime());
			description = history.getDescription();
			historyType = history.getHistoryType().getDescription();
		}

		private void parseDate(long date) {
			Date d = new Date(date);
			modifiedDate = DateUtil.format16ByDate(d);
		}
	}
}
