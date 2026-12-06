package ntut.csie.ezScrum.dao.enums;

public enum UnplannedStatus {
	NEW(1, "new"),
	ASSIGNED(2, "assigned"),
	CLOSED(3, "closed");
	
	private int index;
	private String name;
	
	UnplannedStatus(int index, String name) {
		this.index = index;
		this.name = name;
	}
	
	public int getIndex() {
		return index;
	}
	
	public String getName() {
		return name;
	}
	
	public static UnplannedStatus getStatusByIndex(int index) {
		for (UnplannedStatus status : values()) {
			if (index == status.getIndex())
				return status;
		}
		return null;
	}
	
	public static UnplannedStatus getStatusByName(String name) {
		if (name == null) {
			return null;
		}
		for (UnplannedStatus status : values()) {
			if (name.equalsIgnoreCase(status.getName()))
				return status;
		}
		return null;
	}

	public static UnplannedStatus parse(String rawStatus) {
		if (rawStatus == null) {
			return NEW;
		}
		String trimmed = rawStatus.trim();
		if (trimmed.isEmpty()) {
			return NEW;
		}
		UnplannedStatus byName = getStatusByName(trimmed);
		if (byName != null) {
			return byName;
		}
		switch (trimmed.toLowerCase()) {
			case "1":
			case "10":
			case "status_uncheck":
				return NEW;
			case "2":
			case "50":
			case "status_check":
				return ASSIGNED;
			case "3":
			case "80":
			case "90":
			case "done":
			case "resolved":
			case "status_done":
				return CLOSED;
			default:
				return NEW;
		}
	}
}
