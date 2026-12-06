package com.ezscrum.project.usecase;

import com.ezscrum.common.usecase.Output;

public class CreateProjectOutput implements Output {
	private long projectId;
	
	public long getProjectId() {
		return projectId;
	}
	
	public void setProjectId(long projectId) {
		this.projectId = projectId;
	}
}
