package ntut.csie.ezScrum.dao.enums;

public enum TaskStatus {
	UNCHECK(1, "new"),
	CHECKOUT(2, "assigned"),
	DONE(3, "closed");
	
	private int index;
	private String name;
	
	TaskStatus(int index, String name) {
		this.index = index;
		this.name = name;
	}
	
	public int getIndex() {
		return index;
	}
	
	public String getName() {
		return name;
	}
	
	public static TaskStatus getStatusByIndex(int index) {
		for (TaskStatus status : values()) {
			if (index == status.getIndex())
				return status;
		}
		return null;
	}
	
	public static TaskStatus getStatusByName(String name) {
		for (TaskStatus status : values()) {
			if (name.equals(status.getName()))
				return status;
		}
		return null;
	}
}
