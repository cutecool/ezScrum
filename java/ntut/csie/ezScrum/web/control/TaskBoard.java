package ntut.csie.ezScrum.web.control;

import java.awt.BasicStroke;
import java.awt.Color;
import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.core.ITSEnum;
import ntut.csie.ezScrum.iteration.core.ScrumEnum;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.mapper.SprintBacklogMapper;
import ntut.csie.ezScrum.web.support.Translation;
import ntut.csie.jcis.core.util.ChartUtil;
import ntut.csie.jcis.core.util.DateUtil;
import ntut.csie.jcis.resource.core.IProject;

public class TaskBoard {
	
	private static Logger logger = LoggerFactory.getLogger(TaskBoard.class);
	
	private static final String STORY_CHART_FILE = "StoryBurnDown.png";
	private static final String TASK_CHART_FILE = "TaskBurnDown.png";
	private static final String NAME = "TaskBoard";

	private SprintBacklogMapper mSprintBacklogMapper;
	private SprintBacklogLogic mSprintBacklogLogic;
	private List<StoryObject> mStories;
	private Map<StoryObject, List<TaskObject>> storyTaskMap;
	
	private List<StoryObject> mDroppedStories;
	private Map<StoryObject, List<TaskObject>> dropStoryTaskMap;
	
	private Map<Date, Double> mDateToStoryIdealPoint;
	private Map<Date, Double> mDateToStoryPoint;
	private Map<Date, Double> mDateToTaskIdealPoint;
	private Map<Date, Double> mDateToTaskRealPoint;
	private Date mCurrentDate = new Date();
	private Date mGeneratedTime = new Date();
	private static final long mOneDay = ScrumEnum.DAY_MILLISECOND;

	public TaskBoard(SprintBacklogLogic sprintBacklogLogic, SprintBacklogMapper sprintBacklogMapper) {
		mSprintBacklogLogic = sprintBacklogLogic;
		mSprintBacklogMapper = sprintBacklogMapper;
		init();
	}

	// ======================= for unit test ===========================
	public Map<Date, Double> getStoryRealPointMap() {
		return mDateToStoryPoint;
	}

	public Map<Date, Double> getTaskRealPointMap() {
		return mDateToTaskRealPoint;
	}

	public Map<Date, Double> getStoryIdealPointMap() {
		return mDateToStoryIdealPoint;
	}

	public Map<Date, Double> getTaskIdealPointMap() {
		return mDateToTaskIdealPoint;
	}
	
	private Map<StoryObject, List<TaskObject>> getStoryTaskMap(List<StoryObject> stories) {
		Map<StoryObject, List<TaskObject>> map = new HashMap<>();
		if (stories != null) {
			stories.forEach(story -> {
				List<TaskObject> tasks = story.getTasksBySpecificStory();
				map.put(story, tasks);
			});
		}
		return map;
	}

	private void init() {
		mDateToStoryIdealPoint = new LinkedHashMap<>();	// Story的理想線
		mDateToTaskIdealPoint = new LinkedHashMap<>();	// Task的理想線
		mDateToStoryPoint = new LinkedHashMap<>();		// Story的真實線
		mDateToTaskRealPoint = new LinkedHashMap<>();	// Task的真實線
		mStories = new java.util.ArrayList<>();
		storyTaskMap = new HashMap<>();
		mDroppedStories = new java.util.ArrayList<>();
		dropStoryTaskMap = new HashMap<>();

		if (mSprintBacklogMapper == null) {
			return;
		}
		SprintObject currentSprint = mSprintBacklogMapper.getSprint();
		if (currentSprint == null) {
			currentSprint = mSprintBacklogMapper.getCurrentSprint();
		}
		if (currentSprint == null) {
			return;
		}
		// 取得目前最新的Story與Task狀態
		mStories = currentSprint.getStories();
		storyTaskMap = getStoryTaskMap(mStories);

		// Sprint的起始與結束日期資訊
		Date sprintStartWorkDate = currentSprint.getSprintStartWorkDate();
		Date sprintEndWorkDate = currentSprint.getSprintEndWorkDate();
		Date sprintEndDate = currentSprint.getEndDate();

		if (sprintStartWorkDate == null || sprintEndWorkDate == null || sprintEndDate == null) {
			return;
		}

		Calendar cal = Calendar.getInstance();
		cal.setTime(sprintStartWorkDate);

		double[] initPoint = getPointByDate(sprintStartWorkDate);	// 第一天Story與Task的點數
		int dayOfSprint = mSprintBacklogLogic.getSprintWorkDays();	// 扣除假日後，Sprint的總天數W
		long today = mCurrentDate.getTime();						// 今天的日期，如果今天已經在EndDate之後，那就設為EndDate
		int sprintDayCount = 0;										// Sprint中第幾天的Counter

		if (mCurrentDate.after(sprintEndDate)) {
			// end date 為當日的 00:00:00 ，所以還要加入OneDay，這樣時間才會是 00:00:00 - 23:59:59
			today = sprintEndDate.getTime() + mOneDay;
		}

		// 每一天的理想與真實點數
		Date indexDate = cal.getTime();
		while (indexDate.before(sprintEndWorkDate)) {
			// 扣除假日
			if (!DateUtil.isHoliday(indexDate)) {
				// 記錄Story與Task理想線的點數
				// 理想線直線方程式 y = - (起始點數 / 總天數) * 第幾天 + 起始點數
				double idealStoryPoint = (dayOfSprint > 1)
						? (((-initPoint[0]) / (dayOfSprint - 1)) * sprintDayCount) + initPoint[0]
						: initPoint[0];
				double idealTaskPoint = (dayOfSprint > 1)
						? (((-initPoint[1]) / (dayOfSprint - 1)) * sprintDayCount) + initPoint[1]
						: initPoint[1];
				mDateToStoryIdealPoint.put(indexDate, idealStoryPoint);
				mDateToTaskIdealPoint.put(indexDate, idealTaskPoint);

				// 記錄Story與Task實際線的點數
				// 只取出今天以前的資料
				if (cal.getTimeInMillis() < today) {
					double point[] = getPointByDate(indexDate);
					mDateToStoryPoint.put(indexDate, point[0]);
					mDateToTaskRealPoint.put(indexDate, point[1]);
				} else {
					mDateToStoryPoint.put(indexDate, null);
					mDateToTaskRealPoint.put(indexDate, null);
				}
				sprintDayCount++;
			}
			cal.add(Calendar.DATE, 1);
			indexDate = cal.getTime();
		}
	}

	private double getStoryPoint(Date date, StoryObject story) throws Exception {
		double point = 0;
		// 確認這個Story在那個時間是否存在
		if (story.getSprintId() == mSprintBacklogMapper.getSprintId()) {
			point = story.getEstimate();
		} else {
			// 表示這個Story在當時不存在於這個Sprint裡面
			throw new Exception("this story isn't at this sprint");
		}
		return point;
	}

	private double getTaskPoint(Date date, TaskObject task) {
		double point = 0;

		try {
			point = task.getRemains(date);
		} catch (Exception e) {
			try {
				// 表示這個Task沒有REMAINS，那麼就取得ESTIMATION
				point = task.getEstimate();
			} catch (Exception e1) {
				// 如果還是沒有，那就回傳 0
				return 0;
			}
		}
		return point;
	}

	private double[] getPointByDate(Date date) {
		double[] point = {0, 0};

		/************************************************************
		 * 依照Type取出當天的Story或者是Task來進行計算
		 *************************************************************/
		// 因為輸入的日期為當日的0:0:0,但在23:59:59之前也算當日，所以必需多加一日做為當天的計算
		Date dueDate = new Date(date.getTime() + mOneDay);
		// 尋訪現有的所有Story
		for (StoryObject story : mStories) {
			// 已經closed的Story就不用算他的點數啦，連Task都省掉了
			if (story.getStatus(dueDate) == StoryObject.STATUS_DONE) {
				continue;
			}

			try {
				/***************
				 * 計算Story點數
				 ***************/
				point[0] += story.getEstimate();

				/***************
				 * 計算Task點數
				 ***************/
				// 取得這個Story底下的Task點數
				List<TaskObject> tasks = storyTaskMap.get(story);
				for (TaskObject task : tasks) {
					if(task.getStatus(dueDate) == TaskStatus.DONE) {
						continue;
					}
					point[1] += getTaskPoint(dueDate, task);
				}
			} catch (Exception e) {
				logger.error("ex: {}", e.getMessage(), e);
				// 如果會有Exception表示此時間Story不在此Sprint中，所以getTagValue回傳null乘parseDouble產生exception
				continue;
			}
		}

		// 尋訪現有的所有Droped Story
		for (StoryObject story : mDroppedStories) {
			// 已經closed的Story就不用算他的點數啦，連Task都省掉了
			if (story.getStatus(dueDate) == StoryObject.STATUS_DONE) {
				continue;
			}
			try {
				/***************
				 * 計算Story點數
				 ***************/
				point[0] += getStoryPoint(dueDate, story);

				/***************
				 * 計算Task點數
				 ***************/
				// 取得這個Story底下的Task點數
				List<TaskObject> tasks = dropStoryTaskMap.get(story);
				for (TaskObject task : tasks) {
					// 已經closed的task就不用算他的點數啦
					if (task.getStatus(dueDate) == TaskStatus.DONE) {
						continue;
					}
					point[1] += getTaskPoint(dueDate, task);
				}
			} catch (Exception e) {
				continue;
			}
		}
		return point;
	}

	public String getSprintGoal() {
		return mSprintBacklogMapper.getSprintGoal();
	}

	public long getSprintId() {
		return mSprintBacklogMapper.getSprintId();
	}

	public String getStoryPoint() {
		SprintObject sprint = mSprintBacklogMapper.getSprint();
		if(sprint == null){
			return "0.0 / 0.0";
		}
		return sprint.getStoryUnclosedPoints() + " / " + sprint.getTotalStoryPoints();
	}

	public String getTaskPoint() {
		SprintObject sprint = mSprintBacklogMapper.getSprint();
		if(sprint == null){
			return "0 / 0";
		}
		return Translation.formatPoint(sprint.getTaskRemainsPoints()) + " / " + Translation.formatPoint(sprint.getTotalTaskPoints());
	}

	public String getInitialStoryPoint() {
		SprintObject sprint = mSprintBacklogMapper.getSprint();
		if(sprint == null){
			return "0.0 / 0.0";
		}
		return (getPointByDate(mSprintBacklogMapper.getSprintStartDate())[0]) + " / " + sprint.getLimitedPoint();
	}

	public String getInitialTaskPoint() {
		return Translation.formatPoint(getPointByDate(mSprintBacklogMapper.getSprintStartDate())[1]) + " / -";
	}

	public List<StoryObject> getStories() {
		return mStories;
	}

	public void setStories(List<StoryObject> stories) {
		mStories = stories;
	}

	public String getStoryChartLink() {
		ProjectObject project = mSprintBacklogMapper.getProject();
		// workspace/project/_metadata/TaskBoard/ChartLink
		String chartPath = "./Workspace/" + project.getName() + "/"
		        + IProject.METADATA + "/" + NAME + File.separator + "Sprint"
		        + getSprintId() + File.separator + STORY_CHART_FILE;

		// 繪圖
		drawGraph(ScrumEnum.STORY_ISSUE_TYPE, chartPath, "Story Points");

		return "./Workspace/" + project.getName() + "/"
		        + IProject.METADATA + "/" + NAME + "/Sprint"
		        + getSprintId() + "/" + STORY_CHART_FILE;
	}

	public String getTaskChartLink() {
		ProjectObject project = mSprintBacklogMapper.getProject();
		// workspace/project/_metadata/TaskBoard/Sprint1/ChartLink
		String chartPath = "./Workspace/" + project.getName() + "/"
		        + IProject.METADATA + "/" + NAME + File.separator + "Sprint"
		        + getSprintId() + File.separator + TASK_CHART_FILE;

		// 繪圖
		drawGraph(ScrumEnum.TASK_ISSUE_TYPE, chartPath, "Remaining Hours");

		return "./Workspace/" + project.getName() + "/"
		        + IProject.METADATA + "/" + NAME + "/Sprint"
		        + getSprintId() + "/" + TASK_CHART_FILE;
	}

	private synchronized void drawGraph(String type, String chartPath, String Y_axis_value) {
		// 設定圖表內容
		ChartUtil chartUtil = new ChartUtil((type
		        .equals(ScrumEnum.TASK_ISSUE_TYPE) ? "Tasks" : "Stories")
		        + " Burndown Chart in Sprint #" + getSprintId(),
		        mSprintBacklogMapper.getSprintStartDate(), new Date(mSprintBacklogMapper.getSprintEndDate().getTime() + 24 * 3600 * 1000));

		chartUtil.setChartType(ChartUtil.LINECHART);

		// 要新增的data set
		if (type.equals(ScrumEnum.TASK_ISSUE_TYPE)) {
			chartUtil.addDataSet("current", mDateToTaskRealPoint);
			chartUtil.addDataSet("ideal", mDateToTaskIdealPoint);
		} else {
			chartUtil.addDataSet("current", mDateToStoryPoint);
			chartUtil.addDataSet("ideal", mDateToStoryIdealPoint);
		}
		chartUtil.setInterval(1);
		chartUtil.setValueAxisLabel(Y_axis_value);
		// 依照輸入的順序來呈現顏色
		Color[] colors = {Color.RED, Color.GRAY};
		chartUtil.setColor(colors);

		float[] dashes = {8f};
		BasicStroke[] strokes = {
		        new BasicStroke(1.5f),
		        new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 16f, dashes, 0.f)};
		chartUtil.setStrokes(strokes);

		// 產生圖表
		chartUtil.createChart(chartPath);
	}

	public Map<Integer, String> getResolutionMap() {
		Map<Integer, String> map = new LinkedHashMap<>();
		map.put(ITSEnum.FIXED_RESOLUTION, ITSEnum.S_FIXED_RESOLUTION);
		map.put(ITSEnum.UNABLE_TO_REPRODUCE_RESOLUTION, ITSEnum.S_UNABLE_TO_REPRODUCE_RESOLUTION);
		map.put(ITSEnum.NOT_FIXABLE_RESOLUTION, ITSEnum.S_NOT_FIXABLE_RESOLUTION);
		map.put(ITSEnum.DUPLICATE_RESOLUTION, ITSEnum.S_DUPLICATE_RESOLUTION);
		map.put(ITSEnum.WONT_FIX_RESOLUTION, ITSEnum.S_WONT_FIX_RESOLUTION);
		return map;
	}

	public String getGeneratedTime() {
		return DateUtil.format(mGeneratedTime, DateUtil._16DIGIT_DATE_TIME);
	}
}
