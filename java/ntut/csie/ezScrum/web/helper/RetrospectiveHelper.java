package ntut.csie.ezScrum.web.helper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.web.dataInfo.RetrospectiveInfo;
import ntut.csie.ezScrum.web.mapper.RetrospectiveMapper;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.ezScrum.web.support.Translation;

public class RetrospectiveHelper {
	private RetrospectiveMapper mRetrospectiveMapper;
	private ProjectObject mProject;

	public RetrospectiveHelper(ProjectObject project) {
		mProject = project;
		mRetrospectiveMapper = new RetrospectiveMapper(project);
	}

	public RetrospectiveHelper(ProjectObject project, long sprintId) {
		mProject = project;
		mRetrospectiveMapper = new RetrospectiveMapper(project, sprintId);
	}

	public RetrospectiveObject getRetrospective(long retrospectiveId) {
		return mRetrospectiveMapper.getRetrospective(retrospectiveId);
	}

	public long addRetrospective(RetrospectiveInfo retrospectiveInfo) {
		return mRetrospectiveMapper.addRetrospective(retrospectiveInfo);
	}

	public void editRetrospective(RetrospectiveInfo retrospectiveInfo) {
		mRetrospectiveMapper.updateRetrospective(retrospectiveInfo);
	}

	public void deleteRetrospective(long retrospectiveId) {
		mRetrospectiveMapper.deleteRetrospective(retrospectiveId);
	}

	// 前端XML格式定義在: Common.js 之 變數 Retrospective, Parser 為 retReader
	public StringBuilder getXML(String actionType, RetrospectiveObject retrospective) {
		String tag = null;

		if (actionType.equals("add"))
			tag = "AddNew";
		else if (actionType.equals("get"))
			tag = "Edit";
		else if (actionType.equals("edit"))
			tag = "Edit";
		else if (actionType.equals("delete"))
			tag = "Delete";
		else
			tag = "";

		StringBuilder result = new StringBuilder("");
		result.append("<" + tag + "Retrospective><Result>true</Result><Retrospective>");
		result.append("<Id>" + retrospective.getId() + "</Id>");

		String projectName = (mProject != null && mProject.getName() != null) ? mProject.getName() : "";

		// get的順序跟別人不一樣,先 Name再SprintID -> 前端認XML tag所以順序沒關係
		if (actionType.equals("add") || actionType.equals("edit") || actionType.equals("get")) {
			result.append("<Link>" + Translation.buildIssueLinkXml(projectName, retrospective.getId(), "Retrospective") + "</Link>");
			result.append("<SprintID>" + retrospective.getSprintId() + "</SprintID>");
			result.append("<Name>" + TranslateSpecialChar.translateXMLChar(retrospective.getName()) + "</Name>");
			result.append("<Type>" + retrospective.getType() + "</Type>");
			result.append("<Description>" + TranslateSpecialChar.translateXMLChar(retrospective.getDescription()) + "</Description>");
			result.append("<Status>" + retrospective.getStatus() + "</Status>");
		} else if (actionType.equals("delete")) {
			result.append("<SprintID>" + retrospective.getSprintId() + "</SprintID>");
		}

		result.append("</Retrospective></" + tag + "Retrospective>");

		return result;
	}

	// 前端XML格式定義在: ShowRetrospective.jsp 之 變數 retrospectiveStore
	public StringBuilder getListXML(String sprintId) {
		String projectName = (mProject != null && mProject.getName() != null) ? mProject.getName() : "";
		String resolvedSprintId = (sprintId != null) ? sprintId.trim() : "";

		if (resolvedSprintId.isEmpty() && mProject != null) {
			SprintPlanHelper sprintPlanHelper = new SprintPlanHelper(mProject);
			SprintObject currentSprint = sprintPlanHelper.getCurrentSprint();
			if (currentSprint == null) {
				currentSprint = sprintPlanHelper.getLatestSprint();
			}
			if (currentSprint != null) {
				resolvedSprintId = String.valueOf(currentSprint.getId());
			}
		}

		List<RetrospectiveObject> allRetrospectives;
		if ("ALL".equalsIgnoreCase(resolvedSprintId)) {
			allRetrospectives = mRetrospectiveMapper.getRetrospectivesByProject();
		} else if (resolvedSprintId.isEmpty()) {
			allRetrospectives = Collections.emptyList();
		} else {
			try {
				long parsedSprintId = Long.parseLong(resolvedSprintId);
				allRetrospectives = mRetrospectiveMapper.getRetrospectivesBySprint(parsedSprintId);
			} catch (NumberFormatException e) {
				allRetrospectives = Collections.emptyList();
			}
		}

		List<RetrospectiveObject> goods = new ArrayList<>();
		List<RetrospectiveObject> improvements = new ArrayList<>();
		for (RetrospectiveObject item : allRetrospectives) {
			if (RetrospectiveObject.TYPE_GOOD.equalsIgnoreCase(item.getType())) {
				goods.add(item);
			} else if (RetrospectiveObject.TYPE_IMPROVEMENT.equalsIgnoreCase(item.getType())) {
				improvements.add(item);
			}
		}

		StringBuilder result = new StringBuilder();
		result.append("<Retrospectives><Sprint><Id>" + resolvedSprintId + "</Id><Name>Sprint #" + resolvedSprintId + "</Name></Sprint>");

		appendRetrospectiveItems(result, goods, projectName);
		appendRetrospectiveItems(result, improvements, projectName);

		result.append("</Retrospectives>");
		return result;
	}

	private void appendRetrospectiveItems(StringBuilder result, List<RetrospectiveObject> items, String projectName) {
		for (RetrospectiveObject item : items) {
			result.append("<Retrospective>");
			result.append("<Id>" + item.getId() + "</Id>");
			result.append("<Link>" + Translation.buildIssueLinkXml(projectName, item.getId(), "Retrospective") + "</Link>");
			result.append("<SprintID>" + item.getSprintId() + "</SprintID>");
			result.append("<Name>" + TranslateSpecialChar.translateXMLChar(item.getName()) + "</Name>");
			result.append("<Type>" + item.getType() + "</Type>");
			result.append("<Description>" + TranslateSpecialChar.translateXMLChar(item.getDescription()) + "</Description>");
			result.append("<Status>" + item.getStatus() + "</Status>");
			result.append("</Retrospective>");
		}
	}

}
