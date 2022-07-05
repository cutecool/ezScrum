package ntut.csie.ezScrum.dao.status;

public enum UnplannedStatus {
	NEW(1, "new"),
	ASSIGNED(2, "assigned"),
	CLOSED(3, "closed"),
	UNKNOWN(0, "unknown");
	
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
		return UNKNOWN;
	}
	
	public static UnplannedStatus getStatusByName(String name) {
		for (UnplannedStatus status : values()) {
			if (name.equals(status.getName()))
				return status;
		}
		return UNKNOWN;
	}
}
