package ntut.csie.ezScrum.dao.enums;

public enum HistoryType {

	NAME(1, "Name"),
	ESTIMATION(2, "Estimation"),
	REMAINS(3, "Remains"),
	ACTUAL(4, "Actual Hour"),
	IMPORTANCE(5, "Importance"),
	VALUE(6, "Value"),
	ATTACH_FILE(7, "Add Attach File: "),
	
	HANDLER(9, "Change Handler to "),
	SPECIFIC_TIME(10, "Specific Time"),
	NOTE(11, "Note"),
	HOWTODEMO(12, "How To Demo"),
	PARTNERS(13, "Partners"),
	
	SPRINTID(14, "Change Sprint to #"),
	STATUS(15, "Status"),
	
	ADD_TASK(20, "Add Task #"),
	DROP_TASK(25, "Drop Task #"),
	
	APPEND_TO_STORY(30, "Append to Story #"),
	APPEND_TO_SPRINT(31, "Append to Sprint #"),
	
	REMOVE_FROM_STORY(40, "Remove from Story #"),
	REMOVE_FROM_SPRINT(41, "Remove from Sprint #"),
	
	CREATE_STORY(50, "Create Story #"),
	CREATE_TASK(51, "Create Task #"),
	CREATE_UNPLANNED(52, "Create Unplanned #"),
	CREATE_RETROSPECTIVE(53, "Create Retrospective #"),
	
	RELEASE(60, "Release"),
	RESOLUTION(61, "Resolution"),
	
	UNKNOWN(-1, "Unknown"),
	;
	
	private int index;
	private String desc;
	
	private HistoryType(int index, String desc) {
		this.index = index;
		this.desc = desc;
	}
	
	public int getIndex() {
		return index;
	}
	
	public String getDescription() {
		return desc;
	}
	
	public static HistoryType getTypeByIndex(int index) {
		for (HistoryType type : values()) {
			if (type.getIndex() == index)
				return type;
		}
		return UNKNOWN;
	}
}
