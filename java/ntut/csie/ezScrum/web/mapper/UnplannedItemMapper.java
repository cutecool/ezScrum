package ntut.csie.ezScrum.web.mapper;

import java.util.List;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.web.dataInfo.UnplannedInfo;

public class UnplannedItemMapper {
	
	private ProjectObject mProject;

	public UnplannedItemMapper(ProjectObject project) {
		mProject = project;
	}
	
	public UnplannedObject getUnplanned(long unplannedId) {
		return UnplannedObject.get(unplannedId);
	}

	public List<UnplannedObject> getUnplannedsInSprint(long sprintId) {
		SprintObject sprint = SprintObject.get(sprintId);
		return sprint.getUnplanneds();
	}
	
	public List<UnplannedObject> getAllUnplanneds() {
		return mProject.getUnplanneds();
	}

	public long addUnplanned(long projectId, long sprintId, UnplannedInfo unplannedInfo) {
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName(unplannedInfo.name).setNotes(unplannedInfo.notes)
			.setEstimation(unplannedInfo.estimate).setStatus(unplannedInfo.status)
			.setActual(unplannedInfo.actual).setHandlerId(unplannedInfo.handlerId)
			.setSprintObjectId(sprintId).setProjectObjectId(projectId)
			.setCreateTime(unplannedInfo.specificTime).save();
		
		for (long partnerId : unplannedInfo.partnersId) {
			unplanned.addPartner(partnerId);
		}
		return unplanned.getObjectId();
	}

	public void updateUnplanned(long unplannedId, UnplannedInfo unplannedInfo) {
		UnplannedObject unplanned = UnplannedObject.get(unplannedId);
		if (unplanned != null) {
			unplanned.setName(unplannedInfo.name).setNotes(unplannedInfo.notes)
			.setEstimation(unplannedInfo.estimate).setActual(unplannedInfo.actual)
			.setHandlerId(unplannedInfo.handlerId).setPartnersId(unplannedInfo.partnersId)
			.setStatus(unplannedInfo.status).setSprintObjectId(unplannedInfo.sprintId)
			.setUpdateTime(unplannedInfo.specificTime).save();
		}
	}

	public void deleteUnplanned(long unplannedId) {
		UnplannedObject unplanned = UnplannedObject.get(unplannedId);
		if (unplanned != null) {
			unplanned.delete();
		}
	}
}
