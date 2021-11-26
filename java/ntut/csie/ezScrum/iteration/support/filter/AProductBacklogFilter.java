package ntut.csie.ezScrum.iteration.support.filter;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.dataObject.TaskObject;

public abstract class AProductBacklogFilter {
	protected List<StoryObject> mStories = new ArrayList<>();
	protected List<TaskObject> mTasks = new ArrayList<>();
	protected String mCompareInfo = null;
	
	protected abstract List<StoryObject> FilterStories();		// 過濾 Stories 的方法
	protected abstract List<TaskObject> FilterTasks();			// 過濾 Tasks 的方法
	
	public List<StoryObject> getStories() { return mStories; }
	public List<TaskObject> getTasks() { return mTasks; }
	
	public <E> AProductBacklogFilter(List<E> issues){
		for(Object object : issues){
			if (object instanceof StoryObject) {
				StoryObject story = (StoryObject) object;
				mStories.add(story);
			} else if(object instanceof TaskObject){
				TaskObject task = (TaskObject) object;
				mTasks.add(task);
			}
		}
	}
	
	public <E> AProductBacklogFilter(List<E> issues, String compareinfo) {
		mCompareInfo = compareinfo;
		
		for(Object object : issues){
			if (object instanceof StoryObject) {
				StoryObject story = (StoryObject) object;
				mStories.add(story);
			} else if(object instanceof TaskObject){
				TaskObject task = (TaskObject) object;
				mTasks.add(task);
			}
		}
		
		if(issues.get(0) instanceof StoryObject){
			mStories = FilterStories();
		} else if(issues.get(0) instanceof TaskObject){
			mTasks = FilterTasks();
		}
	}
}