package ntut.csie.ezScrum.iteration.support.filter;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.dataObject.TaskObject;

public class TaskHandlerFilter extends AProductBacklogFilter {
	public TaskHandlerFilter(List<TaskObject> tasks, String info) {
		super(tasks, info);
	}

	@Override
	protected List<StoryObject> FilterStories() {
		return mStories;
	}

	@Override
	protected List<TaskObject> FilterTasks() {
		List<TaskObject> tasks = mTasks;

		List<TaskObject> filteredTasks = new ArrayList<>();

		if (mCompareInfo.equals("ALL")) {
			filteredTasks.addAll(tasks);
		} else {
			for (TaskObject task : tasks) {
				// task handler contains info
				if ((task.getHandler() != null) && (task.getHandler().getUsername().equals(mCompareInfo))) {
					filteredTasks.add(task);
				}
			}
		}

		return filteredTasks;
	}
}
