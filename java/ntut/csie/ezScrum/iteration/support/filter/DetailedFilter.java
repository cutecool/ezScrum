package ntut.csie.ezScrum.iteration.support.filter;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.dataObject.TaskObject;

public class DetailedFilter extends AProductBacklogFilter {

	public DetailedFilter(List<StoryObject> issues) {
		super(issues);
		mStories = FilterStories();
	}

	@Override
	protected List<StoryObject> FilterStories() {
		List<StoryObject> stories = mStories;
		List<StoryObject> fileredStories = new ArrayList<>();
		for (StoryObject story : stories) {
			// business value 存在  & estimate 存在 & importance 存在
			if (story.getValue() > 0 && story.getEstimate() > 0 && story.getImportance() > 0) {
				// status 為 new
				if (story.getStatus() == StoryObject.STATUS_UNCHECK) {
					fileredStories.add(story);
				}
			}
		}
		return fileredStories;
	}

	@Override
	protected List<TaskObject> FilterTasks() {
		// empty function
		return null;
	}
}
