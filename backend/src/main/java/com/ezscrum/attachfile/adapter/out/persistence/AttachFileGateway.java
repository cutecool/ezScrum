package com.ezscrum.attachfile.adapter.out.persistence;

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

import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.attachfile.adapter.out.persistence.entity.AttachFileEntity;
import com.ezscrum.attachfile.adapter.out.persistence.repository.AttachFileContentProjection;
import com.ezscrum.attachfile.adapter.out.persistence.repository.AttachFilePoRepository;
import com.ezscrum.attachfile.adapter.out.persistence.repository.AttachFileMetadataProjection;

@Repository
public class AttachFileGateway {

    private static final Logger logger = LoggerFactory.getLogger(AttachFileGateway.class);

    private final AttachFilePoRepository attachFilePoRepository;

    public AttachFileGateway(AttachFilePoRepository attachFilePoRepository) {
        this.attachFilePoRepository = attachFilePoRepository;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(AttachFileObject attachFile) throws GatewayCheckException {
        byte[] fileContent;
        try {
            File file = attachFile.getContent();
            if (file != null && file.exists()) {
                fileContent = Files.readAllBytes(file.toPath());
            } else {
                fileContent = new byte[0];
            }
        } catch (IOException ex) {
            throw new GatewayCheckException(ex);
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

        return attachFilePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional
    public long createFromBytes(long projectId, long issueId, IssueType issueType,
                                String fileName, String contentType, byte[] content) {
        byte[] safeBytes = content != null ? content : new byte[0];
        AttachFileEntity entity = new AttachFileEntity();
        entity.setProjectId(projectId);
        entity.setIssueId(issueId);
        entity.setIssueType((issueType != null ? issueType : IssueType.UNKNOWN).getIndex());
        entity.setFileName(fileName != null ? fileName : "");
        entity.setDiskFile("");
        entity.setFileSize(safeBytes.length);
        entity.setContentType(contentType != null ? contentType : "application/octet-stream");
        entity.setContent(safeBytes);
        entity.setCreateTime(System.currentTimeMillis());
        return attachFilePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public AttachFileObject get(long id) throws GatewayCheckException {
        return attachFilePoRepository.findProjectedById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AttachFileObject> getAttachFilesByStoryId(long storyUniqueId) throws GatewayCheckException {
        return attachFilePoRepository
                .findProjectedByIssueIdAndIssueTypeOrderByCreateTimeAsc(storyUniqueId, IssueType.STORY.getIndex())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, List<AttachFileObject>> getStoryAttachFilesGroupedByStoryId(long projectId) throws GatewayCheckException {
        List<AttachFileMetadataProjection> rows = attachFilePoRepository
                .findProjectedByProjectIdAndIssueTypeOrderByIssueIdAscCreateTimeAsc(projectId, IssueType.STORY.getIndex());
        Map<Long, List<AttachFileObject>> attachFilesByStoryId = new HashMap<>();
        for (AttachFileMetadataProjection row : rows) {
            AttachFileObject obj = toDomain(row);
            attachFilesByStoryId.computeIfAbsent(obj.getIssueId(), k -> new ArrayList<>()).add(obj);
        }
        return attachFilesByStoryId;
    }

    @Transactional(readOnly = true)
    public List<AttachFileObject> getAttachFilesByTaskId(long taskUniqueId) throws GatewayCheckException {
        return attachFilePoRepository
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
        return attachFilePoRepository.findContentProjectedById(attachFileId)
                .map(AttachFileContentProjection::getContent)
                .orElse(null);
    }

    public boolean update(AttachFileObject dataObject) {
        throw new UnsupportedOperationException();
    }

    @Transactional
    public boolean delete(long id) {
        if (!attachFilePoRepository.existsById(id)) {
            return false;
        }
        attachFilePoRepository.deleteById(id);
        attachFilePoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public File getFileFromAttachFile(AttachFileObject attachFile) {
        if (attachFile == null || attachFile.getId() <= 0) {
            return null;
        }
        Optional<AttachFileContentProjection> opt = attachFilePoRepository.findContentProjectedById(attachFile.getId());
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
