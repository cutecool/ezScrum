package com.ezscrum.attachfile.application.service;

import com.ezscrum.history.application.service.HistoryService;
import com.ezscrum.project.application.service.ProjectService;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class AttachFileService {

    private final AttachFileDao attachFileDao;
    private final ProjectService projectService;
    private final HistoryService historyService;

    public AttachFileService(AttachFileDao attachFileDao,
                             ProjectService projectService,
                             HistoryService historyService) {
        this.attachFileDao = attachFileDao;
        this.projectService = projectService;
        this.historyService = historyService;
    }

    public record AttachFileDto(
            long id,
            long projectId,
            long issueId,
            IssueType issueType,
            String fileName,
            long fileSize,
            String contentType,
            long createTime
    ) {
        public static AttachFileDto from(AttachFileObject af) {
            return new AttachFileDto(
                    af.getId(),
                    af.getProjectId(),
                    af.getIssueId(),
                    af.getIssueType(),
                    af.getFileName(),
                    af.getFileSize(),
                    af.getContentType(),
                    af.getCreateTime()
            );
        }
    }

    public record AttachFileDownload(String fileName, String contentType, byte[] content) {
    }

    @Transactional(readOnly = true)
    public List<AttachFileDto> listByIssue(long projectId, IssueType issueType, long issueId) {
        projectService.requireProject(projectId);
        try {
            List<AttachFileObject> files = switch (issueType) {
                case STORY -> attachFileDao.getAttachFilesByStoryId(issueId);
                case TASK -> attachFileDao.getAttachFilesByTaskId(issueId);
                default -> List.of();
            };
            return files.stream()
                    .filter(af -> af.getProjectId() == projectId)
                    .map(AttachFileDto::from)
                    .toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list attach files: " + e.getMessage(), e);
        }
    }

    @Transactional
    public AttachFileDto upload(long projectId, IssueType issueType, long issueId,
                                String originalFileName, String originalContentType,
                                byte[] content, long actingAccountId) {
        ProjectObject project = projectService.requireProject(projectId);
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        long maxBytes = Math.max(1L, project.getAttachFileSize()) * 1024L * 1024L;
        if (content.length > maxBytes) {
            throw new IllegalArgumentException("File exceeds project limit of " + project.getAttachFileSize() + " MB");
        }
        String fileName = (originalFileName != null && !originalFileName.isBlank()) ? originalFileName : "attachment.bin";
        String contentType = (originalContentType != null && !originalContentType.isBlank())
                ? originalContentType
                : "application/octet-stream";
        long id = attachFileDao.createFromBytes(projectId, issueId, issueType, fileName, contentType, content);
        historyService.record(projectId, issueId, issueType, HistoryType.ATTACH_FILE, fileName, actingAccountId);
        return AttachFileDto.from(requireAttachFile(projectId, id));
    }

    @Transactional(readOnly = true)
    public AttachFileDownload download(long projectId, long attachFileId) {
        AttachFileObject meta = requireAttachFile(projectId, attachFileId);
        byte[] bytes = attachFileDao.getContentBytes(attachFileId);
        if (bytes == null) {
            throw new ResourceNotFoundException("Attach file content not found: " + attachFileId);
        }
        String contentType = (meta.getContentType() != null && !meta.getContentType().isBlank())
                ? meta.getContentType()
                : "application/octet-stream";
        return new AttachFileDownload(meta.getFileName(), contentType, bytes);
    }

    @Transactional
    public void delete(long projectId, long attachFileId) {
        requireAttachFile(projectId, attachFileId);
        attachFileDao.delete(attachFileId);
    }

    private AttachFileObject requireAttachFile(long projectId, long attachFileId) {
        try {
            AttachFileObject af = attachFileDao.get(attachFileId);
            if (af == null || af.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Attach file not found: " + attachFileId);
            }
            return af;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load attach file: " + e.getMessage(), e);
        }
    }
}
