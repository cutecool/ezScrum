package com.ezscrum.project.usecase;

import com.ezscrum.common.usecase.Input;

public class CreateProjectInput implements Input {

	private String projectName;
	private String comment;
	private String manager;
	private String attachFileSize;

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getManager() {
		return manager;
	}

	public void setManager(String manager) {
		this.manager = manager;
	}

	public String getAttachFileSize() {
		return attachFileSize;
	}

	public void setAttachFileSize(String attachFileSize) {
		this.attachFileSize = attachFileSize;
	}

}
