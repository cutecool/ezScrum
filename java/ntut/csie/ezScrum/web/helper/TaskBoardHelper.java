package ntut.csie.ezScrum.web.helper;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.web.control.TaskBoard;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.mapper.SprintBacklogMapper;
import ntut.csie.ezScrum.web.support.Translation;

public class TaskBoardHelper {
	private ProjectObject mProject;
	private SprintBacklogLogic mSprintBacklogLogic;
	private SprintBacklogMapper mSprintBacklogMapper;
	private long mSprintId;

	/**
	 * for web service
	 * 
	 * @param project
	 * @param userSession
	 */
	public TaskBoardHelper(ProjectObject project) {
		mProject = project;
		mSprintBacklogMapper = mSprintBacklogLogic.getSprintBacklogMapper();
	}

	public TaskBoardHelper(ProjectObject project, long sprintId) {
		mProject = project;
		mSprintId = sprintId;
		mSprintBacklogLogic = new SprintBacklogLogic(mProject, mSprintId);
		mSprintBacklogMapper = mSprintBacklogLogic.getSprintBacklogMapper();
	}
	
	/**
	 * 傳出Story或Task burndown chart的數值json
	 */
	public String getSprintBurndownChartDataResponseText(String type) {
		String responseText = "{\"Points\":[],\"success\":true}";
		if (mProject == null || mSprintBacklogMapper == null || type == null) {
			return responseText;
		}
		int sprintCount = (new SprintPlanHelper(mProject).getSprints()).size();
		// backlog = null 代表沒有Sprint資訊
		if (sprintCount != 0) {
			// Get TaskBoard Data
			TaskBoard taskBoard = new TaskBoard(mSprintBacklogLogic, mSprintBacklogMapper);
			// Get Sprint Data
			if (type.equals("story")) {
				responseText = Translation.translateBurndownChartDataToJson(taskBoard.getStoryIdealPointMap(), taskBoard.getStoryRealPointMap());
			} else if (type.equals("task")) {
				responseText = Translation.translateBurndownChartDataToJson(taskBoard.getTaskIdealPointMap(), taskBoard.getTaskRealPointMap());
			}
		}
		return responseText;
	}

	/**
	 * 將TaskBoard上所需要的SprintInfo包成sprintInfoUI物件以json丟出去
	 */
	public StringBuilder getSprintInfoForTaskBoardText() {
		SprintInfoUI sprintInfoUI = null;
		// 如果Sprint存在的話，那麼就取出此Sprint的資料以回傳
		if ((mSprintBacklogMapper != null) && (mSprintBacklogMapper.getSprintId() > 0)) {
			long currentSprintID = mSprintBacklogMapper.getSprintId();
			SprintObject sprint = mSprintBacklogMapper.getSprint();
			double currentPoint = sprint.getStoryUnclosedPoints();
			double currentHours = sprint.getTaskRemainsPoints();
			boolean isCurrentSprint = false;
			ReleasePlanHelper releasePlanHelper = new ReleasePlanHelper(mProject);
			long releaseId = releasePlanHelper.getReleaseIdBySprintId(currentSprintID);
			if (mSprintBacklogMapper.getSprintEndDate().getTime() > (new Date()).getTime()) {
				isCurrentSprint = true;
			}
			sprintInfoUI = new SprintInfoUI(currentSprintID, mSprintBacklogMapper.getSprintGoal(), currentPoint, currentHours, releaseId, isCurrentSprint);
		} else {
			sprintInfoUI = new SprintInfoUI();
		}
		Gson gson = new Gson();
		return new StringBuilder(gson.toJson(sprintInfoUI));
	}
	
	/**
	 * 將TaskBoard上所顯示的Story與Task以json方式丟出資料
	 * 
	 * @param filterName the handler's name you want to filter
	 */
	public StringBuilder getTaskBoardStoryTaskListText(String filterName) {
		int storyLength = 0;
		List<TaskBoard_Story> storyList = new ArrayList<>();

		if ((mSprintBacklogMapper != null) && (mSprintBacklogMapper.getSprintId() > 0)) {
			List<StoryObject> stories = mSprintBacklogLogic.getStoriesSortedByImpInSprint();		// 根據Sprint的importance來取Story
			Map<Long, List<TaskObject>> storyToTasks = getStoryToTasksMap(stories);
			stories = filterStory(stories, storyToTasks, filterName);					// filter story

			for (StoryObject story : stories) {
				storyList.add(createTaskBoardStory(story, storyToTasks.get(story.getId())));
			}
			storyLength = stories.size();
		}
		else { // no sprint exist
			storyLength = 0;
		}

		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		Map<String, Object> jsonMap = new LinkedHashMap<>();
		jsonMap.put("Stories", storyList);
		jsonMap.put("success", true);
		jsonMap.put("Total", storyLength);
		return new StringBuilder(gson.toJson(jsonMap));
	}
	
	private class SprintInfoUI {
		private long ID = 0;
		private String SprintGoal = "";
		private double CurrentStoryPoint = 0d;
		private double CurrentTaskPoint = 0d;
		private String ReleaseID = "Release None";
		private boolean isCurrentSprint = false;

		public SprintInfoUI() {}

		public SprintInfoUI(long id, String goal, double sp, double tp, long releaseId, boolean current) {
			ID = id;
			SprintGoal = goal;
			CurrentStoryPoint = sp;
			CurrentTaskPoint = tp;
			ReleaseID = "Release #" + releaseId;
			isCurrentSprint = current;
		}
	}
	
	private List<StoryObject> filterStory(List<StoryObject> stories, Map<Long, List<TaskObject>> storyToTasksMap, String filtername) {
		List<StoryObject> filterStories = new ArrayList<>();
		// All member, return all story
		if (filtername.equals("ALL") || filtername.length() == 0) {
			return stories;
		} else {
			// filter member name by handler, return the story and task map relation
			for (StoryObject story : stories) {
				List<TaskObject> tasks = storyToTasksMap.get(story.getId());
				if (tasks != null) {
					List<TaskObject> filteredTasks = new ArrayList<>();

					for (TaskObject task : tasks) {
						String handlerUserName = task.getHandler() != null ? task.getHandler().getUsername() : "";
						String handlerDisplayName = task.getHandler() != null ? task.getHandler().getDisplayName() : "";
						if (checkParent(filtername, task.getPartnersUsername(), handlerUserName)
								|| checkParent(filtername, task.getPartnersDisplayName(), handlerDisplayName)) {
							filteredTasks.add(task);
						}
					}

					if (!filteredTasks.isEmpty()) {
						// cover new filter map
						storyToTasksMap.put(story.getId(), filteredTasks);
						filterStories.add(story);
					}
				}
			}
			return filterStories;
		}
	}

	// if partner of assignto is equals usename, return it
	public boolean checkParent(String name, String partners, String assignto) {
		String[] parents = partners.split(";");
		for (String p : parents) {
			if (name.compareTo(p) == 0) return true;
		}

		if (name.compareTo(assignto) == 0) return true;

		return false;
	}

	private TaskBoard_Story createTaskBoardStory(StoryObject story, List<TaskObject> tasks) {
		TaskBoard_Story TB_Story = new TaskBoard_Story(story);

		if (tasks != null) {
			for (TaskObject task : tasks) {
				TB_Story.Tasks.add(new TaskBoard_Task(task));
			}
		}
		return TB_Story;
	}

	private class TaskBoard_Story {
		String Id;
		String Name;
		String Value;
		String Estimate;
		String Importance;
		String Tag;
		String Status;
		String Notes;
		String HowToDemo;
		String Link;
		String Release;
		String Sprint;
		Boolean Attach;
		List<TaskBoard_AttachFile> AttachFileList;
		List<TaskBoard_Task> Tasks;

		public TaskBoard_Story(StoryObject story) {
			Id = String.valueOf(story.getId());
			Name = HandleSpecialChar(story.getName());
			Value = String.valueOf(story.getValue());
			Estimate = String.valueOf(story.getEstimate());
			Importance = String.valueOf(story.getImportance());
			Tag = Translation.Join(story.getTags(), ",");
			Status = story.getStatusString();
			Notes = HandleSpecialChar(story.getNotes());
			HowToDemo = HandleSpecialChar(story.getHowToDemo());
			Release = "";
			Sprint = String.valueOf(story.getSprintId());

			String projectName = (mProject != null && mProject.getName() != null) ? mProject.getName() : "";
			Link = Translation.buildIssueLink(projectName, story.getId(), "Story");
			AttachFileList = getAttachFilePath(story, story.getAttachFiles());

			if (!AttachFileList.isEmpty()) Attach = true;
			else Attach = false;

			Tasks = new ArrayList<>();
		}
	}

	private class TaskBoard_Task {
		String Id;
		String Name;
		String Estimate;
		String RemainHours;
		String HandlerUserName;
		String Notes;
		List<TaskBoard_AttachFile> AttachFileList;
		Boolean Attach;
		String Status;
		String Partners;
		String Link;
		String Actual;
		
		public TaskBoard_Task(TaskObject task) {
			Id = Long.toString(task.getId());
			Name = HandleSpecialChar(task.getName());
			Estimate = Translation.formatPoint(task.getEstimate());
			RemainHours = Translation.formatPoint(task.getRemains());
			Actual = Translation.formatPoint(task.getActual());
			HandlerUserName = task.getHandler() == null ? "" : task.getHandler().getDisplayName();
			Partners = task.getPartnersDisplayName();
			Status = task.getStatusString();
			Notes = HandleSpecialChar(task.getNotes());
			String projectName = (mProject != null && mProject.getName() != null) ? mProject.getName() : "";
			Link = Translation.buildIssueLink(projectName, task.getId(), "Task");
			AttachFileList = getAttachFilePath(task, task.getAttachFiles());
			if (!AttachFileList.isEmpty()) Attach = true;
			else Attach = false;
		}
	}

	private class TaskBoard_AttachFile {
		long FileId;
		String FileName;
		String FilePath;
		Date UploadDate;

		public TaskBoard_AttachFile(long id, String name, String path, Date date) {
			FileId = id;
			FileName = name;
			FilePath = path;
			UploadDate = date;
		}

		public Date getUploadDate() {
			return UploadDate;
		}
	}

	private List<TaskBoard_AttachFile> getAttachFilePath(StoryObject story, List<AttachFileObject> list) {

		List<TaskBoard_AttachFile> array = new ArrayList<>();
		for (AttachFileObject file : list) {
			array.add(new TaskBoard_AttachFile(file.getId(), file.getFileName(), "fileDownload.do?projectName="
			        + ProjectObject.get(story.getProjectId()).getName() + "&fileId=" + file.getId() + "&fileName=" + file.getFileName()
			        , new Date(file.getCreateTime())));
		}
		return array;
	}
	
	private List<TaskBoard_AttachFile> getAttachFilePath(TaskObject task, List<AttachFileObject> list) {

		List<TaskBoard_AttachFile> array = new ArrayList<>();
		for (AttachFileObject file : list) {
			ProjectObject project = ProjectObject.get(task.getProjectId());
			String projectName = project.getName();
			array.add(new TaskBoard_AttachFile(file.getId(), file.getFileName(), "fileDownload.do?projectName="
			        + projectName + "&fileId=" + file.getId() + "&fileName=" + file.getFileName()
			        , new Date(file.getCreateTime())));
		}
		return array;
	}

	private String HandleSpecialChar(String str) {
		if (str.contains("\n")) {
			str = str.replace("\n", "<br/>");
		}

		return str;
	}
	
	private Map<Long, List<TaskObject>> getStoryToTasksMap(List<StoryObject> stories) {
		Map<Long, List<TaskObject>> storyToTasks = new HashMap<>();
		for (StoryObject story : stories) {
			storyToTasks.put(story.getId(), story.getTasksBySpecificStory());
		}
		return storyToTasks;
	}
}
