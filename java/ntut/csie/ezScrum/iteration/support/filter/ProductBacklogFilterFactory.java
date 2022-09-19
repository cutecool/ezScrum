package ntut.csie.ezScrum.iteration.support.filter;

import java.util.List;

import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.iteration.core.ScrumEnum;


public class ProductBacklogFilterFactory {
	private static ProductBacklogFilterFactory factory = null;
	
	private ProductBacklogFilterFactory() {
		// empty
	}
	
	public static ProductBacklogFilterFactory getInstance() {
		if (factory == null) {
			return new ProductBacklogFilterFactory();
		}
		
		return factory;		
	}
	
	public AProductBacklogFilter getPBFilterFilter(String type, List<StoryObject> stories) {
		if (type == null) {
			return new NullFilter(stories);
		}
		if (type.equals(ScrumEnum.BACKLOG)) {
			return new BacklogedFilter(stories);
		} else if (type.equals(ScrumEnum.DETAIL)) {
			return new DetailedFilter(stories);
		} else if (type.equals(ScrumEnum.DONE)) {
			return new DoneFilter(stories);
		} else {
			return new NullFilter(stories);
		}
	}
	
	public AProductBacklogFilter getStoryFilter_byInfo(String type, List<StoryObject> stories, String info) {
		if (type == null) {
			return new NullFilter(stories);
		}
		if (type.equals(ScrumEnum.FILTER_NANE)) {
			return new IssueNameFilter(stories, info);
		} else {
			return new NullFilter(stories);
		}
	}
	
	public AProductBacklogFilter getTaskFilter_byInfo(String type, List<TaskObject> tasks, String info) {
		if (type == null) {
			return new NullFilter(tasks);
		}

		if (type.equals(ScrumEnum.FILTER_NANE)) {
			return new IssueNameFilter(tasks, info);
		} else if (type.equals(ScrumEnum.FILTER_HANDLER)) {
			return new TaskHandlerFilter(tasks, info);
		} else {
			return new NullFilter(tasks);
		}
	}
}
