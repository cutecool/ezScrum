package ntut.csie.ezScrum.web.dataObject;

import java.io.File;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.web.databaseEnum.AttachFileConsts;
import ntut.csie.ezScrum.web.databaseEnum.IssueType;

public class AttachFileObject {
	private long id;
	private long projectId;
	private long issueId;
	private IssueType issueType;
	private String fileName;
	private String diskFile;
	private long fileSize;
	private String contentType;
	private File content;
	private long createTime;

	/**
	 * @param attachFileId
	 * @param issueId : issue ID
	 * @param issueType : issue類型 Story:1, Task:2
	 * @param fileName : 檔案原始名稱
	 * @param diskfileName : 經過MD5編碼後的檔名
	 * @param diskFile : 完整的檔案路徑
	 * @param createTime : 檔案上傳的時間 (Milliseconds)
	 */
	private AttachFileObject(AttachFileObject.Builder builder) {
		this.id = builder.id;
		this.fileName = builder.name;
		this.diskFile = builder.path;
		this.createTime = builder.createTime;
		this.issueId = builder.issueId;
		this.issueType = builder.issueType;
		this.contentType = builder.contentType;
	}
	
	public AttachFileObject() {
		
	}

	public long getId() {
		return id;
	}

	public AttachFileObject setId(long attachFileId) {
		this.id = attachFileId;
		return this;
	}
	
	public long getProjectId() {
		return projectId;
	}

	public AttachFileObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}

	public long getIssueId() {
		return issueId;
	}

	public AttachFileObject setIssueId(long issueId) {
		this.issueId = issueId;
		return this;
	}

	public IssueType getIssueType() {
		return issueType;
	}
	
	public AttachFileObject setIssueType(IssueType issueType) {
		this.issueType = issueType;
		return this;
	}

	public String getFileName() {
		return fileName;
	}

	public AttachFileObject setFileName(String fileName) {
		this.fileName = fileName;
		return this;
	}

	public String getDiskFile() {
		return diskFile;
	}

	public AttachFileObject setDiskFile(String diskFile) {
		this.diskFile = diskFile;
		return this;
	}
	
	public long getFileSize() {
		return fileSize;
	}

	public AttachFileObject setFileSize(long fileSize) {
		this.fileSize = fileSize;
		return this;
	}

	public String getContentType() {
		return contentType;
	}
	
	public AttachFileObject setContentType(String contentType) {
		this.contentType = contentType;
		return this;
	}
	
	public File getContent() {
		return content;
	}
	
	public AttachFileObject setContent(File content) {
		this.content = content;
		return this;
	}

	public AttachFileObject setCreateTime(long createTime) {
		this.createTime = createTime;
		return this;
	}
	
	public long getCreateTime() {
		return createTime;
	}
	
	public String toString() {
		return AttachFileConsts.ID + "=" + id + "\n" +
				AttachFileConsts.FILE_NAME + "=" + fileName + "\n" +
				AttachFileConsts.ISSUE_ID + "=" + issueId + "\n" +
				AttachFileConsts.ISSUE_TYPE + "=" + issueType + "\n" +
				AttachFileConsts.CREATE_TIME + "=" + createTime;
	}

	public JSONObject toJSON() throws JSONException {
		JSONObject attachFileJson = new JSONObject();
		attachFileJson
			.put(AttachFileConsts.ID, id)
			.put(AttachFileConsts.FILE_NAME, fileName)
			.put(AttachFileConsts.ISSUE_ID, issueId)
			.put(AttachFileConsts.ISSUE_TYPE, issueType)
			.put(AttachFileConsts.CREATE_TIME, createTime);
		return attachFileJson;
	}

	public static class Builder {
		private long id = -1;
		private long issueId = -1;
		private IssueType issueType;
		private String name;
		private String path;
		private String contentType;
		private long createTime;
		
		public AttachFileObject build() {
			return new AttachFileObject(this);
		}

		public Builder setAttachFileId(long attachFileId) {
			this.id = attachFileId;
			return this;
		}

		public Builder setIssueId(long issueId) {
			this.issueId = issueId;
			return this;
		}
		
		public Builder setIssueType(IssueType issueType) {
			this.issueType = issueType;
			return this;
		}
		
		public Builder setName(String fileName) {
			this.name = fileName;
			return this;
		}
		
		public Builder setPath(String filePath) {
			this.path = filePath;
			return this;
		}
		
		public Builder setContentType(String contentType) {
			this.contentType = contentType;
			return this;
		}
		
		public Builder setCreateTime(long createTime) {
			this.createTime = createTime;
			return this;
		}
	}
}