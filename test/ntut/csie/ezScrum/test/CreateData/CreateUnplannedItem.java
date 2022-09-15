package ntut.csie.ezScrum.test.CreateData;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.po.ProjectObject;
import ntut.csie.ezScrum.dao.po.UnplannedObject;

public class CreateUnplannedItem {
	private int mProjectCount;
	private int mSprintCount;
	private int mUnplannedCount = 1;
	private CreateProject mCP;
	private CreateSprint mCS;
	private List<Long> mUnplannedItemsId = new ArrayList<>();
	private List<UnplannedObject> mUnplannedItems = new ArrayList<>();
	private String TEST_NAME = "TEST_UNPLANNED_";
	private String TEST_NOTE = "TEST_UNPLANNED_NOTES_";
	private int TEST_EST = 2;
	private long TEST_HANDLER = -1;
	private List<Long> TEST_PARTNER = new ArrayList<>();
	private long mSpecificTime = System.currentTimeMillis();

	public CreateUnplannedItem(int count, CreateProject CP, CreateSprint CS) {
		mCP = CP;
		mCS = CS;
		mUnplannedCount = count;
		mProjectCount = mCP.getAllProjects().size();
		mSprintCount = mCS.getSprintCount();
	}

	public int getCount() {
		return mUnplannedCount;
	}

	public List<Long> getUnplannedsId() {
		return mUnplannedItemsId;
	}

	public List<UnplannedObject> getUnplanneds() {
		return mUnplannedItems;
	}

	public void exe() {
		for (int i = 0; i < mProjectCount; i++) {
			ProjectObject project = mCP.getAllProjects().get(i);
			long projectId = project.getId();
			for (int sprintIndex = 0; sprintIndex < mSprintCount; sprintIndex++) {
				long sprintId = sprintIndex + 1;
				for (int unplannedIndex = 0; unplannedIndex < mUnplannedCount; unplannedIndex++) {
					int unplannedPositionInSprints = 1 + unplannedIndex +
							mUnplannedCount * sprintIndex;
					String name = TEST_NAME + unplannedPositionInSprints;
					String notes = TEST_NOTE + unplannedPositionInSprints;
					
					UnplannedObject unplanned = new UnplannedObject();
					unplanned.setName(name).setNotes(notes).setEstimation(TEST_EST)
					.setActual(0).setHandlerId(TEST_HANDLER).setPartnersId(TEST_PARTNER)
					.setSprintObjectId(sprintId).setProjectObjectId(projectId)
					.setCreateTime(mSpecificTime).save();
					
					mUnplannedItems.add(unplanned);
					mUnplannedItemsId.add(unplanned.getObjectId());
				}
				System.out.println("   專案:" + project.getName() + " 的sprintID:" + sprintId + " 創建" + mUnplannedCount + "個unplanned item(s) 成功.");
			}
		}
		System.out.println("Create " + String.valueOf(mProjectCount) + " project(s) " + String.valueOf(mSprintCount) + " sprint(s)" + String.valueOf(mUnplannedCount) + " UnplannedItem Finish!");
	}

}
