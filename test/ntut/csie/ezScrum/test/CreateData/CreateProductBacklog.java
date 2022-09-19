package ntut.csie.ezScrum.test.CreateData;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;

public class CreateProductBacklog {
	private static Log mlog = LogFactory.getLog(CreateProductBacklog.class);
	private int mStoryCount = 1;
	private CreateProject mCP = null;
	private String mTestStoryName = "TEST_STORY_";
	private String mTestStoryHowToDemo = "TEST_STORY_DEMO_";
	private String mTestStoryNotes = "TEST_STORY_NOTE_";
	private int mTestStoryValue = 50;
	private int mTestStoryImp = 100;
	private int mTestStoryEst = 2;
	private List<StoryObject> mStories = new ArrayList<>();
	private List<Long> mStoryIds = new ArrayList<>();

	// ========================== 為了可以設定 story 而新增下列屬性 ===========================
	public static final String COLUMN_TYPE_EST = "EST";
	public static final String COLUMN_TYPE_IMP = "IMP";
	private int mColumnValue = 1;
	private boolean mAutoSetStory = true;
	private String mColumnBeSet;

	public CreateProductBacklog() {
	}

	public CreateProductBacklog(int storyCount, CreateProject cp) {
		mStoryCount = storyCount;
		mCP = cp;
		mAutoSetStory = true;
	}

	public CreateProductBacklog(int storyCount, int columnValue, CreateProject CP, String columnBeSet) {
		mStoryCount = storyCount;
		mCP = CP;
		mColumnValue = columnValue;
		mAutoSetStory = false;
		mColumnBeSet = columnBeSet;
	}

	public void exe() {
		for (int i = 0; i < mCP.getAllProjects().size(); i++) {
			ProjectObject project = mCP.getAllProjects().get(i);
			
			for (int j = 0; j < mStoryCount; j++) {
				int storyNameIndex = j + 1;
				StoryObject story = new StoryObject();
				story
					.setName(mTestStoryName + storyNameIndex)
					.setNotes(mTestStoryNotes + storyNameIndex)
					.setProjectId(project.getId());
				if (mAutoSetStory) {
					story
						.setEstimate(mTestStoryEst)
						.setImportance(mTestStoryImp);
				} else {
					if (mColumnBeSet.equals(COLUMN_TYPE_EST)) {
						story
							.setEstimate(mColumnValue)
							.setImportance(mTestStoryImp);
						mlog.info("Assign Estimate Value");
					} else if (mColumnBeSet.equals(COLUMN_TYPE_IMP)) {
						story
							.setEstimate(mTestStoryEst)
							.setImportance(mColumnValue);
						mlog.info("Assign Importance Value");
					}
				}
				story
					.setValue(mTestStoryValue)
					.setHowToDemo(mTestStoryHowToDemo + storyNameIndex)
					.save();
				mStories.add(story);
				mStoryIds.add(story.getId());
			}
			mlog.info("Project " + project.getName() + " create " + mStoryCount + " Stories success.");
		}
	}

	public void createBacklogStory(ProjectObject project, int value, int importance, int estimate) {
		int index = mStoryIds.size();
		int storyNameIndex = index + 1;
		StoryObject story = new StoryObject();
		story
			.setName(mTestStoryName + storyNameIndex)
			.setNotes(mTestStoryNotes + storyNameIndex)
			.setEstimate(estimate)
			.setImportance(importance)
			.setValue(value)
			.setHowToDemo(mTestStoryHowToDemo + storyNameIndex)
			.setProjectId(project.getId())
			.save();
		mStories.add(story);
		mStoryIds.add(story.getId());
	}

	public List<StoryObject> getStories() {
		return mStories;
	}

	public List<Long> getStoryIds() {
		return mStoryIds;
	}
}
