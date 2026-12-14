package ntut.csie.ezScrum.web.helper;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.web.dataInfo.UnplannedInfo;
import ntut.csie.ezScrum.web.mapper.UnplannedItemMapper;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.ezScrum.web.support.Translation;

public class UnplannedItemHelper {

	private UnplannedItemMapper mUnplannedMapper;
	private ProjectObject mProject;
	
	public UnplannedItemHelper(ProjectObject project) {
		mUnplannedMapper = new UnplannedItemMapper(project);
		mProject = project;
	}
	
	public long addUnplanned(String handlerUsername, String partnersUsername,
			UnplannedInfo unplannedInfo) {
		unplannedInfo.handlerId = getHandlerId(handlerUsername);
		unplannedInfo.partnersId = getPartnersId(partnersUsername);
		return mUnplannedMapper.addUnplanned(unplannedInfo.projectId,
				unplannedInfo.sprintId, unplannedInfo);
	}
	
	public UnplannedObject getUnplanned(long unplannedId) {
		return UnplannedObject.get(unplannedId);
	}
	
	public void updateUnplanned(String handlerUsername, String partnersUsername,
			UnplannedInfo unplannedInfo) {
		unplannedInfo.handlerId = getHandlerId(handlerUsername);
		unplannedInfo.partnersId = getPartnersId(partnersUsername);
		if (unplannedInfo.statusString.equals("new")) {
			unplannedInfo.status = UnplannedStatus.NEW;
		} else if (unplannedInfo.statusString.equals("assigned")) {
			unplannedInfo.status = UnplannedStatus.ASSIGNED;
		} else {
			unplannedInfo.status = UnplannedStatus.CLOSED;
		}
		mUnplannedMapper.updateUnplanned(unplannedInfo.id, unplannedInfo);
	}
	
	public void deleteUnplanned(long unplannedId) {
		mUnplannedMapper.deleteUnplanned(unplannedId);
	}
	
	public List<UnplannedObject> getUnplannedsInSprint(long sprintId) {
		SprintObject sprint = SprintObject.get(sprintId);
		List<UnplannedObject> unplanneds = new ArrayList<>();
		if (sprint != null) {
			unplanneds = sprint.getUnplanneds();
		}
		return unplanneds;
	}
	
	public List<UnplannedObject> getAllUnplanneds() {
		return mProject.getUnplanneds();
	}

	/*
	 * 以下為 Response 給前端之資料格式轉換函式
	 */
	
	public StringBuilder getListXML(String selectedSprint) {
		List<UnplannedObject> unplanneds = null;
		String normalizedSprint = (selectedSprint != null) ? selectedSprint.trim() : "";
		/**
		 * 如果沒有指定 sprint 的 id，則以目前的 sprint 為準
		 * 如果也沒有的話，則以最後一個 sprint 為準
		 * 如果一個 sprint 都沒有的話，則回傳空的 unplanned list
		 */ 
		// Get all unplanneds
		if ("ALL".equalsIgnoreCase(normalizedSprint)) {
			unplanneds = getAllUnplanneds();
		}
		// Get current sprint unplanneds
		else if (normalizedSprint.isEmpty() || "null".equalsIgnoreCase(normalizedSprint)) {
			SprintPlanHelper sprintPlanHelper = new SprintPlanHelper(mProject);
			// if there is not current sprint, then get latest sprint
			SprintObject sprint = sprintPlanHelper.getCurrentSprint();
			if (sprint == null) {
				sprint = sprintPlanHelper.getLatestSprint();
			}
			// The project has no any sprint
			if (sprint == null) {
				unplanneds = new ArrayList<>();
				normalizedSprint = "-1";
			} else {
				unplanneds = getUnplannedsInSprint(sprint.getId());
				normalizedSprint = String.valueOf(sprint.getId());
			}
		}
		// Get select sprint unplanneds
		else {
			try {
				unplanneds = getUnplannedsInSprint(Long.parseLong(normalizedSprint));
			} catch (NumberFormatException e) {
				unplanneds = new ArrayList<>();
			}
		}

		// write stories to XML format
		String projectName = (mProject != null && mProject.getName() != null) ? mProject.getName() : "";
		StringBuilder result = new StringBuilder();

		result.append("<UnplannedItems><Sprint>")
			.append("<Id>").append(normalizedSprint).append("</Id>")
			.append("<Name>Sprint ").append(normalizedSprint).append("</Name>")
			.append("</Sprint>");
		for (UnplannedObject unplanned : unplanneds) {
			result.append("<UnplannedItem>");
			result.append("<Id>").append(unplanned.getObjectId()).append("</Id>");
			result.append("<Link>").append(Translation.buildIssueLinkXml(projectName, unplanned.getObjectId(), "Unplanned")).append("</Link>");
			result.append("<Name>").append(TranslateSpecialChar.translateXMLChar(unplanned.getName())).append("</Name>");
			result.append("<SprintID>").append(unplanned.getSprintObjectId()).append("</SprintID>");
			result.append("<Estimate>").append(unplanned.getEstimation()).append("</Estimate>");
			result.append("<Status>").append(unplanned.getStatus().getName()).append("</Status>");
			result.append("<ActualHour>").append(unplanned.getActual()).append("</ActualHour>");
			result.append("<Handler>").append(unplanned.getHandlerName()).append("</Handler>");
			result.append("<Partners>").append(unplanned.getPartnersUsername()).append("</Partners>");
			result.append("<Notes>").append(TranslateSpecialChar.translateXMLChar(unplanned.getNotes())).append("</Notes>");
			result.append("</UnplannedItem>");
		}
		result.append("</UnplannedItems>");

		return result;
	}

	private long getHandlerId(String handlerUsername) {
		long handlerId = -1;
		AccountObject handler = AccountObject.resolveAccount(handlerUsername);
		if (handler != null) {
			handlerId = handler.getId();
		}
		return handlerId;
	}
	
	private List<Long> getPartnersId(String partnersUsername) {
		List<Long> partnersId = new ArrayList<>();
		if (partnersUsername != null && !partnersUsername.trim().isEmpty()) {
			for (String partnerUsername : partnersUsername.split(";")) {
				AccountObject partner = AccountObject.resolveAccount(partnerUsername);
				if (partner != null) {
					partnersId.add(partner.getId());
				}
			}
		}
		return partnersId;
	}
}
