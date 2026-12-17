package com.ezscrum.dao;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.ezscrum.dao.consts.AttachFileConsts;
import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.AttachFileObject;

@Repository
public class AttachFileDao extends AbstractDao<AttachFileObject, AttachFileObject> {

    private static final Logger logger = LoggerFactory.getLogger(AttachFileDao.class);
    private static final String METADATA_COLUMNS = "`" + AttachFileConsts.ID + "`, `"
            + AttachFileConsts.PROJECT_ID + "`, `"
            + AttachFileConsts.ISSUE_ID + "`, `"
            + AttachFileConsts.ISSUE_TYPE + "`, `"
            + AttachFileConsts.FILE_NAME + "`, `"
            + AttachFileConsts.DISK_FILE + "`, `"
            + AttachFileConsts.FILE_SIZE + "`, `"
            + AttachFileConsts.CONTENT_TYPE + "`, `"
            + AttachFileConsts.CREATE_TIME + "`";

    public AttachFileDao(DataSource dataSource) {
        super(dataSource);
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

        return executePreparedInsert(sql, ps -> {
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
        });
    }

    @Override
    public AttachFileObject get(long id) throws DaoCheckException {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM `" + AttachFileConsts.TABLE_NAME
                + "` WHERE `" + AttachFileConsts.ID + "` = ?";
        return executePreparedQuery(sql, ps -> ps.setLong(1, id), result -> {
            if (result.next()) {
                return convert(result);
            }
            return null;
        });
    }

    public List<AttachFileObject> getAttachFilesByStoryId(long storyUniqueId) throws DaoCheckException {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM `" + AttachFileConsts.TABLE_NAME
                + "` WHERE `" + AttachFileConsts.ISSUE_ID + "` = ? AND `" + AttachFileConsts.ISSUE_TYPE
                + "` = ? ORDER BY `" + AttachFileConsts.CREATE_TIME + "` ASC";
        return executePreparedQuery(sql, ps -> {
            ps.setLong(1, storyUniqueId);
            ps.setInt(2, IssueType.STORY.getIndex());
        }, result -> {
            List<AttachFileObject> attachFiles = new ArrayList<>();
            while (result.next()) {
                attachFiles.add(convert(result));
            }
            return attachFiles;
        });
    }

    public Map<Long, List<AttachFileObject>> getStoryAttachFilesGroupedByStoryId(long projectId) throws DaoCheckException {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM `" + AttachFileConsts.TABLE_NAME
                + "` WHERE `" + AttachFileConsts.PROJECT_ID + "` = ? AND `" + AttachFileConsts.ISSUE_TYPE
                + "` = ? ORDER BY `" + AttachFileConsts.ISSUE_ID + "` ASC, `" + AttachFileConsts.CREATE_TIME + "` ASC";
        return executePreparedQuery(sql, ps -> {
            ps.setLong(1, projectId);
            ps.setInt(2, IssueType.STORY.getIndex());
        }, result -> {
            Map<Long, List<AttachFileObject>> attachFilesByStoryId = new HashMap<>();
            while (result.next()) {
                AttachFileObject attachFile = convert(result);
                attachFilesByStoryId.computeIfAbsent(attachFile.getIssueId(), k -> new ArrayList<>()).add(attachFile);
            }
            return attachFilesByStoryId;
        });
    }

    public List<AttachFileObject> getAttachFilesByTaskId(long taskUniqueId) throws DaoCheckException {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM `" + AttachFileConsts.TABLE_NAME
                + "` WHERE `" + AttachFileConsts.ISSUE_ID + "` = ? AND `" + AttachFileConsts.ISSUE_TYPE
                + "` = ? ORDER BY `" + AttachFileConsts.CREATE_TIME + "` ASC";
        return executePreparedQuery(sql, ps -> {
            ps.setLong(1, taskUniqueId);
            ps.setInt(2, IssueType.TASK.getIndex());
        }, result -> {
            List<AttachFileObject> attachFiles = new ArrayList<>();
            while (result.next()) {
                attachFiles.add(convert(result));
            }
            return attachFiles;
        });
    }

    public byte[] getContentBytes(long attachFileId) {
        if (attachFileId <= 0) {
            return null;
        }
        String sql = "SELECT `" + AttachFileConsts.CONTENT + "` FROM `" + AttachFileConsts.TABLE_NAME
                + "` WHERE `" + AttachFileConsts.ID + "` = ?";
        try {
            return executePreparedQuery(sql, ps -> ps.setLong(1, attachFileId), result -> {
                if (result.next()) {
                    return result.getBytes(AttachFileConsts.CONTENT);
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to read attach file bytes for id={}. ex: {}", attachFileId, ex.getMessage(), ex);
            return null;
        }
    }

    @Override
    public boolean update(AttachFileObject dataObject) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM `" + AttachFileConsts.TABLE_NAME + "` WHERE `" + AttachFileConsts.ID + "` = ?";
        try {
            return executePreparedUpdate(sql, ps -> ps.setLong(1, id));
        } catch (DaoCheckException ex) {
            logger.error("Failed to delete attach file id={}. ex: {}", id, ex.getMessage(), ex);
            return false;
        }
    }

    public File getFileFromAttachFile(AttachFileObject attachFile) {
        if (attachFile == null || attachFile.getId() <= 0) {
            return null;
        }
        String sql = "SELECT `" + AttachFileConsts.FILE_NAME + "`, `" + AttachFileConsts.CONTENT
                + "` FROM `" + AttachFileConsts.TABLE_NAME + "` WHERE `" + AttachFileConsts.ID + "` = ?";
        try {
            return executePreparedQuery(sql, ps -> ps.setLong(1, attachFile.getId()), result -> {
                if (result.next()) {
                    byte[] contentBytes = result.getBytes(AttachFileConsts.CONTENT);
                    if (contentBytes == null) {
                        return null;
                    }
                    String fileName = result.getString(AttachFileConsts.FILE_NAME);
                    String suffix = (fileName != null && !fileName.isEmpty())
                            ? "_" + new File(fileName).getName().replaceAll("[^a-zA-Z0-9._-]", "_")
                            : ".bin";
                    try {
                        File tempFile = File.createTempFile("ezscrum_attach_", suffix);
                        tempFile.deleteOnExit();
                        Files.write(tempFile.toPath(), contentBytes);
                        return tempFile;
                    } catch (IOException ioEx) {
                        throw new SQLException("Failed to write temp attach file", ioEx);
                    }
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to read attach file content for id={}. ex: {}", attachFile.getId(), ex.getMessage(), ex);
            return null;
        }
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
