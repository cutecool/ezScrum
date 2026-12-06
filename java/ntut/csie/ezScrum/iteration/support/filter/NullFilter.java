package ntut.csie.ezScrum.iteration.support.filter;

import java.util.List;

import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;

public class NullFilter extends AProductBacklogFilter {

	public <E> NullFilter(List<E> issues) {
		super(issues);
	}

	@Override
	protected List<StoryObject> FilterStories() {
		return super.mStories;
	}

	@Override
	protected List<TaskObject> FilterTasks() {
		return super.mTasks;
	}
}
