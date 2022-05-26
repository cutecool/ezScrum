package ntut.csie.ezScrum.web.mapper;

import java.util.List;

import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.dataInfo.SprintInfo;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.dataObject.SprintObject;
import ntut.csie.ezScrum.web.dataObject.StoryObject;

public class SprintPlanMapper {
	private ProjectObject mProject;
	
	public SprintPlanMapper(ProjectObject project) {
		mProject = project;
	}

	/**
	 * Add New SprintPlan
	 */
	public long addSprint(SprintInfo sprintInfo) {
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProject.getId())
				.setInterval(sprintInfo.interval)
		        .setMembers(sprintInfo.teamSize)
		        .setAvailableHours(sprintInfo.hoursCanCommit)
		        .setFocusFactor(sprintInfo.focusFactor)
		        .setGoal(sprintInfo.sprintGoal)
		        .setStartDate(DateUtil.stringToDate(sprintInfo.startDate))
		        .setDemoDate(DateUtil.stringToDate(sprintInfo.demoDate))
		        .setDemoPlace(sprintInfo.demoPlace)
		        .setDailyInfo(sprintInfo.dailyInfo)
		        .setEndDate(DateUtil.stringToDate(sprintInfo.dueDate))
		        .save();
		return sprint.getId();
	}
	
	/**
	 * Get Sprint By SprintId
	 * @param sprintId
	 * @return SprintObject
	 */
	public SprintObject getSprint(long sprintId) {
		return SprintObject.get(sprintId);
	}

	/**
	 * Get Sprints in Project
	 * @return ArrayList<SprintObject>
	 */
	public List<SprintObject> getSprints() {
		return mProject.getSprints();
	}
	
	/**
	 * Get Stories in Sprint
	 * @param sprintId
	 * @return ArrayList<StoryObject>
	 */
	public List<StoryObject> getStoriesBySprintId(long sprintId) {
		SprintObject sprint = SprintObject.get(sprintId);
		return sprint.getStories();
	}
	
	/**
	 * Update Sprint by SprintInfo
	 * @param sprintInfo
	 */
	public void updateSprint(SprintInfo sprintInfo) {
		SprintObject sprint = SprintObject.get(sprintInfo.id);
		sprint.setInterval(sprintInfo.interval)
		        .setMembers(sprintInfo.teamSize)
		        .setAvailableHours(sprintInfo.hoursCanCommit)
		        .setFocusFactor(sprintInfo.focusFactor)
		        .setGoal(sprintInfo.sprintGoal)
		        .setStartDate(DateUtil.stringToDate(sprintInfo.startDate))
		        .setDemoDate(DateUtil.stringToDate(sprintInfo.demoDate))
		        .setDemoPlace(sprintInfo.demoPlace)
		        .setDailyInfo(sprintInfo.dailyInfo)
		        .setEndDate(DateUtil.stringToDate(sprintInfo.dueDate))
		        .save();
	}

	/**
	 * Delete Sprint By SprintId
	 * @param sprintId
	 */
	public void deleteSprint(long sprintId) {
		SprintObject sprint = SprintObject.get(sprintId);
		if (sprint != null) {
			sprint.delete();
		}
	}
	
	/**
	 * Exchange Old Sprint SerialId with new Sprint SerialId
	 */
	public void moveSprint(long oldId, long newId) {
		SprintObject oldSprint = SprintObject.get(oldId);
		SprintObject newSprint = SprintObject.get(newId);
		// exchange Serial Id
		if (oldSprint == null || newSprint == null) {
			return;
		}
		oldSprint.updateSprintId(newId);
		newSprint.updateSprintId(oldId);
	}
	
	public SprintObject getCurrentSprint() {
		return mProject.getCurrentSprint();
	}
	
	public SprintObject getLatestSprint() {
		return mProject.getLatestSprint();
	}
}
