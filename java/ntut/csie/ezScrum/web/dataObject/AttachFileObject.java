package ntut.csie.ezScrum.web.dataObject;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.web.databaseEnum.AttachFileEnum;
import ntut.csie.ezScrum.web.databaseEnum.IssueType;

public class AttachFileObject {
	private long mId = -1;
	private long mIssueId = -1;
	private IssueType mIssueType;
	private String mName;
	private String mPath;
	private long mCreateTime;
	private String mContentType;

	/**
	 * @param attachFileId
	 * @param issueId : issue ID
	 * @param issueType : issue類型 Story:1, Task:2
	 * @param fileName : 檔案原始名稱
	 * @param diskfileName : 經過MD5編碼後的檔名
	 * @param path : 完整的檔案路徑
	 * @param createTime : 檔案上傳的時間 (Milliseconds)
	 */
	private AttachFileObject(AttachFileObject.Builder builder) {
		this.mId = builder.id;
		this.mName = builder.name;
		this.mPath = builder.path;
		this.mCreateTime = builder.createTime;
		this.mIssueId = builder.issueId;
		this.mIssueType = builder.issueType;
		this.mContentType = builder.contentType;
	}

	public long getId() {
		return mId;
	}

	public void setId(long attachFileId) {
		mId = attachFileId;
	}

	public long getIssueId() {
		return mIssueId;
	}

	public void setIssueId(long issueId) {
		mIssueId = issueId;
	}

	public IssueType getIssueType() {
		return mIssueType;
	}
	
	public String getIssueTypeStr() {
		return mIssueType.getName();
	}

	public void setIssueType(IssueType issueType) {
		mIssueType = issueType;
	}

	public String getName() {
		return mName;
	}

	public void setName(String fileName) {
		mName = fileName;
	}

	public String getPath() {
		return mPath;
	}

	public void setPath(String filePath) {
		mPath = filePath;
	}

	public long getCreateTime() {
		return mCreateTime;
	}
	
	public String getContentType() {
		return mContentType;
	}

	public void setCreateTime(long createTime) {
		mCreateTime = createTime;
	}
	
	public String toString() {
		return AttachFileEnum.ID + "=" + mId + "\n" +
				AttachFileEnum.NAME + "=" + mName + "\n" +
				AttachFileEnum.PATH + "=" + mPath + "\n" +
				AttachFileEnum.ISSUE_ID + "=" + mIssueId + "\n" +
				AttachFileEnum.ISSUE_TYPE + "=" + mIssueType + "\n" +
				AttachFileEnum.CREATE_TIME + "=" + mCreateTime;
	}

	public JSONObject toJSON() throws JSONException {
		JSONObject attachFileJson = new JSONObject();
		attachFileJson
			.put(AttachFileEnum.ID, mId)
			.put(AttachFileEnum.NAME, mName)
			.put(AttachFileEnum.PATH, mPath)
			.put(AttachFileEnum.ISSUE_ID, mIssueId)
			.put(AttachFileEnum.ISSUE_TYPE, mIssueType)
			.put(AttachFileEnum.CREATE_TIME, mCreateTime);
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