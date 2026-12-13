package ntut.csie.ezScrum.web.control;

import java.awt.Color;
import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.iteration.core.ScrumEnum;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.restful.mobile.support.ConvertRemainingWorkReport;
import ntut.csie.ezScrum.restful.mobile.support.IScrumReport;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.iternal.ISummaryEnum;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.mapper.SprintBacklogMapper;
import ntut.csie.jcis.core.util.ChartUtil;
import ntut.csie.jcis.resource.core.IProject;

public class RemainingWorkReport {
	public static final String UNPLANNED_TYPE = "Unplanned";
	public static final String[] REPORT_TYPES = new String[] {
			ScrumEnum.TASK_ISSUE_TYPE,
			ScrumEnum.STORY_ISSUE_TYPE,
			UNPLANNED_TYPE
	};

	private final String mNAME = ISummaryEnum.REMAININGWORK_SUMMARY_NAME;
	private final long mOneDay = 24 * 3600 * 1000;
	private ProjectObject mProject;
	private Date mChartStartDate = null;
	private Date mChartEndDate = null;
	private int mInterval = 1;
	private String mCategory;
	private Configuration mConfiguration;
	private static final String REMAININGWORK_CHART_FILE1 = "RemainingWork1.png";
	private static final String REMAININGWORK_CHART_FILE2 = "RemainingWork2.png";
	private String mChartPath = "";
	private int mAssignedQuantity;
	private int mTotalQuantity;
	private int mDoneQuantity;
	private int mNonAssignQuantity;
	private long mSprintId;
	private Map<Date, Integer> mNonAssignMap = new TreeMap<>();
	private Map<Date, Integer> mAssignedMap = new TreeMap<>();
	private Map<Date, Integer> mDoneMap = new TreeMap<>();
	private Date mToday = new Date();

	public static String normalizeCategory(String category) {
		if (category == null || category.trim().isEmpty()) {
			return ScrumEnum.TASK_ISSUE_TYPE;
		}
		String trimmed = category.trim();
		if (ScrumEnum.STORY_ISSUE_TYPE.equalsIgnoreCase(trimmed)) {
			return ScrumEnum.STORY_ISSUE_TYPE;
		}
		if (UNPLANNED_TYPE.equalsIgnoreCase(trimmed)
				|| ScrumEnum.UNPLANNEDITEM_ISSUE_TYPE.equalsIgnoreCase(trimmed)) {
			return UNPLANNED_TYPE;
		}
		return ScrumEnum.TASK_ISSUE_TYPE;
	}

	public RemainingWorkReport(ProjectObject project, IUserSession userSession, String category, long sprintid) {
		mSprintId = sprintid;
		mProject = project;
		mConfiguration = new Configuration(userSession);
		mCategory = normalizeCategory(category);
		generateByCategory();
	}

	public RemainingWorkReport(ProjectObject project, IUserSession userSession, String category, long sprintid, Date setDate) {
		mSprintId = sprintid;
		mProject = project;
		mConfiguration = new Configuration(userSession);
		mCategory = normalizeCategory(category);
		mToday = setDate;
		generateByCategory();
	}

	private void generateByCategory() {
		init(mSprintId);
		if (ScrumEnum.STORY_ISSUE_TYPE.equals(mCategory)) {
			createStoryDataBySprint();
		} else if (UNPLANNED_TYPE.equals(mCategory)) {
			createUnplannedDataBySprint();
		} else {
			createTaskDataBySprint();
		}
		drawGraph();
	}

	private void init(long sprintId) {
		mAssignedQuantity = 0;
		mTotalQuantity = 0;
		mDoneQuantity = 0;
		mNonAssignQuantity = 0;
		// 設計sprint NO.
		SprintBacklogMapper sprintBacklogMapper = (new SprintBacklogLogic(mProject, sprintId)).getSprintBacklogMapper();
		if (sprintBacklogMapper != null) {
			// 設定起始時間
			mChartStartDate = sprintBacklogMapper.getSprintStartDate();
			// 設定結束時間
			mChartEndDate = sprintBacklogMapper.getSprintEndDate();
		}
		if (mChartStartDate == null) {
			mChartStartDate = mToday;
		}
		if (mChartEndDate == null) {
			mChartEndDate = mChartStartDate;
		}
		nowExistReport();
	}

	private void createTaskDataBySprint() {
		SprintBacklogMapper sprintBacklogMapper = (new SprintBacklogLogic(mProject, mSprintId)).getSprintBacklogMapper();
		if (sprintBacklogMapper == null || mChartStartDate == null || mChartEndDate == null) {
			return;
		}
		List<TaskObject> tasks = sprintBacklogMapper.getTasksInSprint();
		Date timeStamp = new Date(mChartStartDate.getTime());
		while (timeStamp.getTime() <= mChartEndDate.getTime()) {
			// timeNode為今天日期則要傳入現在的時間或使用者設定的時間
			if ((mToday.getDate() == timeStamp.getDate()) &&
			        (Math.abs(mToday.getTime() - timeStamp.getTime()) <= mOneDay)) {
				countTaskStatusChange(tasks, mToday);
				break;
			} else {
				countTaskStatusChange(tasks, timeStamp);
			}
			timeStamp = new Date(timeStamp.getTime() + mInterval * mOneDay);
		}
	}

	private void countTaskStatusChange(List<TaskObject> tasks, Date date) {
		int doneCount = 0;
		int assignCount = 0;
		int nonCount = 0;
		if (date.getTime() != mToday.getTime()) {
			// 當日期不為當天時，要做處理
			String dateFormat = DateUtil.dateToString(date);
			date = DateUtil.stringToDate(dateFormat);			// 去除分秒格式
			date = new Date(date.getTime() + 24 * 3599999);		// 當天日期加上 23:59:59，這樣計算出來的報表才是當日所有
		}
		if (tasks != null) {
			for (TaskObject task : tasks) {
				switch (task.getStatus(date)) {
					case UNCHECK:
						nonCount++;
						break;
					case CHECKOUT:
						assignCount++;
						break;
					case DONE:
						doneCount++;
						break;
					default:
						break;
				}
			}
		}
		Date dateKey = new Date(date.getTime());
		mNonAssignMap.put(dateKey, nonCount + doneCount + assignCount);
		mDoneMap.put(dateKey, doneCount);
		mAssignedMap.put(dateKey, assignCount + doneCount);
		saveQuantity(nonCount, doneCount, assignCount);
	}
	
	private void createStoryDataBySprint() {
		if (mChartStartDate == null || mChartEndDate == null) {
			return;
		}
		SprintBacklogLogic sprintBacklogLogic = new SprintBacklogLogic(mProject, mSprintId);
		List<StoryObject> stories = sprintBacklogLogic.getStoriesSortedByIdInSprint();
		if (stories == null) {
			return;
		}
		Date timeStamp = new Date(mChartStartDate.getTime());
		while (timeStamp.getTime() <= mChartEndDate.getTime()) {
			// timeNode為今天日期則要傳入現在的時間或使用者設定的時間
			if ((mToday.getDate() == timeStamp.getDate()) &&
			        (Math.abs(mToday.getTime() - timeStamp.getTime()) <= mOneDay)) {
				countStoryStatusChange(stories, mToday);
				break;
			} else {
				countStoryStatusChange(stories, timeStamp);
			}
			timeStamp = new Date(timeStamp.getTime() + mInterval * mOneDay);
		}
	}

	private void countStoryStatusChange(List<StoryObject> stories, Date date) {
		int doneCount = 0;
		int assignCount = 0;
		int nonCount = 0;
		if (date.getTime() != mToday.getTime()) {
			// 當日期不為當天時，要做處理
			String dateFormat = DateUtil.dateToString(date);
			date = DateUtil.stringToDate(dateFormat);			// 去除分秒格式
			date = new Date(date.getTime() + 24 * 3599999);		// 當天日期加上 23:59:59，這樣計算出來的報表才是當日所有
		}
		for (StoryObject story : stories) {
			if (story.getStatus(date) == StoryObject.STATUS_DONE) {
				doneCount++;
				continue;
			}
			List<TaskObject> tasks = story.getTasksBySpecificStory();
			// skip the story that without any task
			if (tasks == null || tasks.isEmpty()) {
				nonCount++; // story count +1
				continue;
			}
			boolean assigned = false;
			for (TaskObject task : tasks) {
				if (task.getStatus(date) == TaskStatus.CHECKOUT
				        || task.getStatus(date) == TaskStatus.DONE) {
					assignCount++;
					assigned = true;
					break;
				}
			}
			if (!assigned) {
				nonCount++;
			}
		}
		Date dateKey = new Date(date.getTime());
		mNonAssignMap.put(dateKey, nonCount + doneCount + assignCount);
		mDoneMap.put(dateKey, doneCount);
		mAssignedMap.put(dateKey, assignCount + doneCount);
		saveQuantity(nonCount, doneCount, assignCount);
	}

	private void createUnplannedDataBySprint() {
		if (mChartStartDate == null || mChartEndDate == null) {
			return;
		}
		SprintObject sprint = SprintObject.get(mSprintId);
		if (sprint == null || (mProject != null && sprint.getProjectId() != mProject.getId())) {
			return;
		}
		List<UnplannedObject> unplanneds = sprint.getUnplanneds();
		Date timeStamp = new Date(mChartStartDate.getTime());
		while (timeStamp.getTime() <= mChartEndDate.getTime()) {
			// timeNode為今天日期則要傳入現在的時間或使用者設定的時間
			if ((mToday.getDate() == timeStamp.getDate()) &&
			        (Math.abs(mToday.getTime() - timeStamp.getTime()) <= mOneDay)) {
				countUnplannedStatusChange(unplanneds, mToday);
				break;
			} else {
				countUnplannedStatusChange(unplanneds, timeStamp);
			}
			timeStamp = new Date(timeStamp.getTime() + mInterval * mOneDay);
		}
	}

	private void countUnplannedStatusChange(List<UnplannedObject> unplanneds, Date date) {
		int doneCount = 0;
		int assignCount = 0;
		int nonCount = 0;
		if (date.getTime() != mToday.getTime()) {
			// 當日期不為當天時，要做處理
			String dateFormat = DateUtil.dateToString(date);
			date = DateUtil.stringToDate(dateFormat);			// 去除分秒格式
			date = new Date(date.getTime() + 24 * 3599999);		// 當天日期加上 23:59:59，這樣計算出來的報表才是當日所有
		}
		if (unplanneds != null) {
			for (UnplannedObject unplanned : unplanneds) {
				switch (unplanned.getStatus(date)) {
					case NEW:
						nonCount++;
						break;
					case ASSIGNED:
						assignCount++;
						break;
					case CLOSED:
						doneCount++;
						break;
					default:
						break;
				}
			}
		}
		Date dateKey = new Date(date.getTime());
		mNonAssignMap.put(dateKey, nonCount + doneCount + assignCount);
		mDoneMap.put(dateKey, doneCount);
		mAssignedMap.put(dateKey, assignCount + doneCount);
		saveQuantity(nonCount, doneCount, assignCount);
	}

	private void saveQuantity(int nonAssign, int done, int Assigned) {
		mDoneQuantity = done;
		mAssignedQuantity = Assigned;
		mNonAssignQuantity = nonAssign;
		mTotalQuantity = done + Assigned + nonAssign;
	}

	private String getValueAxisLabel() {
		if (ScrumEnum.STORY_ISSUE_TYPE.equals(mCategory)) {
			return "Num. of Stories";
		}
		if (UNPLANNED_TYPE.equals(mCategory)) {
			return "Num. of Unplanned Items";
		}
		return "Num. of Tasks";
	}

	private void drawGraph() {
		// 設定圖表內容
		ChartUtil chartUtil = new ChartUtil(mProject.getName()
		        + " Work Activity", mChartStartDate, mChartEndDate);
		chartUtil.setChartType(ChartUtil.AREALINECHART);
		chartUtil.addDataSet("Done", mDoneMap);
		chartUtil.addDataSet("Assigned", mAssignedMap);
		chartUtil.addDataSet("non-Assign", mNonAssignMap);
		chartUtil.setInterval(mInterval);
		chartUtil.setValueAxisLabel(getValueAxisLabel());
		Color[] colors = {Color.GREEN, Color.BLUE, Color.RED};
		chartUtil.setColor(colors);
		// 產生圖表
		String reportPath = getReportPath();
		File f = new File(reportPath);
		if (f.getParentFile() != null && !f.getParentFile().exists()) {
			f.getParentFile().mkdirs();
		}
		chartUtil.createChart(reportPath);
	}

	private String getMetadataDir() {
		String workspacePath = (mConfiguration != null && mConfiguration.getWorkspacePath() != null)
				? mConfiguration.getWorkspacePath()
				: new Configuration().getWorkspacePath();
		return workspacePath + File.separator + mProject.getName() + File.separator + IProject.METADATA;
	}

	private void nowExistReport() {
		String metadataDir = getMetadataDir();
		String chartPath1 = metadataDir
		        + File.separator + mNAME + File.separator + "Report"
		        + File.separator + REMAININGWORK_CHART_FILE1;
		String chartPath2 = metadataDir
		        + File.separator + mNAME + File.separator + "Report"
		        + File.separator + REMAININGWORK_CHART_FILE2;
		File f1 = new File(chartPath1);
		File f2 = new File(chartPath2);
		if (f1.exists() && f2.exists()) {
			mChartPath = REMAININGWORK_CHART_FILE1;
		} else if (f1.exists()) {
			f1.delete();
			mChartPath = REMAININGWORK_CHART_FILE2;
		} else if (f2.exists()) {
			f2.delete();
			mChartPath = REMAININGWORK_CHART_FILE1;
		} else mChartPath = REMAININGWORK_CHART_FILE1;
	}

	private String getReportPath() {
		// 圖片儲存的真正路徑
		// workspace/project/_metadata/RemainingWork/
		return getMetadataDir()
		        + File.separator + mNAME + File.separator + "Report"
		        + File.separator + mChartPath;
	}

	public String getRemainingWorkChartPath() {
		// web用的路徑
		return "./Workspace/" + mProject.getName() + "/"
		        + IProject.METADATA + "/" + mNAME + "/Report" + "/" + mChartPath;
	}

	public IScrumReport getScrumReport() {
		ConvertRemainingWorkReport report = new ConvertRemainingWorkReport();
		report.setChartEndDate(mChartEndDate.getTime());
		report.setChartStartDate(mChartStartDate.getTime());
		report.setInterval(mInterval);
		report.setM_AssignedMap(mAssignedMap);
		report.setM_DoneMap(mDoneMap);
		report.setM_nonAssignMap(mNonAssignMap);
		report.setProjectName(mProject.getName());
		report.setAssigned(mAssignedQuantity + "");
		report.setCategory(mCategory);
		report.setDone(mDoneQuantity + "");
		report.setTotal(mTotalQuantity + "");
		report.setNonAssign(mNonAssignQuantity + "");
		report.setSprintID(mSprintId + "");
		return report;
	}

	public int getAssignedQuantity() {
		return mAssignedQuantity;
	}

	public int getTotalQuantity() {
		return mTotalQuantity;
	}

	public int getDoneQuantity() {
		return mDoneQuantity;
	}

	public int getNonAssignQuantity() {
		return mNonAssignQuantity;
	}
}
