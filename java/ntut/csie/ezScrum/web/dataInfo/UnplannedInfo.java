package ntut.csie.ezScrum.web.dataInfo;

import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.status.UnplannedStatus;

public class UnplannedInfo {
	public long id = -1, sprintId = -1, projectId = -1;
	public long serialId, handlerId = -1, specificTime = 0;
	public String name, notes, statusString;
	public int estimate, actual;
	public UnplannedStatus status = UnplannedStatus.NEW;
	public List<Long> partnersId = new ArrayList<>();
}
