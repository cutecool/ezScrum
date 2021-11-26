package ntut.csie.ezScrum.iteration.support.filter;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.dataObject.TaskObject;

public class IssueNameFilter extends AProductBacklogFilter {
	public <E> IssueNameFilter(List<E> issues, String info) {
		super(issues, info);
	}

	@Override
	protected List<StoryObject> FilterStories() {
		List<StoryObject> stories = super.getStories();
		List<StoryObject> fileredStories = new ArrayList<>();
		for (StoryObject story : stories) {
			// story name contains info
			String name = story.getName();
			if ( compareName(name) ) {
				fileredStories.add(story);
			}
		}
		return fileredStories;
	}

	@Override
	protected List<TaskObject> FilterTasks() {
		List<TaskObject> Tasks = super.getTasks();

		List<TaskObject> filerStories = new ArrayList<>();

		for (TaskObject task : Tasks) {
			// task name contains info
			String name = task.getName();
			if (compareName(name)) {
				filerStories.add(task);
			}
		}

		return filerStories;
	}

	private boolean compareName(String name) {
		if ((name != null) && (name.length() > 0)) {
			if (name.contains(this.mCompareInfo)) {
				return true;
			}
		}
		return false;
	}
}
