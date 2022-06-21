package ntut.csie.ezScrum.web.databaseEnum;

public enum IssueType {
	
	TASK(1, "Task"),
	UNPLANNED(2, "Unplanned"),
	STORY(3, "Story"),
	RETROSPECTIVE(4, "Retrospective"),
	UNKNOWN(0, "Unknown");
	
	private int index;
	private String name;
	
	IssueType(int index, String name) {
		this.index = index;
		this.name = name;
	}
	
	public int getIndex() {
		return index;
	}
	
	public String getName() {
		return name;
	}
	
	public static IssueType getTypeByIndex(int index) {
		for (IssueType type : values()) {
			if (type.getIndex() == index)
				return type;
		}
		return UNKNOWN;
	}
	
	public static IssueType getTypeByName(String name) {
		for (IssueType type : values()) {
			if (type.getName().equals(name))
				return type;
		}
		return UNKNOWN;
	}
}
