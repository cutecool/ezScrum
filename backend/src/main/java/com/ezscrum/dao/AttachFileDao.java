package com.ezscrum.dao;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.AttachFileObject;
import com.ezscrum.persistence.entity.AttachFileEntity;
import com.ezscrum.persistence.repository.AttachFileContentProjection;
import com.ezscrum.persistence.repository.AttachFileJpaRepository;
import com.ezscrum.persistence.repository.AttachFileMetadataProjection;

@Repository
public class AttachFileDao {

    private static final Logger logger = LoggerFactory.getLogger(AttachFileDao.class);

    private final AttachFileJpaRepository attachFileJpaRepository;

    public AttachFileDao(AttachFileJpaRepository attachFileJpaRepository) {
        this.attachFileJpaRepository = attachFileJpaRepository;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(AttachFileObject attachFile) throws DaoCheckException {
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

        IssueType issueType = attachFile.getIssueType() != null ? attachFile.getIssueType() : IssueType.UNKNOWN;
        AttachFileEntity entity = new AttachFileEntity();
        entity.setProjectId(attachFile.getProjectId());
        entity.setIssueId(attachFile.getIssueId());
        entity.setIssueType(issueType.getIndex());
        entity.setFileName(attachFile.getFileName() != null ? attachFile.getFileName() : "");
        entity.setDiskFile(attachFile.getDiskFile() != null ? attachFile.getDiskFile() : "");
        entity.setFileSize(attachFile.getFileSize() > 0 ? attachFile.getFileSize() : fileContent.length);
        entity.setContentType(attachFile.getContentType() != null ? attachFile.getContentType() : "");
        entity.setContent(fileContent);
        entity.setCreateTime(System.currentTimeMillis());

        return attachFileJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public AttachFileObject get(long id) throws DaoCheckException {
        return attachFileJpaRepository.findProjectedById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AttachFileObject> getAttachFilesByStoryId(long storyUniqueId) throws DaoCheckException {
        return attachFileJpaRepository
                .findProjectedByIssueIdAndIssueTypeOrderByCreateTimeAsc(storyUniqueId, IssueType.STORY.getIndex())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, List<AttachFileObject>> getStoryAttachFilesGroupedByStoryId(long projectId) throws DaoCheckException {
        List<AttachFileMetadataProjection> rows = attachFileJpaRepository
                .findProjectedByProjectIdAndIssueTypeOrderByIssueIdAscCreateTimeAsc(projectId, IssueType.STORY.getIndex());
        Map<Long, List<AttachFileObject>> attachFilesByStoryId = new HashMap<>();
        for (AttachFileMetadataProjection row : rows) {
            AttachFileObject obj = toDomain(row);
            attachFilesByStoryId.computeIfAbsent(obj.getIssueId(), k -> new ArrayList<>()).add(obj);
        }
        return attachFilesByStoryId;
    }

    @Transactional(readOnly = true)
    public List<AttachFileObject> getAttachFilesByTaskId(long taskUniqueId) throws DaoCheckException {
        return attachFileJpaRepository
                .findProjectedByIssueIdAndIssueTypeOrderByCreateTimeAsc(taskUniqueId, IssueType.TASK.getIndex())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] getContentBytes(long attachFileId) {
        if (attachFileId <= 0) {
            return null;
        }
        return attachFileJpaRepository.findContentProjectedById(attachFileId)
                .map(AttachFileContentProjection::getContent)
                .orElse(null);
    }

    public boolean update(AttachFileObject dataObject) {
        throw new UnsupportedOperationException();
    }

    @Transactional
    public boolean delete(long id) {
        if (!attachFileJpaRepository.existsById(id)) {
            return false;
        }
        attachFileJpaRepository.deleteById(id);
        attachFileJpaRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public File getFileFromAttachFile(AttachFileObject attachFile) {
        if (attachFile == null || attachFile.getId() <= 0) {
            return null;
        }
        Optional<AttachFileContentProjection> opt = attachFileJpaRepository.findContentProjectedById(attachFile.getId());
        if (opt.isEmpty() || opt.get().getContent() == null) {
            return null;
        }
        AttachFileContentProjection payload = opt.get();
        String fileName = payload.getFileName();
        String suffix = (fileName != null && !fileName.isEmpty())
                ? "_" + new File(fileName).getName().replaceAll("[^a-zA-Z0-9._-]", "_")
                : ".bin";
        try {
            File tempFile = File.createTempFile("ezscrum_attach_", suffix);
            tempFile.deleteOnExit();
            Files.write(tempFile.toPath(), payload.getContent());
            return tempFile;
        } catch (IOException ex) {
            logger.error("Failed to write temp attach file for id={}. ex: {}", attachFile.getId(), ex.getMessage(), ex);
            return null;
        }
    }

    private AttachFileObject toDomain(AttachFileMetadataProjection p) {
        return new AttachFileObject()
                .setId(p.getId())
                .setProjectId(p.getProjectId())
                .setIssueId(p.getIssueId())
                .setIssueType(IssueType.getTypeByIndex(p.getIssueType()))
                .setFileName(p.getFileName())
                .setDiskFile(p.getDiskFile())
                .setFileSize(p.getFileSize())
                .setContentType(p.getContentType())
                .setCreateTime(p.getCreateTime());
    }
}
