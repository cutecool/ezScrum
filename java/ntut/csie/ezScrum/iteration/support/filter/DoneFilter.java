package ntut.csie.ezScrum.iteration.support.filter;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;

public class DoneFilter extends AProductBacklogFilter {

	public DoneFilter(List<StoryObject> issues) {
		super(issues);
		mStories = FilterStories();
	}

	@Override
	protected List<StoryObject> FilterStories() {
		List<StoryObject> stories = mStories;
		List<StoryObject> filererStories = new ArrayList<>();
		for (StoryObject story : stories) {
			// status is closed
			if (story.getStatus() == StoryObject.STATUS_DONE) {
				filererStories.add(story);
			}
		}
		return filererStories;
	}

	@Override
	protected List<TaskObject> FilterTasks() {
		// empty function
		return null;
	}
}
