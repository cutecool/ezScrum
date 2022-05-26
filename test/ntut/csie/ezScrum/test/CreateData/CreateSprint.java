package ntut.csie.ezScrum.test.CreateData;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.dataObject.SprintObject;

public class CreateSprint {
	private int mSprintCount = 1;
	private CreateProject mCP = null;
	private List<Long> mSprintsId;
	private List<SprintObject> mSprints;
	private List<ProjectObject> mProjects;

	public String TEST_SPRINT_GOAL = "TEST_SPRINTGOAL_";		    // Sprint Goal
	public String TEST_SPRINT_DAILY_INFO = "TEST_SPRINTDAILYINFO_";	// Sprint Notes
	public static final int SPRINT_INTERVAL = 2;					// 2 weeks
	public static final int SPRINT_MEMBER = 4;						// 2 members
	public static final int SPRINT_HOURS_CAN_COMMIT = 120;			// 120 hours
	public static final int SPRINT_FOCUS_FACTOR = 80;				// 80%
	public static final String SPRINT_DEMOPLACE = "Lab1321";		// daily scrum place

	public Date mToday = null;

	public CreateSprint(int count, CreateProject CP) {
		mSprintCount = count;
		mCP = CP;
		mSprintsId = new ArrayList<>();
		mSprints = new ArrayList<>();
		mProjects = mCP.getAllProjects();
	}

	public CreateSprint(int sprintCount, Date today, ProjectObject project) {
		mSprintCount = sprintCount;
		mSprintsId = new ArrayList<>();
		mSprints = new ArrayList<>();
		mToday = today;
		mProjects = new ArrayList<>();
		mProjects.add(project);
	}

	public CreateSprint(int sprintCount, int index, Date today, CreateProject cp) {
		mSprintCount = sprintCount;
		mSprintsId = new ArrayList<>();
		mSprints = new ArrayList<>();
		mToday = today;
		mCP = cp;
		mProjects = mCP.getAllProjects();
	}

	public int getSprintCount() {
		return mSprintCount;
	}

	public List<Long> getSprintsId() {
		return mSprintsId;	// not implemented yet
	}
	
	public List<SprintObject> getSprints() {
		return mSprints;
	}

	public void exe() {
		Calendar cal = Calendar.getInstance();

		for (int i = 0; i < mProjects.size(); i++) {
			mToday = cal.getTime();						// get Today
			ProjectObject project = mProjects.get(i);	// get Project

			for (int j = 0; j < mSprintCount; j++) {
				long index = (j + 1);
				SprintObject sprint = new SprintObject(project.getId());
				sprint.setGoal(TEST_SPRINT_GOAL + index)
				.setStartDate(getDate(mToday, j * SPRINT_INTERVAL * 7 + j))
				.setInterval(SPRINT_INTERVAL)
				.setMembers(SPRINT_MEMBER)
				.setFocusFactor(SPRINT_FOCUS_FACTOR)
				.setDemoDate(getDate(mToday, ((j + 1) * SPRINT_INTERVAL * 7 + j) - 1))
				.setEndDate(getDate(mToday, ((j + 1) * SPRINT_INTERVAL * 7 + j) - 1))
				.setDemoPlace(SPRINT_DEMOPLACE)
				.setDailyInfo(TEST_SPRINT_DAILY_INFO + index)
				.setAvailableHours(SPRINT_HOURS_CAN_COMMIT)
				.save();
				
				long sprintId = sprint.getId();
				mSprintsId.add(sprintId);
				mSprints.add(sprint);
			}
			System.out.println("  " + project.getName() + " create " + mSprintCount + " sprint success.");
		}
		System.out.println("Create " + mProjects.size() + " Sprint(s) Finish!");
	}

	private Date getDate(Date date, int duration) {
		Calendar calendarEnd = Calendar.getInstance();
		calendarEnd.setTime(date);
		calendarEnd.add(Calendar.DAY_OF_YEAR, duration);
		return calendarEnd.getTime();
	}
}
