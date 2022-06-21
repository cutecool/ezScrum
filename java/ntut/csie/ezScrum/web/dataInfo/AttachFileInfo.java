package ntut.csie.ezScrum.web.dataInfo;

import ntut.csie.ezScrum.web.databaseEnum.IssueType;

public class AttachFileInfo {
	public long issueId = -1;
	public String path = "";
	public String name = "";
	public String projectName = "";
	public String entryPoint = "";
	public IssueType issueType = IssueType.UNKNOWN;
	public String contentType = "";
}
