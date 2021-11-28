package ntut.csie.ezScrum.web.dataInfo;

import ntut.csie.ezScrum.web.databaseEnum.SprintFieldConsts;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

public class SprintInfo {
	public long id = -1;
	public int interval = 0;
	public int teamSize = 0;
	public int hoursCanCommit = 0;
	public int focusFactor = 0;
	public String sprintGoal = "";
	public String startDate = "";
	public String dueDate = "";
	public String demoDate = "";
	public String demoPlace = "";
	public String dailyInfo = "";
	
	public SprintInfo() {}
	
	public SprintInfo(String jsonString) throws JSONException {
		loadJSON(jsonString);
	}
	
	private void loadJSON(String jsonString) throws JSONException {
		JSONObject sprint = new JSONObject(jsonString);
		try {
			id = sprint.getLong("id");
		} catch (JSONException e) {
			id = -1;
		}
		interval = sprint.getInt(SprintFieldConsts.INTERVAL);
		teamSize = sprint.getInt(SprintFieldConsts.MEMBERS);
		hoursCanCommit = sprint.getInt(SprintFieldConsts.AVAILABLE_HOURS);
		focusFactor = sprint.getInt(SprintFieldConsts.FOCUS_FACTOR);
		sprintGoal = sprint.getString(SprintFieldConsts.GOAL);
		startDate = sprint.getString(SprintFieldConsts.START_DATE);
		demoDate = sprint.getString(SprintFieldConsts.DEMO_DATE);
		demoPlace = sprint.getString(SprintFieldConsts.DEMO_PLACE);
		dailyInfo = sprint.getString(SprintFieldConsts.DAILY_INFO);
//		dueDate = sprint.getString(SprintFieldConsts.DUE_DATE);
	}
}
