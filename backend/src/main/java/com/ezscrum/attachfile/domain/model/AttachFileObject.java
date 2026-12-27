package com.ezscrum.attachfile.domain.model;

import java.io.File;

import com.ezscrum.shared.domain.enums.IssueType;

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

    public AttachFileObject() {
    }

    private AttachFileObject(Builder builder) {
        this.id = builder.id;
        this.issueId = builder.issueId;
        this.issueType = builder.issueType;
        this.fileName = builder.fileName;
        this.diskFile = builder.filePath;
        this.contentType = builder.contentType;
        this.createTime = builder.createTime;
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

    public long getCreateTime() {
        return createTime;
    }

    public AttachFileObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public static class Builder {
        private long id;
        private long issueId;
        private IssueType issueType;
        private String fileName;
        private String filePath;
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
            this.fileName = fileName;
            return this;
        }

        public Builder setPath(String filePath) {
            this.filePath = filePath;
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
