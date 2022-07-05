package ntut.csie.ezScrum.dao;

import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.web.dataObject.AttachFileObject;
import ntut.csie.ezScrum.web.databaseEnum.AttachFileConsts;
import ntut.csie.ezScrum.web.databaseEnum.IssueType;

public class AttachFileDao extends AbstractDao<AttachFileObject, AttachFileObject>{

	private static AttachFileDao sInstance = null;
	
	public static AttachFileDao getInstance() {
		if (sInstance == null) {
			sInstance = new AttachFileDao();
		}
		return sInstance;
	}
	
	@Override
	public long create(AttachFileObject attachFile) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();

		IQueryValueSet valueSet = new MySQLQuerySet();
		try {
			valueSet.addTableName(AttachFileConsts.TABLE_NAME);
			valueSet.addInsertValue(AttachFileConsts.PROJECT_ID, attachFile.getProjectId());
			valueSet.addInsertValue(AttachFileConsts.ISSUE_ID, attachFile.getIssueId());
			valueSet.addInsertValue(AttachFileConsts.ISSUE_TYPE, attachFile.getIssueType().getIndex());
			valueSet.addInsertValue(AttachFileConsts.FILE_NAME, attachFile.getFileName());
			valueSet.addInsertValue(AttachFileConsts.DISK_FILE, attachFile.getDiskFile());
			valueSet.addInsertValue(AttachFileConsts.FILE_SIZE, attachFile.getFileSize());
			valueSet.addInsertValue(AttachFileConsts.CONTENT_TYPE, attachFile.getContentType());
			File file = attachFile.getContent();
			String fileContent = FileUtils.readFileToString(file);
			valueSet.addInsertValue(AttachFileConsts.CONTENT, fileContent);
			valueSet.addInsertValue(AttachFileConsts.CREATE_TIME, currentTime);
		} catch (IOException ex) {
			throw new DaoCheckException(ex);
		}

		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
	public AttachFileObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AttachFileConsts.TABLE_NAME);
		valueSet.addEqualCondition(AttachFileConsts.ID, id);

		String query = valueSet.getSelectQuery();
		AttachFileObject attachFile = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				attachFile = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return attachFile;
	}
	
	public List<AttachFileObject> getAttachFilesByStoryId(long storyUniqueId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AttachFileConsts.TABLE_NAME);
		valueSet.addEqualCondition(AttachFileConsts.ISSUE_ID, storyUniqueId);
		valueSet.addEqualCondition(AttachFileConsts.ISSUE_TYPE, IssueType.STORY.getIndex());
		valueSet.setOrderBy(AttachFileConsts.CREATE_TIME, IQueryValueSet.ASC_ORDER);

		String query = valueSet.getSelectQuery();
		List<AttachFileObject> attachFiles = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				attachFiles.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return attachFiles;
	}
	
	public List<AttachFileObject> getAttachFilesByTaskId(long taskUniqueId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AttachFileConsts.TABLE_NAME);
		valueSet.addEqualCondition(AttachFileConsts.ISSUE_ID, taskUniqueId);
		valueSet.addEqualCondition(AttachFileConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
		valueSet.setOrderBy(AttachFileConsts.CREATE_TIME, IQueryValueSet.ASC_ORDER);

		String query = valueSet.getSelectQuery();
		List<AttachFileObject> attachFiles = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				attachFiles.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return attachFiles;
	}

	@Override
	public boolean update(AttachFileObject dataObject) {
		throw new UnsupportedOperationException();
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AttachFileConsts.TABLE_NAME);
		valueSet.addEqualCondition(AttachFileConsts.ID, id);
		
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}
	
	// TODO
	public File getFileFromAttachFile(AttachFileObject attachFile) {
		return null;
	}
	
	private AttachFileObject convert(ResultSet result) throws SQLException {
		AttachFileObject attachFile = new AttachFileObject();
		attachFile.setId(result.getLong(AttachFileConsts.ID));
		attachFile.setProjectId(result.getLong(AttachFileConsts.PROJECT_ID));
		attachFile.setIssueId(result.getLong(AttachFileConsts.ISSUE_ID));
		attachFile.setIssueType(IssueType.getTypeByIndex(result.getInt(AttachFileConsts.ISSUE_TYPE)));
		attachFile.setFileName(result.getString(AttachFileConsts.FILE_NAME));
		attachFile.setDiskFile(result.getString(AttachFileConsts.DISK_FILE));
		attachFile.setFileSize(result.getLong(AttachFileConsts.FILE_SIZE));
		attachFile.setContentType(result.getString(AttachFileConsts.CONTENT_TYPE));
		attachFile.setCreateTime(result.getLong(AttachFileConsts.CREATE_TIME));
		return attachFile;
	}

}
