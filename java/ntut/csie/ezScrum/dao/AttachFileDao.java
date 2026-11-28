package ntut.csie.ezScrum.dao;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.consts.AttachFileConsts;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class AttachFileDao extends AbstractDao<AttachFileObject, AttachFileObject>{

	private static final Logger logger = LoggerFactory.getLogger(AttachFileDao.class);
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
		byte[] fileContent;
		try {
			File file = attachFile.getContent();
			if (file != null && file.exists()) {
				fileContent = Files.readAllBytes(file.toPath());
			} else {
				fileContent = new byte[0];
			}
		} catch (IOException ex) {
			throw new DaoCheckException(ex);
		}

		String sql = "INSERT INTO `" + AttachFileConsts.TABLE_NAME + "` ("
				+ AttachFileConsts.PROJECT_ID + ", "
				+ AttachFileConsts.ISSUE_ID + ", "
				+ AttachFileConsts.ISSUE_TYPE + ", "
				+ AttachFileConsts.FILE_NAME + ", "
				+ AttachFileConsts.DISK_FILE + ", "
				+ AttachFileConsts.FILE_SIZE + ", "
				+ AttachFileConsts.CONTENT_TYPE + ", "
				+ AttachFileConsts.CONTENT + ", "
				+ AttachFileConsts.CREATE_TIME
				+ ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

		mControl.connect();
		Connection conn = mControl.getconnection();
		try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			IssueType issueType = attachFile.getIssueType() != null ? attachFile.getIssueType() : IssueType.UNKNOWN;
			ps.setLong(1, attachFile.getProjectId());
			ps.setLong(2, attachFile.getIssueId());
			ps.setInt(3, issueType.getIndex());
			ps.setString(4, attachFile.getFileName() != null ? attachFile.getFileName() : "");
			ps.setString(5, attachFile.getDiskFile() != null ? attachFile.getDiskFile() : "");
			ps.setLong(6, attachFile.getFileSize() > 0 ? attachFile.getFileSize() : fileContent.length);
			ps.setString(7, attachFile.getContentType() != null ? attachFile.getContentType() : "");
			ps.setBytes(8, fileContent);
			ps.setLong(9, currentTime);
			ps.executeUpdate();
			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getLong(1);
				}
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return 0L;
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
	
	public File getFileFromAttachFile(AttachFileObject attachFile) {
		if (attachFile == null || attachFile.getId() <= 0) {
			return null;
		}
		String sql = "SELECT `" + AttachFileConsts.FILE_NAME + "`, `" + AttachFileConsts.CONTENT
				+ "` FROM `" + AttachFileConsts.TABLE_NAME + "` WHERE `" + AttachFileConsts.ID + "` = ?";
		mControl.connect();
		Connection conn = mControl.getconnection();
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, attachFile.getId());
			try (ResultSet result = ps.executeQuery()) {
				if (result.next()) {
					byte[] contentBytes = result.getBytes(AttachFileConsts.CONTENT);
					if (contentBytes == null) {
						return null;
					}
					String fileName = result.getString(AttachFileConsts.FILE_NAME);
					String suffix = (fileName != null && !fileName.isEmpty())
							? "_" + new File(fileName).getName().replaceAll("[^a-zA-Z0-9._-]", "_")
							: ".bin";
					File tempFile = File.createTempFile("ezscrum_attach_", suffix);
					tempFile.deleteOnExit();
					Files.write(tempFile.toPath(), contentBytes);
					return tempFile;
				}
			}
		} catch (SQLException | IOException ex) {
			logger.error("Failed to read attach file content for id={}. ex: {}", attachFile.getId(), ex.getMessage(), ex);
		}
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
