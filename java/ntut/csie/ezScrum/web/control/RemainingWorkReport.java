package ntut.csie.ezScrum.web.control;

import java.awt.Color;
import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.core.IIssue;
import ntut.csie.ezScrum.issue.core.ITSEnum;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.IITSService;
import ntut.csie.ezScrum.issue.sql.service.core.ITSServiceFactory;
import ntut.csie.ezScrum.iteration.core.ScrumEnum;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.restful.mobile.support.ConvertRemainingWorkReport;
import ntut.csie.ezScrum.restful.mobile.support.IScrumReport;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.helper.SprintPlanHelper;
import ntut.csie.ezScrum.web.iternal.ISummaryEnum;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.mapper.SprintBacklogMapper;
import ntut.csie.jcis.core.util.ChartUtil;
import ntut.csie.jcis.resource.core.IProject;

public class RemainingWorkReport {
	private final String mNAME = ISummaryEnum.REMAININGWORK_SUMMARY_NAME;
	private final long mOneDay = 24 * 3600 * 1000;
	private ProjectObject mProject;
	private Date mChartStartDate = null;
	private Date mChartEndDate = null;
	private int mInterval = 1;
	private IITSService mIITS;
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

	public RemainingWorkReport(ProjectObject project, IUserSession userSession, String category, long sprintid) {
		mSprintId = sprintid;
		mProject = project;
		mConfiguration = new Configuration(userSession);
		mCategory = category;
		// 如果category==task或story,就依sprint來取資料,若是其他則show出所有的資料
		if (mCategory.equals(ScrumEnum.TASK_ISSUE_TYPE)) {
			init(mSprintId);
			createTaskDataBySprint();
		} else if (mCategory.equals(ScrumEnum.STORY_ISSUE_TYPE)) {
			init(mSprintId);
			createStoryDataBySprint();
		} else {
			init();
			createIssueData();
		}
		drawGraph();
	}

	public RemainingWorkReport(ProjectObject project, IUserSession userSession, String category, long sprintid, Date setDate) {
		mSprintId = sprintid;
		mProject = project;
		mConfiguration = new Configuration(userSession);
		mCategory = category;
		mToday = setDate;
		// 如果category==task或story,就依sprint來取資料,若是其他則show出所有的資料
		if (mCategory.equals(ScrumEnum.TASK_ISSUE_TYPE)) {
			init(mSprintId);
			createTaskDataBySprint();
		} else if (mCategory.equals(ScrumEnum.STORY_ISSUE_TYPE)) {
			init(mSprintId);
			createStoryDataBySprint();
		} else {
			init();
			createIssueData();
		}
		drawGraph();
	}

	private void init() {
		mAssignedQuantity = 0;
		mTotalQuantity = 0;
		mDoneQuantity = 0;
		mNonAssignQuantity = 0;
		SprintPlanHelper spHelper = new SprintPlanHelper(mProject);
		// 設計sprint NO.
		// 設計起始時間
		mChartStartDate = spHelper.getProjectStartDate();
		// 設計結束時間
		mChartEndDate = spHelper.getProjectEndDate();
		nowExistReport();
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
		boolean flag = false;
		for (StoryObject story : stories) {
			List<TaskObject> tasks = story.getTasksBySpecificStory();
			// skip the story that without any task
			if (tasks == null) {
				nonCount++; // story count +1
				continue;
			}
			for (TaskObject task : tasks) {
				if (story.getStatus(date) == StoryObject.STATUS_DONE) {
					doneCount++;
					flag = true;
					break;
				} else if (task.getStatus(date) == TaskStatus.CHECKOUT
				        || task.getStatus(date) == TaskStatus.DONE) {
					assignCount++;
					flag = true;
					break;
				}
			}
			if (!flag) nonCount++;
			flag = false;
		}
		Date dateKey = new Date(date.getTime());
		mNonAssignMap.put(dateKey, nonCount + doneCount + assignCount);
		mDoneMap.put(dateKey, doneCount);
		mAssignedMap.put(dateKey, assignCount + doneCount);
		saveQuantity(nonCount, doneCount, assignCount);
	}
	
	private void createIssueData() {
		if (mChartStartDate == null) {
			return;
		}
		List<IIssue> tempIssues = new ArrayList<>();
		try {
			mIITS = ITSServiceFactory.getInstance().getService(
			        ITSEnum.MANTIS_SERVICE_ID, mConfiguration);
			mIITS.openConnect();
			IIssue[] issues = mIITS.getIssues(mProject.getName());
			mIITS.closeConnect();
			if (issues != null) {
				for (IIssue issue : issues) {
					if (mCategory.equals(issue.getCategory())) {
						tempIssues.add(issue);
					}
				}
			}
		} catch (Exception e) {
			// Legacy Mantis ITS may not be available in v1.8.0; render empty series cleanly
		}
		Date timeStamp = new Date(mChartStartDate.getTime());
		while (timeStamp.getTime() <= mToday.getTime()) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
			String dateString = format.format(timeStamp);
			Date date;
			try {
				date = format.parse(dateString);
				countIssueStatusChange(tempIssues, date);
			} catch (ParseException e) {
				e.printStackTrace();
			}
			timeStamp = new Date(timeStamp.getTime() + mInterval * mOneDay);
		}
	}
	
	private void countIssueStatusChange(List<IIssue> issues, Date date) {
		int doneCount = 0;
		int assignCount = 0;
		int nonCount = 0;
		if (date.getTime() != mToday.getTime()) {
			// 當日期不為當天時，要做處理
			String dateFormat = DateUtil.dateToString(date);
			date = DateUtil.stringToDate(dateFormat);			// 去除分秒格式
			date = new Date(date.getTime() + 24 * 3599999);		// 當天日期加上 23:59:59，這樣計算出來的報表才是當日所有
		}
		if (issues != null) {
			for (IIssue issue : issues) {
				switch (issue.getDateStatus(date)) {
					case ITSEnum.NEW_STATUS:
						nonCount++;
						break;
					case ITSEnum.ASSIGNED_STATUS:
						assignCount++;
						break;
					case ITSEnum.CLOSED_STATUS:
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

	private void drawGraph() {
		// 設定圖表內容
		ChartUtil chartUtil = new ChartUtil(mProject.getName()
		        + " Work Activity", mChartStartDate, mChartEndDate);
		chartUtil.setChartType(ChartUtil.AREALINECHART);
		chartUtil.addDataSet("Done", mDoneMap);
		chartUtil.addDataSet("Assigned", mAssignedMap);
		chartUtil.addDataSet("non-Assign", mNonAssignMap);
		chartUtil.setInterval(mInterval);
		chartUtil.setValueAxisLabel("Num. of Tasks ");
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
