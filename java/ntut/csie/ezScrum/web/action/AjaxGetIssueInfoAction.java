package ntut.csie.ezScrum.web.action;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.dao.TaskDao;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.jcis.core.util.DateUtil;

/**
 * Provides XML payload (Relationships, AttachFiles, Histories) for ViewScrumIssue.jsp
 * backed by v1.8.0 MySQL DAOs.
 */
public class AjaxGetIssueInfoAction extends Action {
	private static final Log log = LogFactory.getLog(AjaxGetIssueInfoAction.class);

	@Override
	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		log.info("Ajax Get Issue Info.");

		String issueIdParam = request.getParameter("issueID");
		String issueTypeParam = request.getParameter("issueType");

		StringBuilder xml = new StringBuilder();
		xml.append("<IssueInfo>");

		long issueId = -1;
		if (issueIdParam != null && !issueIdParam.trim().isEmpty()) {
			try {
				issueId = Long.parseLong(issueIdParam.trim());
			} catch (NumberFormatException e) {
				issueId = -1;
			}
		}

		if (issueId <= 0) {
			xml.append("<Result>false</Result></IssueInfo>");
		} else {
			xml.append("<Result>true</Result>");
			appendIssueDetailsXml(xml, issueId, issueTypeParam != null ? issueTypeParam.trim() : "");
			xml.append("</IssueInfo>");
		}

		response.setContentType("text/xml; charset=utf-8");
		try {
			response.getWriter().write(xml.toString());
			response.getWriter().close();
		} catch (IOException e) {
			log.error("Failed to write AjaxGetIssueInfo response", e);
		}
		return null;
	}

	private void appendIssueDetailsXml(StringBuilder xml, long issueId, String issueType) {
		if ("Story".equalsIgnoreCase(issueType)) {
			StoryObject story = StoryObject.get(issueId);
			if (story != null) {
				appendStoryXml(xml, story);
				return;
			}
		} else if ("Task".equalsIgnoreCase(issueType)) {
			TaskObject task = TaskObject.get(issueId);
			if (task != null) {
				appendTaskXml(xml, task);
				return;
			}
		} else if ("Retrospective".equalsIgnoreCase(issueType)
				|| "Good".equalsIgnoreCase(issueType)
				|| "Improvement".equalsIgnoreCase(issueType)) {
			RetrospectiveObject retro = RetrospectiveObject.get(issueId);
			if (retro != null) {
				appendEmptySections(xml);
				return;
			}
		} else if ("Unplanned".equalsIgnoreCase(issueType) || "UnplannedItem".equalsIgnoreCase(issueType)) {
			UnplannedObject unplanned = UnplannedObject.get(issueId);
			if (unplanned != null) {
				appendRelationships(xml, Collections.emptyList(), issueId);
				appendAttachFiles(xml, Collections.emptyList(), issueId);
				appendHistories(xml, unplanned.getHistories());
				return;
			}
		} else {
			// Fallback lookup when issueType is not provided
			StoryObject story = StoryObject.get(issueId);
			if (story != null) {
				appendStoryXml(xml, story);
				return;
			}
			TaskObject task = TaskObject.get(issueId);
			if (task != null) {
				appendTaskXml(xml, task);
				return;
			}
			UnplannedObject unplanned = UnplannedObject.get(issueId);
			if (unplanned != null) {
				appendRelationships(xml, Collections.emptyList(), issueId);
				appendAttachFiles(xml, Collections.emptyList(), issueId);
				appendHistories(xml, unplanned.getHistories());
				return;
			}
		}
		appendEmptySections(xml);
	}

	private void appendStoryXml(StringBuilder xml, StoryObject story) {
		xml.append("<Relationships>");
		List<TaskObject> tasks;
		try {
			tasks = TaskDao.getInstance().getTasksByStoryId(story.getId());
		} catch (DaoCheckException e) {
			tasks = Collections.emptyList();
		}
		for (TaskObject task : tasks) {
			xml.append("<Relationship>");
			xml.append("<IssueID>").append(story.getId()).append("</IssueID>");
			xml.append("<RelationID>").append(task.getId()).append("</RelationID>");
			xml.append("<RelationType>parent of</RelationType>");
			xml.append("<RelationIssueType>Task</RelationIssueType>");
			xml.append("<RelationissueName>")
					.append(TranslateSpecialChar.translateXMLChar(task.getName()))
					.append("</RelationissueName>");
			xml.append("</Relationship>");
		}
		xml.append("</Relationships>");
		appendAttachFiles(xml, story.getAttachFiles(), story.getId());
		appendHistories(xml, story.getHistories());
	}

	private void appendTaskXml(StringBuilder xml, TaskObject task) {
		xml.append("<Relationships>");
		Long storyId = task.getStoryId();
		if (storyId != null && storyId > 0) {
			StoryObject parentStory = StoryObject.get(storyId);
			if (parentStory != null) {
				xml.append("<Relationship>");
				xml.append("<IssueID>").append(task.getId()).append("</IssueID>");
				xml.append("<RelationID>").append(parentStory.getId()).append("</RelationID>");
				xml.append("<RelationType>child of</RelationType>");
				xml.append("<RelationIssueType>Story</RelationIssueType>");
				xml.append("<RelationissueName>")
						.append(TranslateSpecialChar.translateXMLChar(parentStory.getName()))
						.append("</RelationissueName>");
				xml.append("</Relationship>");
			}
		}
		xml.append("</Relationships>");
		appendAttachFiles(xml, task.getAttachFiles(), task.getId());
		appendHistories(xml, task.getHistories());
	}

	private void appendEmptySections(StringBuilder xml) {
		xml.append("<Relationships></Relationships>");
		xml.append("<AttachFiles></AttachFiles>");
		xml.append("<Histories></Histories>");
	}

	private void appendRelationships(StringBuilder xml, List<String> unused, long issueId) {
		xml.append("<Relationships></Relationships>");
	}

	private void appendAttachFiles(StringBuilder xml, List<AttachFileObject> files, long issueId) {
		xml.append("<AttachFiles>");
		SimpleDateFormat fmt = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		if (files != null) {
			for (AttachFileObject file : files) {
				xml.append("<AttachFile>");
				xml.append("<FileID>").append(file.getId()).append("</FileID>");
				xml.append("<IssueID>").append(issueId).append("</IssueID>");
				xml.append("<Title></Title>");
				xml.append("<Description></Description>");
				xml.append("<Diskfile>").append(TranslateSpecialChar.translateXMLChar(safe(file.getDiskFile()))).append("</Diskfile>");
				xml.append("<Filename>").append(TranslateSpecialChar.translateXMLChar(safe(file.getFileName()))).append("</Filename>");
				xml.append("<Folder></Folder>");
				xml.append("<Filesize>").append(file.getFileSize()).append("</Filesize>");
				xml.append("<Filetype>").append(TranslateSpecialChar.translateXMLChar(safe(file.getContentType()))).append("</Filetype>");
				xml.append("<Date>").append(file.getCreateTime() > 0 ? fmt.format(new Date(file.getCreateTime())) : "").append("</Date>");
				xml.append("</AttachFile>");
			}
		}
		xml.append("</AttachFiles>");
	}

	private void appendHistories(StringBuilder xml, List<HistoryObject> histories) {
		xml.append("<Histories>");
		if (histories != null) {
			for (HistoryObject history : histories) {
				if (history == null || history.getHistoryType() == HistoryType.UNKNOWN) {
					continue;
				}
				String description = history.getDescription();
				if (description == null || description.trim().isEmpty()) {
					continue;
				}
				String dateStr = DateUtil.formatBySlashForm(new Date(history.getCreateTime()));
				String field = history.getHistoryType().getDescription();
				xml.append("<History>");
				xml.append("<Date>").append(TranslateSpecialChar.translateXMLChar(dateStr)).append("</Date>");
				xml.append("<Field>").append(TranslateSpecialChar.translateXMLChar(field)).append("</Field>");
				xml.append("<Description>").append(TranslateSpecialChar.translateXMLChar(description)).append("</Description>");
				xml.append("</History>");
			}
		}
		xml.append("</Histories>");
	}

	private static String safe(String s) {
		return s == null ? "" : s;
	}
}
