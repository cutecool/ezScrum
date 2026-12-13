package ntut.csie.ezScrum.web.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ntut.csie.ezScrum.dao.RetrospectiveDao;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.web.dataInfo.RetrospectiveInfo;

public class RetrospectiveMapper {
	private ProjectObject mProject;
	private SprintObject mSprint;
	
	public RetrospectiveMapper(ProjectObject project) {
		mProject = project;
		mSprint = mProject.getCurrentSprint();
	}
	
	public RetrospectiveMapper(ProjectObject project, long sprintId) {
		mProject = project;
		mSprint = SprintObject.get(sprintId);
		if (mSprint == null) {
			throw new RuntimeException("Sprint#" + sprintId + " is not existed.");
		}
	}
	
	public long addRetrospective(RetrospectiveInfo retrospectiveInfo) {
		long sprintId = -1;
		if (mSprint != null) {
			sprintId = mSprint.getId();
		}
		RetrospectiveObject retrospective = new RetrospectiveObject(mSprint.getProjectId());
		retrospective.setName(retrospectiveInfo.name)
					 .setDescription(retrospectiveInfo.description)
					 .setType(retrospectiveInfo.type)
					 .setStatus(retrospectiveInfo.status)
					 .setSprintId(sprintId)
					 .save();
		return retrospective.getId();
	}
	
	public RetrospectiveObject getRetrospective(long retrospectiveId) {
		return RetrospectiveObject.get(retrospectiveId);
	}	

	public List<RetrospectiveObject> getRetrospectivesByType(String type) {
		if (mSprint == null) {
			return Collections.emptyList();
		}
		return mSprint.getRetrospectiveByType(type);
	}

	public List<RetrospectiveObject> getRetrospectivesByProject() {
		if (mProject == null) {
			return Collections.emptyList();
		}
		return mProject.getRetrospectives();
	}

	public List<RetrospectiveObject> getRetrospectivesBySprint(long sprintId) {
		if (mProject == null || sprintId <= 0) {
			return Collections.emptyList();
		}
		try {
			List<RetrospectiveObject> allInSprint = RetrospectiveDao.getInstance().getRetrospectivesBySprintId(sprintId);
			List<RetrospectiveObject> filtered = new ArrayList<>();
			for (RetrospectiveObject item : allInSprint) {
				if (item.getProjectId() == mProject.getId()) {
					filtered.add(item);
				}
			}
			return filtered;
		} catch (DaoCheckException e) {
			return Collections.emptyList();
		}
	}
	
	public void updateRetrospective(RetrospectiveInfo retrospectiveInfo) {
		RetrospectiveObject retrospective = RetrospectiveObject.get(retrospectiveInfo.id);
		retrospective.setName(retrospectiveInfo.name)
					 .setDescription(retrospectiveInfo.description)
					 .setType(retrospectiveInfo.type)
					 .setStatus(retrospectiveInfo.status)
					 .setSprintId(retrospectiveInfo.sprintId)
					 .save();
	}
	
	public void deleteRetrospective(long retrospectiveId) {
		RetrospectiveObject retrospective = RetrospectiveObject.get(retrospectiveId);
		if (retrospective != null) {
			retrospective.delete();
		}
	}
}
