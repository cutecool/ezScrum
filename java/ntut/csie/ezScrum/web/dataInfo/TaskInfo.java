package ntut.csie.ezScrum.web.dataInfo;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.enums.TaskStatus;

public class TaskInfo {
	public long projectId = -1;
	public long taskId = -1;
	public long serialId;
	public long handlerId = -1;
	public long storyId;
	public long specificTime = 0;
	public String name;
	public String notes;
	public int estimate;
	public int remains;
	public int actual;
	public TaskStatus status = TaskStatus.UNCHECK;
	public List<Long> partnersId = new ArrayList<>();
}