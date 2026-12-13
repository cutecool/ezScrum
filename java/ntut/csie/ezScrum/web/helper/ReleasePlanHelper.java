package ntut.csie.ezScrum.web.helper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edu.emory.mathcs.backport.java.util.Collections;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.ReleaseObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.iteration.iternal.ReleaseBoard;
import ntut.csie.ezScrum.web.dataInfo.ReleaseInfo;
import ntut.csie.ezScrum.web.mapper.ReleasePlanMapper;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.ezScrum.web.support.Translation;
import ntut.csie.jcis.core.util.DateUtil;

public class ReleasePlanHelper {
	
	private static Logger logger = LoggerFactory.getLogger(ReleasePlanHelper.class);
	
	private ReleasePlanMapper mReleasePlanMapper;
	private ProjectObject mProject;

	public ReleasePlanHelper(ProjectObject project) {
		mProject = project;
		mReleasePlanMapper = new ReleasePlanMapper(mProject);
	}

	public List<ReleaseObject> getReleases() {
		return mReleasePlanMapper.getReleases();
	}

	public void deleteReleasePlan(long id) {
		mReleasePlanMapper.deleteRelease(id);
	}

	public void editRelease(ReleaseInfo releaseInfo) {
		mReleasePlanMapper.updateRelease(releaseInfo);
	}
	
	public long createRelease(ReleaseInfo releaseInfo) {
		return mReleasePlanMapper.addRelease(releaseInfo);
	}

	// return the release plan of releasePlanID
	public ReleaseObject getReleasePlan(long releaseId) {
		return mReleasePlanMapper.getRelease(releaseId);
	}

	// return the release plans of releasePlanID' string
	public List<ReleaseObject> getReleasesByIds(String releaseIds) {
		List<ReleaseObject> releases = new ArrayList<>();
		if (releaseIds.length() == 0) {
			return releases;
		}
		String[] releasesIdString = releaseIds.split(",");
		for (String releaseIdString : releasesIdString) {
			releases.add(mReleasePlanMapper.getRelease(Long
					.parseLong(releaseIdString)));
		}
		return releases;
	}

	// return the releaseID which has the sprintID (0 if none, matching v1.5.0)
	public long getReleaseIdBySprintId(long sprintId) {
		SprintObject sprint = SprintObject.get(sprintId);
		if (sprint == null) {
			return 0;
		}
		List<ReleaseObject> releases = mReleasePlanMapper.getReleases();
		for (ReleaseObject release : releases) {
			if (release.containsSprint(sprint)) {
				return release.getId();
			}
		}

		return 0;
	}

	/*
	 * from ShowReleasePlan2Action
	 */

	public List<ReleaseObject> sortStartDate(List<ReleaseObject> releases) {
		ArrayList<ReleaseObject> sortedReleases = new ArrayList<>();
		// ListReleaseDescs 依照 StartDate 排序
		for (ReleaseObject release : releases) {
			Date addDate = DateUtil.dayFilter(release.getStartDateString()); // 要新增的  Date

			if (!sortedReleases.isEmpty()) {
				int index = 0;
				for (index = 0; index < sortedReleases.size(); index++) {
					ReleaseObject desc = sortedReleases.get(index); // 目前要被比對的 release
					Date comparedDate = DateUtil
							.dayFilter(desc.getStartDateString()); // 要被比對的
					// Date
					if (addDate.compareTo(comparedDate) < 0) {
						break;
					}
				}
				sortedReleases.add(index, release);
			} else {
				sortedReleases.add(release);
			}
		}
		return sortedReleases;
	}

	public String setJson(List<ReleaseObject> releases, SprintPlanHelper sprintPlanHelper) {
		StringBuilder stringBuilder = new StringBuilder("[");
		boolean isFirstRelease = true;
		for (ReleaseObject release : releases) {
			if (isFirstRelease) {
				stringBuilder.append("{");
				isFirstRelease = false;
			}
			else {
				stringBuilder.append(",{");
			}
			stringBuilder.append("Type:\'Release\',");
			stringBuilder.append("ID:\'");
			stringBuilder.append(release.getId());
			stringBuilder.append("\',");
			stringBuilder.append("Name:\'");
			stringBuilder.append(TranslateSpecialChar.translateJSONChar(release.getName()));
			stringBuilder.append("\',");
			stringBuilder.append("StartDate:\'");
			stringBuilder.append(release.getStartDateString());
			stringBuilder.append("\',");
			stringBuilder.append("EndDate:\'");
			stringBuilder.append(release.getEndDateString());
			stringBuilder.append("\',");
			stringBuilder.append("Description:\'");
			stringBuilder.append(TranslateSpecialChar.translateJSONChar(release.getDescription()));
			stringBuilder.append("\',");
			

			if (release.getSprintsByRelease() != null
					&& !release.getSprintsByRelease().isEmpty()) {
				stringBuilder.append("expanded: true,");
				stringBuilder.append("iconCls:\'task-folder\',");
				stringBuilder.append("children:[");
				stringBuilder.append(setSprintToJson(release, sprintPlanHelper));
				stringBuilder.append("]");
			} else {
				stringBuilder.append("leaf: true");
			}
			stringBuilder.append("}");
		}
		stringBuilder.append("]");
		return stringBuilder.toString();
	}

	/**
	 * from AjaxGetReleasePlanAction, 將release讀出並列成list再轉成JSON
	 */
	public String setReleaseListToJson(List<ReleaseObject> releases) {
		JSONObject releaseJson = new JSONObject();
		JSONArray releaseJsonArray = new JSONArray();
		try {
			for (ReleaseObject release : releases) {
				releaseJsonArray.put(release.toJSON());
			}
			releaseJson.put("Releases", releaseJsonArray);
		} catch (JSONException e) {
			e.printStackTrace();
		}

		return releaseJson.toString();
	}

	/**
	 * from AjaxGetVelocityAction, 將被選到的release plans拿出他們的sprint
	 * point並算出velocity,算出平均值再轉成JSON
	 */
	public String getSprintVelocityToJson(List<ReleaseObject> releases, SprintBacklogHelper sprintPlanHelper) {
		JSONObject velocityJson = new JSONObject();
		JSONArray sprintJsonArray = new JSONArray();
		Map<String, Integer> storyInfoMap;
		double totalVelocity = 0;
		int sprintCount = 0; // 計算被選的release內的sprint總數
		try {
			for (ReleaseObject release : releases) {
				if (release == null) {
					break;
				}
				for (SprintObject sprint : release.getSprintsByRelease()) {
					JSONObject sprintplan = new JSONObject();
					sprintplan.put("ID", String.valueOf(sprint.getId()));
					sprintplan.put("Name",
							"Sprint" + String.valueOf(sprint.getId()));
					storyInfoMap = getStoryInfo(String.valueOf(sprint.getId()),
							sprintPlanHelper);
					sprintplan.put("Velocity", storyInfoMap.get("StoryPoint"));
					sprintJsonArray.put(sprintplan);
					totalVelocity += storyInfoMap.get("StoryPoint");
					sprintCount++;
				}
			}
			velocityJson.put("Sprints", sprintJsonArray);
			if (sprintCount != 0) {
				velocityJson.put("Average", totalVelocity / sprintCount);
			}
			else {
				velocityJson.put("Average", "");
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return velocityJson.toString();
	}

	/**
	 * form AjaxGetStoryCountAction 將被選到的release plans將所含的sprint中的story
	 * point算出總和,再轉成JSON
	 */
	public String getStoryCountChartJson(List<ReleaseObject> releases, SprintBacklogHelper sprintPlanHelper) {
		JSONObject storyCountJson = new JSONObject();
		JSONArray sprintJsonArray = new JSONArray();
		Map<String, Integer> storyInfoMap;
		int totalStoryCount = 0;
		int sprintCount = 0; // 計算被選的release內的sprint總數
		try {
			List<SprintObject> allSprints = new ArrayList<>();
			for (ReleaseObject release : releases) {
				if (release == null)
					break;
				for (SprintObject sprint : release.getSprintsByRelease()) {
					allSprints.add(sprint);
				}
			}

			Collections.sort(allSprints, new Comparator<SprintObject>() {
				@Override
				public int compare(SprintObject o1, SprintObject o2) {
					return (int) (o1.getId() - o2.getId());
				}
			});

			for (SprintObject sprint : allSprints) {
				JSONObject sprintJson = new JSONObject();
				sprintJson.put("ID", String.valueOf(sprint.getId()));
				sprintJson.put("Name",
						"Sprint" + String.valueOf(sprint.getId()));
				storyInfoMap = getStoryInfo(String.valueOf(sprint.getId()),
						sprintPlanHelper);
				totalStoryCount += storyInfoMap.get("StoryCount");
				sprintJson.put("StoryDoneCount",
						storyInfoMap.get("StoryDoneCount"));
				sprintJsonArray.put(sprintJson);
				sprintCount++;
			}
			storyCountJson.put("Sprints", sprintJsonArray);
			storyCountJson.put("TotalSprintCount", sprintCount);
			storyCountJson.put("TotalStoryCount", totalStoryCount);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		updateJsonInfo(storyCountJson);
		return storyCountJson.toString();
	}

	// 取得Sprint的Story資訊
	private Map<String, Integer> getStoryInfo(String sprintId, SprintBacklogHelper sprintBacklogHelper) {
		Map<String, Integer> storyInfoMap = new HashMap<>();
		List<StoryObject> stories = sprintBacklogHelper
				.getStoriesSortedByIdInSprint();
		int storyPoint = 0;
		int storyDoneCount = 0;
		for (StoryObject story : stories) {
			if (story.getStatus() == StoryObject.STATUS_DONE) {
				storyPoint += story.getEstimate();
				storyDoneCount++;
			}
		}
		storyInfoMap.put("StoryPoint", storyPoint);
		storyInfoMap.put("StoryCount", stories.size());
		storyInfoMap.put("StoryDoneCount", storyDoneCount);
		return storyInfoMap;
	}

	// 更新JSON string裡面的資訊, 第一次只建立story data
	private JSONObject updateJsonInfo(JSONObject jsonInfo) {
		try {
			// JSON是call by reference!!! 查memory=>System.identityHashCode(Object
			// x)
			JSONArray sprintJsonArray = (JSONArray) jsonInfo.get("Sprints");
			int sprintCount = jsonInfo.getInt("TotalSprintCount");
			int storyCount = jsonInfo.getInt("TotalStoryCount");
			int storyRemaining = jsonInfo.getInt("TotalStoryCount");
			double idealRange = (double) storyCount / sprintCount;
			for (int i = 0; i < sprintJsonArray.length(); i++) {
				JSONObject sprintJson = sprintJsonArray.getJSONObject(i);
				storyRemaining -= sprintJson.getInt("StoryDoneCount");
				sprintJson.put("StoryRemainingCount", storyRemaining);
				sprintJson.put("StoryIdealCount", storyCount
						- (idealRange * (i + 1)));
			}
			jsonInfo.put("Sprints", sprintJsonArray);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jsonInfo;
	}

	// 透過release 將 sprint 的資訊寫成 Json
	private String setSprintToJson(ReleaseObject release, SprintPlanHelper sprintPlanHelper) {
		StringBuilder stringBuilder = new StringBuilder("");
		if (release.getSprintsByRelease() != null) { // 有 sprint 資訊，則抓取 sprint 的 xml 資料
			boolean isFirstSprint = true;
			// 將資訊設定成 JSon 輸出格式
			for (SprintObject sprint : release.getSprintsByRelease()) {
				if (isFirstSprint) {
					stringBuilder.append("{");
					isFirstSprint = false;
				}
				else {
					stringBuilder.append(",{");
				}
				stringBuilder.append("Type:\'Sprint\',");
				stringBuilder.append("ID:\'");
				stringBuilder.append(sprint.getId());
				stringBuilder.append("\',");
				stringBuilder.append("Name:\'");
				stringBuilder.append(TranslateSpecialChar.translateJSONChar(sprint.getGoal()));
				stringBuilder.append("\',");
				stringBuilder.append("StartDate:\'");
				stringBuilder.append(sprint.getStartDateString());
				stringBuilder.append("\',");
				stringBuilder.append("EndDate:\'");
				stringBuilder.append(sprint.getEndDateString());
				stringBuilder.append("\',");
				stringBuilder.append("Interval:\'");
				stringBuilder.append(sprint.getInterval());
				stringBuilder.append("\',");
				stringBuilder.append("Description:\' \',");
				stringBuilder.append("iconCls:\'task\',");
				stringBuilder.append("leaf: true");
				stringBuilder.append("}");
			}
		}
		return stringBuilder.toString();
	}

	/**
	 * from AjaxShowStoryFromReleaseAction
	 */

	public StringBuilder showStoryFromRelease(long releaseId) {
		ReleaseObject release = mReleasePlanMapper.getRelease(releaseId);
		if (releaseId > 0) {
			List<StoryObject> stories = release.getStories();
			stories = sortStories(stories);

			// write stories to XML format
			String projectName = (mProject != null && mProject.getName() != null) ? mProject.getName() : "";
			StringBuilder stringBuilder = new StringBuilder();
			stringBuilder.append("<ExistingStories>");

			for (int i = 0; i < stories.size(); i++) {

				Long rawSprintId = stories.get(i).getSprintId();
				long sprintId = (rawSprintId != null) ? rawSprintId.longValue() : -1;
				stringBuilder.append("<Story>");
				stringBuilder.append("<Id>" + stories.get(i).getId() + "</Id>");
				stringBuilder.append("<Link>" + Translation.buildIssueLinkXml(projectName, stories.get(i).getId(), "Story") + "</Link>");
				stringBuilder.append("<Name>"
						+ replaceStr(stories.get(i).getName()) + "</Name>");
				stringBuilder.append("<Value>" + stories.get(i).getValue()
						+ "</Value>");
				stringBuilder.append("<Importance>"
						+ stories.get(i).getImportance() + "</Importance>");
				stringBuilder.append("<Estimate>"
						+ stories.get(i).getEstimate() + "</Estimate>");
				stringBuilder.append("<Status>" + stories.get(i).getStatus()
						+ "</Status>");
				stringBuilder.append("<Notes>"
						+ replaceStr(stories.get(i).getNotes()) + "</Notes>");
				stringBuilder.append("<HowToDemo>"
						+ replaceStr(stories.get(i).getHowToDemo())
						+ "</HowToDemo>");
				stringBuilder.append("<Release>" + releaseId + "</Release>");
				stringBuilder.append("<Sprint>" + sprintId + "</Sprint>");
				stringBuilder.append("<Tag>"
						+ replaceStr(joinTagOnStory(stories.get(i)
								.getTags(), ",")) + "</Tag>");
				stringBuilder.append("</Story>");
			}
			stringBuilder.append("</ExistingStories>");

			return stringBuilder;
		} else {
			return null;
		}
	}

	// sort story information by importance
	private List<StoryObject> sortStories(List<StoryObject> stories) {
		List<StoryObject> sortedStories = new ArrayList<>();

		for (StoryObject story : stories) {
			int index = 0;
			for (index = 0; index < sortedStories.size(); index++) {
				if (story.getImportance() > sortedStories.get(index).getImportance()) {
					break;
				}
			}
			sortedStories.add(index, story);
		}

		return sortedStories;
	}

	private String joinTagOnStory(List<TagObject> tags, String delimiter) {
		if (tags.isEmpty())
			return "";

		StringBuilder stringBuilder = new StringBuilder();

		for (TagObject x : tags)
			stringBuilder.append(x.getName() + delimiter);

		stringBuilder.delete(stringBuilder.length() - delimiter.length(), stringBuilder.length());

		return stringBuilder.toString();
	}

	private String replaceStr(String str) {
		if (str != null) {
			if (str.contains("&")) {
				str = str.replace("&", "&amp;");
			}

			if (str.contains("\"")) {
				str = str.replace("\"", "&quot;");
			}

			if (str.contains("<")) {
				str = str.replace("<", "&lt;");
			}

			if (str.contains(">")) {
				str = str.replace(">", "&gt;");
			}
		}

		return str;
	}
	
	public StringBuilder checkReleaseDateOverlapping(long releaseId, String startDateString,
			String dueDateString, String action) {
		List<ReleaseObject> releases = mReleasePlanMapper.getReleases();
		Date startDate = DateUtil.dayFilter(startDateString);
		Date dueDate = DateUtil.dayFilter(dueDateString);
		String result = "legal";
		for (ReleaseObject release : releases) {
			if (action.equals("edit") && (releaseId == release.getId())) {// 不與自己比較
				continue;
			}
			// check 日期的頭尾是否有在各個 release plan 日期範圍內
			if (release.contains(startDate) || release.contains(dueDate)) {
				result = "illegal";
				break;
			}
		}

		return new StringBuilder(result);
	}

	/*
	 * from GetReleaseBurndownChartDataAction
	 */
	public StringBuilder getReleaseBurndownChartData(long releaseId) {
		ReleaseObject release = mReleasePlanMapper.getRelease(releaseId);
		StringBuilder result = new StringBuilder("");
		try {
			ReleaseBoard releaseBoard = new ReleaseBoard(release);
			result.append(Translation.translateBurndownChartDataToJson(
					releaseBoard.getStoryIdealPointMap(),
					releaseBoard.getStoryRealPointMap()));
		} catch (Exception e) {
			result.append("{success: \"false\"}");
		}

		return result;
	}

}
