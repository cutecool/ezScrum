package ntut.csie.ezScrum.web.support;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.TagDao;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.core.IIssue;
import ntut.csie.ezScrum.iteration.core.ScrumEnum;

public class Translation {

	/**
	 * Format numeric point/hour values for display: omit trailing ".0" for whole numbers
	 * while preserving fractional decimals when present (e.g. 5.0 -> "5", 5.5 -> "5.5").
	 */
	public static String formatPoint(double value) {
		if (Double.isNaN(value) || Double.isInfinite(value) || value == 0.0d) {
			return "0";
		}
		if (value == Math.rint(value) && Math.abs(value) < Long.MAX_VALUE) {
			return Long.toString((long) value);
		}
		return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
	}

	/**
	 * Build a relative URL to the Issue Detail page (ShowIssueInformation.jsp).
	 * Includes issueType to disambiguate Story / Task / Retrospective / Unplanned IDs across separate tables.
	 */
	public static String buildIssueLink(String projectName, long issueId, String issueType) {
		if (issueId <= 0) {
			return "";
		}
		StringBuilder url = new StringBuilder("showIssueInformation.do?issueID=").append(issueId);
		if (issueType != null && !issueType.trim().isEmpty()) {
			url.append("&issueType=").append(encodeUrlParam(issueType.trim()));
		}
		if (projectName != null && !projectName.trim().isEmpty()) {
			url.append("&projectName=").append(encodeUrlParam(projectName.trim()));
		}
		return url.toString();
	}

	public static String buildIssueLinkXml(String projectName, long issueId, String issueType) {
		return TranslateSpecialChar.translateXMLChar(buildIssueLink(projectName, issueId, issueType));
	}

	private static String encodeUrlParam(String value) {
		try {
			return URLEncoder.encode(value, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			return value;
		}
	}

	private static String resolveProjectName(long projectId, Map<Long, ProjectObject> projectCache) {
		if (projectId <= 0) {
			return "";
		}
		ProjectObject project;
		if (projectCache != null) {
			if (!projectCache.containsKey(projectId)) {
				projectCache.put(projectId, ProjectObject.get(projectId));
			}
			project = projectCache.get(projectId);
		} else {
			project = ProjectObject.get(projectId);
		}
		return (project != null && project.getName() != null) ? project.getName() : "";
	}

	// for GetEditStoryInfoAction
	public static String translateStoryToXML(StoryObject story) {
		String projectName = resolveProjectName(story.getProjectId(), null);

		StringBuilder responseText = new StringBuilder();
		responseText.append("<ProductBacklog>");
		responseText.append("<Total>1</Total>");
		responseText.append("<Story>");
		responseText.append("<Id>" + story.getId() + "</Id>");
		responseText.append("<Link>" + buildIssueLinkXml(projectName, story.getId(), "Story") + "</Link>");
		responseText.append("<Name>"
				+ TranslateSpecialChar.translateXMLChar(story.getName()) + "</Name>");
		responseText.append("<Value>" + story.getValue() + "</Value>");
		responseText.append("<Importance>" + story.getImportance()
				+ "</Importance>");
		responseText.append("<Estimate>" + story.getEstimate() + "</Estimate>");
		responseText.append("<Status>" + story.getStatusString() + "</Status>");
		responseText
				.append("<Notes>"
						+ TranslateSpecialChar.translateXMLChar(story.getNotes())
						+ "</Notes>");
		responseText.append("<HowToDemo>"
				+ TranslateSpecialChar.translateXMLChar(story.getHowToDemo())
				+ "</HowToDemo>");
		responseText.append("<Release></Release>");
		Long xmlSprintId = story.getSprintId();
		if (xmlSprintId == null || xmlSprintId == StoryObject.NO_PARENT || xmlSprintId <= 0) {
			responseText.append("<Sprint>None</Sprint>");			
		} else {
			responseText.append("<Sprint>" + xmlSprintId + "</Sprint>");
		}
		responseText.append("<Tag>"
				+ TranslateSpecialChar.translateXMLChar(Join(story.getTags(), ","))
				+ "</Tag>");
		if (story.getAttachFiles().isEmpty())
			responseText.append("<Attach>false</Attach>");
		else
			responseText.append("<Attach>true</Attach>");
		responseText.append("</Story>");
		responseText.append("</ProductBacklog>");

		return responseText.toString();
	}

	public static String translateStoryToJson(StoryObject story) {
		List<StoryObject> storie = new ArrayList<>();
		storie.add(story);
		return translateStoriesToJson(storie);
	}

	// for ShowProductBacklogAction
	public static String translateStoriesToJson(List<StoryObject> stories) {

		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);
			responseText.put("Total", stories.size());
			JSONArray jsonStroies = new JSONArray();

			// Batch preload tags, attach files, and project names per projectId to avoid N+1 queries
			Map<Long, Map<Long, List<TagObject>>> projectTagsCache = new HashMap<>();
			Map<Long, Map<Long, List<AttachFileObject>>> projectAttachCache = new HashMap<>();
			Map<Long, ProjectObject> projectCache = new HashMap<>();
			DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.DEFAULT, DateFormat.DEFAULT);

			for (StoryObject story : stories) {
				long projectId = story.getProjectId();
				if (projectId > 0 && !projectTagsCache.containsKey(projectId)) {
					try {
						projectTagsCache.put(projectId, TagDao.getInstance().getTagsGroupedByStoryId(projectId));
					} catch (DaoCheckException e) {
						projectTagsCache.put(projectId, null);
					}
					try {
						projectAttachCache.put(projectId,
								AttachFileDao.getInstance().getStoryAttachFilesGroupedByStoryId(projectId));
					} catch (DaoCheckException e) {
						projectAttachCache.put(projectId, null);
					}
				}
			}

			for (int i = 0; i < stories.size(); i++) {
				StoryObject story = stories.get(i);
				long projectId = story.getProjectId();
				JSONObject jsonStory = new JSONObject();

				Map<Long, List<TagObject>> tagsByStory = projectTagsCache.get(projectId);
				List<TagObject> tags = (tagsByStory != null)
						? tagsByStory.getOrDefault(story.getId(), Collections.emptyList())
						: story.getTags();

				Map<Long, List<AttachFileObject>> attachByStory = projectAttachCache.get(projectId);
				List<AttachFileObject> attachFiles = (attachByStory != null)
						? attachByStory.getOrDefault(story.getId(), Collections.emptyList())
						: story.getAttachFiles();

				jsonStory.put("Id", story.getId());
				jsonStory.put("Type", "Story");
				jsonStory.put("Name", TranslateSpecialChar.translateJSONChar(story.getName()));
				jsonStory.put("Value", story.getValue());
				jsonStory.put("Estimate", story.getEstimate());
				jsonStory.put("Importance", story.getImportance());
				jsonStory.put("Tag", TranslateSpecialChar.translateJSONChar(Join(tags, ",")));
				jsonStory.put("Status", story.getStatusString());
				jsonStory.put("Notes", TranslateSpecialChar.translateJSONChar(story.getNotes()));
				jsonStory.put("HowToDemo", TranslateSpecialChar.translateJSONChar(story.getHowToDemo()));
				String projectName = resolveProjectName(projectId, projectCache);
				jsonStory.put("Link", buildIssueLink(projectName, story.getId(), "Story"));
				jsonStory.put("Release", "");
				Long sprintId = story.getSprintId();
				if (sprintId == null || sprintId == StoryObject.NO_PARENT || sprintId <= 0) {
					jsonStory.put("Sprint", "None");
				} else {
					jsonStory.put("Sprint", sprintId);
				}
				jsonStory.put("FilterType", getFilterType(story));

				jsonStory.put("Attach", !attachFiles.isEmpty());

				JSONArray jsonAttachFiles = new JSONArray();
				if (!attachFiles.isEmpty()) {
					for (AttachFileObject attachFile : attachFiles) {
						JSONObject jsonAttachFile = new JSONObject();
						jsonAttachFile.put("IssueId", attachFile.getIssueId());
						jsonAttachFile.put("FileId", attachFile.getId());
						jsonAttachFile.put("FileName", TranslateSpecialChar.translateJSONChar(attachFile.getFileName()));

						// parse Dateformat as Gson Default DateFormat (TaskBoard
						// page)
						Date date = new Date(attachFile.getCreateTime());
						String attachTime = dateFormat.format(date);
						jsonAttachFile.put("UploadDate", attachTime);
						jsonAttachFile.put("FilePath",
								"fileDownload.do?projectName=" + projectName
										+ "&fileId=" + attachFile.getId()
										+ "&fileName=" + attachFile.getFileName());
						jsonAttachFiles.put(jsonAttachFile);
					}
				}
				jsonStory.put("AttachFileList", jsonAttachFiles);

				jsonStroies.put(jsonStory);
			}
			responseText.put("Stories", jsonStroies);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return responseText.toString();
	}

	public static String translateTaskToJson(TaskObject task) {
		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);
			responseText.put("Total", 1);

			JSONObject jsonTask = new JSONObject();
			jsonTask.put("Id", task.getId());
			jsonTask.put("Name", TranslateSpecialChar.translateJSONChar((task.getName())));
			jsonTask.put("Value", "");
			jsonTask.put("Estimate", task.getEstimate());
			jsonTask.put("Importance", "");
			jsonTask.put("Tag", "");
			jsonTask.put("Status", task.getStatusString());
			jsonTask.put("Notes", TranslateSpecialChar.translateJSONChar(task.getNotes()));
			jsonTask.put("HowToDemo", "");
			String projectName = resolveProjectName(task.getProjectId(), null);
			jsonTask.put("Link", buildIssueLink(projectName, task.getId(), "Task"));
			jsonTask.put("Release", "");
			jsonTask.put("Sprint", "");
			jsonTask.put("FilterType", "");

			if (!task.getAttachFiles().isEmpty()) {
				jsonTask.put("Attach", true);
			} else {
				jsonTask.put("Attach", false);
			}

			JSONArray attachFiles = new JSONArray();
			for (AttachFileObject attachFile : task.getAttachFiles()) {
				JSONObject attachFileJson = new JSONObject();
				attachFileJson.put("IssueId", attachFile.getIssueId());
				attachFileJson.put("IssueType", attachFile.getIssueType().getName());
				attachFileJson.put("FileId", attachFile.getId());
				attachFileJson.put("FileName", attachFile.getFileName());
				attachFileJson.put("FilePath", "fileDownload.do?projectName="
						+ task.getProjectId() + "&fileId=" + attachFile.getId()
						+ "&fileName=" + attachFile.getFileName());

				DateFormat dateFormat = DateFormat.getDateTimeInstance(
						DateFormat.DEFAULT, DateFormat.DEFAULT);
				Date date = new Date(attachFile.getCreateTime());
				String attachTime = dateFormat.format(date);

				attachFileJson.put("UploadDate", attachTime);
				attachFiles.put(attachFileJson);
			}

			jsonTask.put("AttachFileList", attachFiles);
			responseText.put("Tasks", new JSONArray().put(jsonTask));

			return responseText.toString();
		} catch (JSONException e) {
		}
		return new JSONObject().toString();
	}

	// for Taskboard, CO data, include Handler + Partners
	public static String translateTaskboardIssueToJson(IIssue issue) {
		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);

			JSONObject jsonIssue = new JSONObject();
			// 若需要其他欄位請再新增
			jsonIssue.put("Id", issue.getIssueID());
			jsonIssue.put("Link", TranslateSpecialChar.translateJSONChar(issue.getIssueLink()));
			jsonIssue.put("Name", TranslateSpecialChar.translateJSONChar((issue.getSummary())));
			jsonIssue.put("Handler", issue.getAssignto());
			jsonIssue.put("Partners", issue.getPartners());
			responseText.put("Issue", jsonIssue);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return responseText.toString();
	}

	public static String translateTaskboardStoryToJson(StoryObject story) {
		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);
			JSONObject jsonIssue = new JSONObject();
			// 若需要其他欄位請再新增
			jsonIssue.put("Id", story.getId());
			String projectName = resolveProjectName(story.getProjectId(), null);
			jsonIssue.put("Link", buildIssueLink(projectName, story.getId(), "Story"));
			jsonIssue.put("Name", story.getName());
			jsonIssue.put("Estimate", story.getEstimate());
			jsonIssue.put("Handler", "");
			jsonIssue.put("Partners", "");
			responseText.put("Issue", jsonIssue);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return responseText.toString();
	}

	public static String translateTaskboardTaskToJson(TaskObject task) {
		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);
			JSONObject jsonIssue = new JSONObject();
			// 若需要其他欄位請再新增
			jsonIssue.put("Id", task.getId());
			String projectName = resolveProjectName(task.getProjectId(), null);
			jsonIssue.put("Link", buildIssueLink(projectName, task.getId(), "Task"));
			jsonIssue.put("Name", task.getName());
			jsonIssue.put("Handler", task.getHandler() == null ? "" : task
					.getHandler().getDisplayName());
			jsonIssue.put("Partners", task.getPartnersDisplayName());
			responseText.put("Issue", jsonIssue);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return responseText.toString();
	}

	private static String getFilterType(StoryObject story) {

		// status 為 Done
		if (story.getStatus() == StoryObject.STATUS_DONE) {
			return ScrumEnum.DONE;
		}

		// business value 存在 & estimate 存在 & importance 存在
		if (story.getValue() > 0 && story.getEstimate() > 0
				&& story.getImportance() > 0
				&& story.getStatus() == StoryObject.STATUS_UNCHECK) {
			return ScrumEnum.DETAIL;
		}
		// business value 不存在 以及 其他狀況預設為 Backlog
		return ScrumEnum.BACKLOG;
	}

	// for AjaxGetSprintIndexInfoAction
	public static String translateSprintInfoToJson(long currentSprintId,
			double InitialPoint, double CurrentPoint, double InitialHours,
			double CurrentHours, long releaseId, String SprintGoal,
			String StoryChartUrl, String TaskChartUrl, boolean isCurrentSprint)
			throws JSONException {

		JSONObject responseText = new JSONObject();
		responseText.put("success", true);
		responseText.put("Total", 1);
		JSONObject sprint = new JSONObject();
		sprint.put("Id", currentSprintId);
		sprint.put(
				"Name",
				"Sprint #"
						+ TranslateSpecialChar.translateJSONChar(String.valueOf(currentSprintId)));
		sprint.put("InitialPoint", formatPoint(InitialPoint));
		sprint.put("CurrentPoint", formatPoint(CurrentPoint));
		sprint.put("InitialHours", formatPoint(InitialHours));
		sprint.put("CurrentHours", formatPoint(CurrentHours));
		sprint.put(
				"ReleaseID",
				"Release #"
						+ TranslateSpecialChar.HandleNullString(Long.toString(releaseId)));
		sprint.put("SprintGoal", TranslateSpecialChar.translateJSONChar(SprintGoal));
		sprint.put("StoryChartUrl", StoryChartUrl);
		sprint.put("TaskChartUrl", TaskChartUrl);
		sprint.put("IsCurrentSprint", isCurrentSprint);
		responseText.put("Sprint", sprint);

		return responseText.toString();
	}

	// for ShowSprintBacklogAction
	public static String translateSprintBacklogToJson(
			List<StoryObject> stories, long currentSprintId,
			double currentPoint, double limitedPoint, double taskPoint,
			long releaseId, String sprintGoal) {

		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);
			responseText.put("Total", stories.size());

			JSONObject sprint = new JSONObject();
			sprint.put("Id", currentSprintId);
			sprint.put(
					"Name",
					"Sprint #"
							+ TranslateSpecialChar.translateJSONChar(String.valueOf(currentSprintId)));
			sprint.put("CurrentPoint", currentPoint);
			sprint.put("LimitedPoint", limitedPoint);
			sprint.put("TaskPoint", taskPoint);
			sprint.put(
					"ReleaseID",
					"Release #"
							+ TranslateSpecialChar.HandleNullString(Long.toString(releaseId)));
			sprint.put("SprintGoal", sprintGoal);
			responseText.put("Sprint", sprint);

			JSONArray jsonStories = new JSONArray();
			Map<Long, ProjectObject> projectCache = new HashMap<>();
			for (StoryObject story : stories) {
				JSONObject jsonStory = new JSONObject();
				String projectName = resolveProjectName(story.getProjectId(), projectCache);

				jsonStory.put("Id", story.getId());
				jsonStory.put("Link", buildIssueLink(projectName, story.getId(), "Story"));
				jsonStory.put("Name", TranslateSpecialChar.translateJSONChar(story.getName()));
				jsonStory.put("Value", story.getValue());
				jsonStory.put("Importance", story.getImportance());
				jsonStory.put("Estimate", story.getEstimate());
				jsonStory.put("Status", story.getStatusString());
				jsonStory.put("Notes", TranslateSpecialChar.translateJSONChar(story.getNotes()));
				jsonStory.put("Tag", TranslateSpecialChar.translateJSONChar(Join(story.getTags(), ",")));
				jsonStory.put("HowToDemo", TranslateSpecialChar.translateJSONChar(story.getHowToDemo()));
				jsonStory.put("Release", "");
				jsonStory.put("Sprint", story.getSprintId());

				if (story.getAttachFiles().isEmpty()) {
					jsonStory.put("Attach", false);
				} else {
					jsonStory.put("Attach", true);
				}

				List<AttachFileObject> files = story.getAttachFiles();
				JSONArray jsonFiles = new JSONArray();
				for (AttachFileObject file : files) {
					JSONObject jsonFile = new JSONObject();
					jsonFile.put("IssueId", file.getIssueId());
					jsonFile.put("FileId", file.getId());
					jsonFile.put("FileName", TranslateSpecialChar.translateXMLChar(
							TranslateSpecialChar.translateJSONChar(file.getFileName())));
					jsonFile.put(
							"DownloadPath",
							"fileDownload.do?projectName="
									+ ProjectObject.get(story.getProjectId())
											.getName() + "&fileId="
									+ file.getId() + "&fileName="
									+ file.getFileName());
					jsonFiles.put(jsonFile);
				}
				jsonStory.put("AttachFileList", jsonFiles);

				jsonStories.put(jsonStory);
			}
			responseText.put("Stories", jsonStories);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return responseText.toString();
	}

	// 將 BundownChart Data 轉換成 Json 格式
	public static String translateBurndownChartDataToJson(Map<Date, Double> ideal, Map<Date, Double> real) {
		JSONObject responseText = new JSONObject();
		try {
			responseText.put("success", true);

			JSONArray array = new JSONArray();
			DateFormat formatter = new SimpleDateFormat("yyyy/MM/dd");
			Object[] idealPointArray = ideal.keySet().toArray();

			for (int i = 0; i < idealPointArray.length; i++) {
				JSONObject obj = new JSONObject();
				obj.put("Date", formatter.format(idealPointArray[i]));
				obj.put("IdealPoint", ideal.get(idealPointArray[i]));

				
				if (real.get(idealPointArray[i]) != null) {
					obj.put("RealPoint", real.get(idealPointArray[i]));
				}
				else {
					obj.put("RealPoint", "null");
				}
				if (i == 0) {
					obj.put("RealPoint", ideal.get(idealPointArray[0]));
				}

				array.put(obj);
			}
			responseText.put("Points", array);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return responseText.toString();
	}

	public static String Join(List<TagObject> tags, String delimiter) {
		StringBuilder result = new StringBuilder();
		if (!tags.isEmpty()) {
			for (TagObject tag : tags) {
				result.append(tag.getName() + delimiter);
			}
			result.delete(result.length() - delimiter.length(), result.length());
		}
		return result.toString();
	}
}
