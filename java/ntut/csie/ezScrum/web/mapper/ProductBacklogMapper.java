package ntut.csie.ezScrum.web.mapper;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.ReleaseObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.core.IIssue;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.internal.MantisService;
import ntut.csie.ezScrum.web.dataInfo.AttachFileInfo;
import ntut.csie.ezScrum.web.dataInfo.StoryInfo;
import ntut.csie.ezScrum.web.helper.ReleasePlanHelper;

public class ProductBacklogMapper {
	private ProjectObject mProject;
	private MantisService mMantisService;

	public ProductBacklogMapper(ProjectObject project) {
		mProject = project;
	}

	private MantisService getMantisService() {
		if (mMantisService == null) {
			Configuration config = new Configuration();
			mMantisService = new MantisService(config);
		}
		return mMantisService;
	}
	
	public List<StoryObject> getUnclosedStories() {
		List<StoryObject> unclosedStories = new ArrayList<>();
		List<StoryObject> stories = mProject.getStories();
		for (StoryObject story : stories) {
			if (story.getStatus() != StoryObject.STATUS_DONE) {
				unclosedStories.add(story);
			}
		}
		return unclosedStories;
	}

	public void updateStoryRelation(long storyId, long sprintId, int estimate, int importance, Date date) {
		StoryObject story = StoryObject.get(storyId);
		story.setSprintId(sprintId)
		     .setEstimate(estimate)
		     .setImportance(importance)
		     .save(date.getTime());
	}

	// get all stories by release
	public List<StoryObject> getStoriesByRelease(long releaseId) {
		ReleasePlanHelper releasePlanHelper = new ReleasePlanHelper(mProject);
		ReleaseObject release = releasePlanHelper.getReleasePlan(releaseId);
		
		List<StoryObject> stories = new ArrayList<>();

		for (SprintObject sprint : release.getSprintsByRelease()) {
			List<StoryObject> storiesInSprint = sprint.getStories();
			for (StoryObject story : storiesInSprint) {
				stories.add(story);
			}
		}
		return stories;
	}

	public StoryObject getStory(long id) {
		return StoryObject.get(id);
	}
	
	public void updateStory(StoryInfo storyInfo) {
		List<Long> tagsId = getTagsIdByTagsName(storyInfo.tags);
		StoryObject story = StoryObject.get(storyInfo.id);
		story.setName(storyInfo.name)
	         .setEstimate(storyInfo.estimate)
	         .setImportance(storyInfo.importance)
	         .setNotes(storyInfo.notes)
	         .setHowToDemo(storyInfo.howToDemo)
	         .setSprintId(storyInfo.sprintId)
	         .setStatus(storyInfo.status)
	         .setValue(storyInfo.value)
	         .setTags(tagsId)
	         .save();
	}

	public StoryObject addStory(long projectId, StoryInfo storyInfo) {
		List<Long> tagsId = getTagsIdByTagsName(storyInfo.tags);
		StoryObject story = new StoryObject();
		story.setName(storyInfo.name)
		     .setEstimate(storyInfo.estimate)
		     .setImportance(storyInfo.importance)
		     .setNotes(storyInfo.notes)
		     .setHowToDemo(storyInfo.howToDemo)
		     .setSprintId(storyInfo.sprintId)
		     .setStatus(storyInfo.status)
		     .setValue(storyInfo.value)
		     .setTags(tagsId)
		     .setProjectId(projectId)
		     .save();
		return getStory(story.getId());
	}

	public void modifyStoryName(long storyId, String name, Date modifyDate) {
		StoryObject story = getStory(storyId);

		if ((story != null) && (!story.getName().equals(name))) {
			story.setName(name);
			story.save(modifyDate.getTime());
		}
	}
	
	// delete story 用
	public void deleteStory(long storyId) {
		StoryObject story = StoryObject.get(storyId);
		if(story != null){
			story.delete();
		}
	}

	public void removeTask(long taskId, long parentId) {
		StoryObject story = StoryObject.get(parentId);
		List<TaskObject> tasks = story.getTasksBySpecificStory();
		for(TaskObject taskObject : tasks){
			if(taskObject.getId() == taskId){
				taskObject.setStoryId(null);
				taskObject.save();
			}
		}
	}

	// 新增自訂分類標籤
	public long addNewTag(String name) {
		TagObject tag = new TagObject();
		tag.setName(name).setProjectId(mProject.getId()).save();
		return tag.getObjectId();
	}

	// 刪除自訂分類標籤
	public void deleteTag(long id) {
		TagObject tag = TagObject.get(id);
		if(tag != null){
			tag.delete();
		}
	}

	// 取得自訂分類標籤列表
	public List<TagObject> getTags() {
		ProjectObject project = ProjectObject.get(mProject.getName());
		return project.getTags();
	}

	// 對Story設定自訂分類標籤
	public void addTagToStory(long storyId, long tagId) {
		StoryObject story = StoryObject.get(storyId);
		if(story != null){
			story.addTag(tagId);
			story.save();
		}
	}

	// 移除Story的自訂分類標籤
	public void removeTagFromStory(long storyId, long tagId) {
		StoryObject story = StoryObject.get(storyId);
		if(story != null){
			story.removeTag(tagId);
			story.save();
		}
	}

	public void updateTag(long tagId, String tagName) {
		TagObject tag = TagObject.get(tagId);
		if(tag != null){
			tag.setName(tagName);
			tag.save();
		}
	}

	public boolean isTagExisting(String name) {
		ProjectObject project = ProjectObject.get(mProject.getName());
		TagObject tag = project.getTagByName(name);
		return (tag != null);
	}

	public TagObject getTagByName(String name) {
		ProjectObject project = ProjectObject.get(mProject.getName());
		return project.getTagByName(name);
	}

	public long addAttachFile(AttachFileInfo attachFileInfo) {
		AttachFileObject.Builder attachFileBuilder = new AttachFileObject.Builder();
		attachFileBuilder.setIssueId(attachFileInfo.issueId);
		attachFileBuilder.setIssueType(attachFileInfo.issueType);
		attachFileBuilder.setContentType(attachFileInfo.contentType);
		attachFileBuilder.setName(attachFileInfo.name);
		attachFileBuilder.setPath(attachFileInfo.path);

		AttachFileObject attachFile = attachFileBuilder.build();
		long projectId = attachFileInfo.projectId > 0
				? attachFileInfo.projectId
				: (mProject != null ? mProject.getId() : 0);
		attachFile.setProjectId(projectId);
		if (attachFileInfo.path != null && !attachFileInfo.path.isEmpty()) {
			File contentFile = new File(attachFileInfo.path);
			if (contentFile.exists() && contentFile.isFile()) {
				attachFile.setContent(contentFile);
				attachFile.setFileSize(contentFile.length());
			}
		}
		try {
			return AttachFileDao.getInstance().create(attachFile);
		} catch (DaoCheckException e) {
			e.printStackTrace();
			return -1;
		}
	}

	// for ezScrum v1.8
	public void deleteAttachFile(long fileId) {
		AttachFileDao.getInstance().delete(fileId);
	}

	/**
	 * 抓取attach file for ezScrum v1.8
	 */
	public AttachFileObject getAttachfile(long fileId) {
		try {
			return AttachFileDao.getInstance().get(fileId);
		} catch (DaoCheckException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	private List<Long> getTagsIdByTagsName(String originTagsName){
		// process story info tag String
		List<Long> tagsId = new ArrayList<>();
		if (originTagsName != null && originTagsName.length() > 0) {
			for (String tagName : originTagsName.split(",")) {
				TagObject tag = mProject.getTagByName(tagName);
				if (tag != null) {
					tagsId.add(tag.getObjectId());
				}
			}
		}
		return tagsId;
	}
	
	public List<StoryObject> getStories() {
		return mProject.getStories();
	}
	
	// will remove
	@ Deprecated
	public IIssue[] getIssues(String category) throws SQLException {
		MantisService mantisService = getMantisService();
		mantisService.openConnect();
		IIssue[] issues = mantisService.getIssues(mProject.getName(), category);
		mantisService.closeConnect();
		return issues;
	}
	
	// will remove
	@ Deprecated
	public void updateIssueValue(IIssue newIssue, boolean addHistory) {
		long issueId = newIssue.getIssueID();
		IIssue oldIssue = getIssue(issueId);
		
		if (addHistory) {
			if (!newIssue.getSummary().equals(oldIssue.getSummary())) {
				addHistory(issueId, newIssue.getIssueType(), HistoryType.NAME,
						oldIssue.getSummary(), newIssue.getSummary());
			}
			if (!newIssue.getValue().equals(oldIssue.getValue())) {
				addHistory(issueId, newIssue.getIssueType(), HistoryType.VALUE,
						oldIssue.getValue(), newIssue.getValue());
			}
			if (!newIssue.getImportance().equals(oldIssue.getImportance())) {
				addHistory(issueId, newIssue.getIssueType(), HistoryType.IMPORTANCE,
						oldIssue.getImportance(), newIssue.getImportance());
			}
			if (!newIssue.getEstimated().equals(oldIssue.getEstimated())) {
				addHistory(issueId, newIssue.getIssueType(), HistoryType.ESTIMATION,
						oldIssue.getEstimated(), newIssue.getEstimated());
			}
			if (!newIssue.getHowToDemo().equals(oldIssue.getHowToDemo())) {
				addHistory(issueId, newIssue.getIssueType(), HistoryType.HOWTODEMO,
						oldIssue.getHowToDemo(), newIssue.getHowToDemo());
			}
			if (!newIssue.getNotes().equals(oldIssue.getNotes())) {
				addHistory(issueId, newIssue.getIssueType(), HistoryType.NOTE,
						oldIssue.getNotes(), newIssue.getNotes());
			}
		}
		MantisService mantisService = getMantisService();
		mantisService.openConnect();
		mantisService.updateBugNote(newIssue);
		mantisService.closeConnect();
	}
	
	// will remove
	@ Deprecated
	public void addHistory(long issueId, IssueType issueType, HistoryType historyType,
			String oldValue, String newValue) {
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(issueId).setIssueType(issueType).setHistoryType(historyType)
			.setNewValue(newValue).setCreateTime(System.currentTimeMillis()).save();
	}
	
	// will remove
	@ Deprecated
	public IIssue getIssue(long id) {
		MantisService mantisService = getMantisService();
		mantisService.openConnect();
		IIssue issue = mantisService.getIssue(id);
		mantisService.closeConnect();
		return issue;
	}
	
	// will remove
	@ Deprecated
	public void updateStoryRelation(long issueId, String releaseId,
			String sprintId, String estimate, String importance, Date date) {
		MantisService mantisService = getMantisService();
		mantisService.openConnect();
		mantisService.updateStoryRelationTable(issueId, mProject.getName(),
				releaseId, sprintId, estimate, importance, date);
		mantisService.closeConnect();
	}
}
