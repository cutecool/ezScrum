package ntut.csie.ezScrum.web.mapper;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.web.dataInfo.ReleaseInfo;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.dataObject.ReleaseObject;

public class ReleasePlanMapper {
	private static Logger logger = LoggerFactory.getLogger(ReleasePlanMapper.class);
	private ProjectObject mProject;

	public ReleasePlanMapper(ProjectObject project) {
		mProject = project;
	}	
	
	public long addRelease(ReleaseInfo releaseInfo) {
		ReleaseObject release = new ReleaseObject(mProject.getId());
		release.setName(releaseInfo.name)
		       .setDescription(releaseInfo.description)
		       .setStartDate(releaseInfo.startDate)
		       .setDueDate(releaseInfo.dueDate);
		
		try {
			release.save();
		} catch (DaoCheckException ex) {
			logger.error("ex: {}", ex.getMessage(), ex);
		}
		       
		return release.getId();
	}
	
	public ReleaseObject getRelease(long releaseId) {
		return ReleaseObject.get(releaseId);
	}
		
	public List<ReleaseObject> getReleases() {
		return mProject.getReleases();
	}	
	
	public void updateRelease(ReleaseInfo releaseInfo) {
		ReleaseObject release = ReleaseObject.get(releaseInfo.id);
		release.setName(releaseInfo.name)
		       .setDescription(releaseInfo.description)
		       .setStartDate(releaseInfo.startDate)
		       .setDueDate(releaseInfo.dueDate);

		try {
			release.save();
		} catch (DaoCheckException ex) {
			logger.error("ex: {}", ex.getMessage(), ex);
		}
	}
	
	public void deleteRelease(long releaseId) {
		ReleaseObject release = ReleaseObject.get(releaseId);
		if (release != null) {
			release.delete();
		}
	}
}
