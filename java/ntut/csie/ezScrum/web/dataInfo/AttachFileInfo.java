package ntut.csie.ezScrum.web.dataInfo;

import ntut.csie.ezScrum.dao.enums.IssueType;

public class AttachFileInfo {
	public long projectId = -1;
	public long issueId = -1;
	public String path = "";
	public String name = "";
	public String projectName = "";
	public String entryPoint = "";
	public IssueType issueType = IssueType.UNKNOWN;
	public String contentType = "";
}
