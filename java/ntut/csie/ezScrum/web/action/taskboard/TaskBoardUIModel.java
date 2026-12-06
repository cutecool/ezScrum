package ntut.csie.ezScrum.web.action.taskboard;

import com.google.gson.annotations.SerializedName;

public class TaskBoardUIModel {

	@SerializedName(value = "ID")
	private String id = "0";
	
	@SerializedName(value = "SprintGoal")
	private String goal;
	
	@SerializedName(value = "Current_Story_Undone_Total_Point")
	private String currentStoryUndoneTotalPoint;
	
	@SerializedName(value = "Current_Task_Undone_Total_Point")
	private String currentTaskUndoneTotalPoint;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getGoal() {
		return goal;
	}

	public void setGoal(String goal) {
		this.goal = goal;
	}

	public String getCurrentStoryUndoneTotalPoint() {
		return currentStoryUndoneTotalPoint;
	}

	public void setCurrentStoryUndoneTotalPoint(String currentStoryUndoneTotalPoint) {
		this.currentStoryUndoneTotalPoint = currentStoryUndoneTotalPoint;
	}

	public String getCurrentTaskUndoneTotalPoint() {
		return currentTaskUndoneTotalPoint;
	}

	public void setCurrentTaskUndoneTotalPoint(String currentTaskUndoneTotalPoint) {
		this.currentTaskUndoneTotalPoint = currentTaskUndoneTotalPoint;
	}

}
