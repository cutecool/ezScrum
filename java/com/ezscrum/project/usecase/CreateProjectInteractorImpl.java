package com.ezscrum.project.usecase;

import java.util.Optional;

import com.ezscrum.common.usecase.exception.InvalidInputException;
import com.google.appengine.repackaged.com.google.common.base.Strings;

import ntut.csie.ezScrum.dao.ProjectDao;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.ProjectObject;

public class CreateProjectInteractorImpl implements CreateProjectInteractor {
	
	private static final long DEFAULT_ATTACHFILE_SIZE = 2L;
	private final ProjectDao projectDao;
	
	
	public CreateProjectInteractorImpl(ProjectDao projectDao) {
		this.projectDao = projectDao;
	}

	@Override
	public void execute(CreateProjectInput input, CreateProjectOutput output) throws CreateProjectException {
		try {
			validateInput(input);
			ProjectObject projectObj = genProjectObject(input);
			long pid = projectDao.create(projectObj);
			output.setProjectId(pid);
		} catch (InvalidInputException | DaoCheckException ex) {
			ex.printStackTrace();
			throw new CreateProjectException(ex);
		}
	}
	
	private void validateInput(CreateProjectInput input) throws InvalidInputException {
		if (Strings.isNullOrEmpty(input.getProjectName()))
			throw new InvalidInputException("Project name is required.");
		
		if (input.getAttachFileSize() != null) {
			try {
				Long.parseLong(input.getAttachFileSize());
			} catch (NumberFormatException e) {
				throw new InvalidInputException("Attach file size is invalid.");
			}
		}
	}
	
	private ProjectObject genProjectObject(CreateProjectInput input) {
		ProjectObject project = new ProjectObject();
		
		project.setName(input.getProjectName());
		project.setComment(Optional.ofNullable(input.getComment()).orElse(""));
		project.setManager(Optional.ofNullable(input.getManager()).orElse(""));
		
		long fileSize = Long.parseLong(input.getAttachFileSize());
		if (fileSize > DEFAULT_ATTACHFILE_SIZE)
			project.setAttachFileSize(fileSize);
		
		return project;
	}
}
