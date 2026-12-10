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
		if (name == null) {
			return null;
		}
		for (TaskStatus status : values()) {
			if (name.equalsIgnoreCase(status.getName()))
				return status;
		}
		return null;
	}

	public static TaskStatus parse(String rawStatus) {
		if (rawStatus == null) {
			return UNCHECK;
		}
		String trimmed = rawStatus.trim();
		if (trimmed.isEmpty()) {
			return UNCHECK;
		}
		TaskStatus byName = getStatusByName(trimmed);
		if (byName != null) {
			return byName;
		}
		switch (trimmed.toLowerCase()) {
			case "1":
			case "10":
			case "uncheck":
				return UNCHECK;
			case "2":
			case "50":
			case "checkout":
				return CHECKOUT;
			case "3":
			case "80":
			case "90":
			case "done":
			case "resolved":
				return DONE;
			default:
				return UNCHECK;
		}
	}
}
