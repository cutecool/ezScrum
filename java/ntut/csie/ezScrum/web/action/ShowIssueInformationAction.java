package ntut.csie.ezScrum.web.action;

import java.text.SimpleDateFormat;
import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.web.helper.ReleasePlanHelper;
import ntut.csie.ezScrum.web.support.SessionManager;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.ezScrum.web.support.Translation;

/**
 * Displays detail information for Story, Task, Retrospective, or Unplanned issues
 * using v1.8.0 MySQL DAOs (replaces legacy Mantis-backed ShowIssueInformationAction).
 */
public class ShowIssueInformationAction extends Action {
	private static final Log log = LogFactory.getLog(ShowIssueInformationAction.class);
	private static final String DATE_TIME_PATTERN = "yyyy/MM/dd HH:mm:ss";

	@Override
	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		log.info("Show Issue Information.");

		String issueIdParam = request.getParameter("issueID");
		String issueTypeParam = request.getParameter("issueType");
		String projectNameParam = request.getParameter("projectName");

		if (issueIdParam == null || issueIdParam.trim().isEmpty()) {
			return mapping.findForward("error");
		}

		long issueId;
		try {
			issueId = Long.parseLong(issueIdParam.trim());
		} catch (NumberFormatException e) {
			return mapping.findForward("error");
		}

		ProjectObject project = resolveProject(request, projectNameParam);
		IssueDetailView view = loadIssueView(issueId, issueTypeParam, project);
		if (view == null) {
			return mapping.findForward("error");
		}

		request.setAttribute("issue", view);
		request.setAttribute("summary", escapeForJsHtml(view.getSummary()));
		request.setAttribute("Notes", escapeForJsHtml(view.getNotes()));
		request.setAttribute("description", escapeForJsHtml(view.getDescription()));
		request.setAttribute("howToDemo", escapeForJsHtml(view.getHowToDemo()));
		return mapping.findForward("scrumIssue");
	}

	private ProjectObject resolveProject(HttpServletRequest request, String projectNameParam) {
		ProjectObject project = SessionManager.getProjectObject(request);
		if (project == null && projectNameParam != null && !projectNameParam.trim().isEmpty()) {
			project = ProjectObject.get(projectNameParam.trim());
		}
		return project;
	}

	private IssueDetailView loadIssueView(long issueId, String issueTypeParam, ProjectObject fallbackProject) {
		String type = (issueTypeParam != null) ? issueTypeParam.trim() : "";

		if ("Story".equalsIgnoreCase(type)) {
			StoryObject story = StoryObject.get(issueId);
			return (story != null) ? fromStory(story, fallbackProject) : null;
		}
		if ("Task".equalsIgnoreCase(type)) {
			TaskObject task = TaskObject.get(issueId);
			return (task != null) ? fromTask(task, fallbackProject) : null;
		}
		if ("Retrospective".equalsIgnoreCase(type) || "Good".equalsIgnoreCase(type) || "Improvement".equalsIgnoreCase(type)) {
			RetrospectiveObject retro = RetrospectiveObject.get(issueId);
			return (retro != null) ? fromRetrospective(retro, fallbackProject) : null;
		}
		if ("Unplanned".equalsIgnoreCase(type) || "UnplannedItem".equalsIgnoreCase(type)) {
			UnplannedObject unplanned = UnplannedObject.get(issueId);
			return (unplanned != null) ? fromUnplanned(unplanned, fallbackProject) : null;
		}

		// Backwards-compatible fallback when issueType is not provided
		StoryObject story = StoryObject.get(issueId);
		if (story != null) {
			return fromStory(story, fallbackProject);
		}
		TaskObject task = TaskObject.get(issueId);
		if (task != null) {
			return fromTask(task, fallbackProject);
		}
		UnplannedObject unplanned = UnplannedObject.get(issueId);
		if (unplanned != null) {
			return fromUnplanned(unplanned, fallbackProject);
		}
		RetrospectiveObject retro = RetrospectiveObject.get(issueId);
		if (retro != null) {
			return fromRetrospective(retro, fallbackProject);
		}
		return null;
	}

	private IssueDetailView fromStory(StoryObject story, ProjectObject fallbackProject) {
		ProjectObject project = resolveEntityProject(story.getProjectId(), fallbackProject);
		IssueDetailView view = new IssueDetailView();
		view.issueID = story.getId();
		view.issueType = "Story";
		view.projectName = project != null ? safe(project.getName()) : "";
		view.lastUpdate = formatTimestamp(story.getUpdateTime() > 0 ? story.getUpdateTime() : story.getCreateTime());
		view.summary = safe(story.getName());
		view.category = "Story";
		view.status = safe(story.getStatusString());
		view.value = String.valueOf(story.getValue());
		view.importance = String.valueOf(story.getImportance());
		view.estimated = String.valueOf(story.getEstimate());

		Long sprintId = story.getSprintId();
		if (sprintId != null && sprintId > 0) {
			view.sprintID = String.valueOf(sprintId);
			if (project != null) {
				long releaseId = new ReleasePlanHelper(project).getReleaseIdBySprintId(sprintId);
				view.releaseID = String.valueOf(releaseId);
			}
		} else {
			view.sprintID = "None";
			view.releaseID = "0";
		}
		view.notes = safe(story.getNotes());
		view.howToDemo = safe(story.getHowToDemo());
		return view;
	}

	private IssueDetailView fromTask(TaskObject task, ProjectObject fallbackProject) {
		ProjectObject project = resolveEntityProject(task.getProjectId(), fallbackProject);
		IssueDetailView view = new IssueDetailView();
		view.issueID = task.getId();
		view.issueType = "Task";
		view.projectName = project != null ? safe(project.getName()) : "";
		view.lastUpdate = formatTimestamp(task.getUpdateTime() > 0 ? task.getUpdateTime() : task.getCreateTime());
		view.summary = safe(task.getName());
		view.category = "Task";
		view.status = safe(task.getStatusString());
		view.assignto = task.getHandler() != null ? safe(task.getHandler().getDisplayName()) : "";
		view.partners = safe(task.getPartnersDisplayName());
		view.estimated = Translation.formatPoint(task.getEstimate());
		view.notes = safe(task.getNotes());

		Long storyId = task.getStoryId();
		if (storyId != null && storyId > 0) {
			StoryObject parentStory = StoryObject.get(storyId);
			if (parentStory != null && parentStory.getSprintId() != null && parentStory.getSprintId() > 0) {
				long sprintId = parentStory.getSprintId();
				view.sprintID = String.valueOf(sprintId);
				if (project != null) {
					view.releaseID = String.valueOf(new ReleasePlanHelper(project).getReleaseIdBySprintId(sprintId));
				}
			} else {
				view.sprintID = "None";
				view.releaseID = "0";
			}
		} else {
			view.sprintID = "None";
			view.releaseID = "0";
		}
		return view;
	}

	private IssueDetailView fromRetrospective(RetrospectiveObject retro, ProjectObject fallbackProject) {
		ProjectObject project = resolveEntityProject(retro.getProjectId(), fallbackProject);
		IssueDetailView view = new IssueDetailView();
		view.issueID = retro.getId();
		view.issueType = "Retrospective";
		view.projectName = project != null ? safe(project.getName()) : "";
		view.lastUpdate = formatTimestamp(retro.getUpdateTime() > 0 ? retro.getUpdateTime() : retro.getCreateTime());
		view.summary = safe(retro.getName());
		view.category = safe(retro.getType());
		view.status = safe(retro.getStatus());
		view.sprintID = retro.getSprintId() > 0 ? String.valueOf(retro.getSprintId()) : "None";
		view.description = safe(retro.getDescription());
		return view;
	}

	private IssueDetailView fromUnplanned(UnplannedObject unplanned, ProjectObject fallbackProject) {
		ProjectObject project = resolveEntityProject(unplanned.getProjectObjectId(), fallbackProject);
		IssueDetailView view = new IssueDetailView();
		view.issueID = unplanned.getObjectId();
		view.issueType = "Unplanned";
		view.projectName = project != null ? safe(project.getName()) : "";
		view.lastUpdate = formatTimestamp(unplanned.getUpdateTime() > 0 ? unplanned.getUpdateTime() : unplanned.getCreateTime());
		view.summary = safe(unplanned.getName());
		view.category = "Unplanned";
		view.status = unplanned.getStatus() != null ? unplanned.getStatus().getName() : "";
		view.assignto = unplanned.getHandler() != null ? safe(unplanned.getHandler().getDisplayName()) : "";
		view.partners = safe(unplanned.getPartnersUsername());
		view.estimated = String.valueOf(unplanned.getEstimation());
		view.sprintID = unplanned.getSprintObjectId() > 0 ? String.valueOf(unplanned.getSprintObjectId()) : "None";
		view.notes = safe(unplanned.getNotes());
		return view;
	}

	private ProjectObject resolveEntityProject(long projectId, ProjectObject fallbackProject) {
		if (fallbackProject != null && (projectId <= 0 || fallbackProject.getId() == projectId)) {
			return fallbackProject;
		}
		return projectId > 0 ? ProjectObject.get(projectId) : fallbackProject;
	}

	private String formatTimestamp(long millis) {
		if (millis <= 0) {
			return "";
		}
		return new SimpleDateFormat(DATE_TIME_PATTERN).format(new Date(millis));
	}

	private static String safe(String s) {
		return s == null ? "" : s;
	}

	private static String escapeForJsHtml(String text) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		String html = TranslateSpecialChar.translateXMLChar(text);
		return html
				.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("'", "\\'")
				.replace("\r\n", "<br/>")
				.replace("\n", "<br/>")
				.replace("\r", "<br/>");
	}

	public static class IssueDetailView {
		private long issueID;
		private String issueType = "";
		private String projectName = "";
		private String lastUpdate = "";
		private String summary = "";
		private String category = "";
		private String status = "";
		private String reporter = "";
		private String assignto = "";
		private String partners = "";
		private String value = "";
		private String importance = "";
		private String estimated = "";
		private String releaseID = "";
		private String sprintID = "";
		private String description = "";
		private String notes = "";
		private String howToDemo = "";

		public long getIssueID() { return issueID; }
		public String getIssueType() { return issueType; }
		public String getProjectName() { return projectName; }
		public String getLastUpdate() { return lastUpdate; }
		public String getSummary() { return summary; }
		public String getCategory() { return category; }
		public String getStatus() { return status; }
		public String getReporter() { return reporter; }
		public String getAssignto() { return assignto; }
		public String getPartners() { return partners; }
		public String getValue() { return value; }
		public String getImportance() { return importance; }
		public String getEstimated() { return estimated; }
		public String getReleaseID() { return releaseID; }
		public String getSprintID() { return sprintID; }
		public String getDescription() { return description; }
		public String getNotes() { return notes; }
		public String getHowToDemo() { return howToDemo; }
	}
}
