package com.ezscrum.adapter.in.web;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ezscrum.domain.enums.IssueType;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.application.service.AttachFileService;
import com.ezscrum.application.service.AttachFileService.AttachFileDownload;
import com.ezscrum.application.service.AttachFileService.AttachFileDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/attach-files")
@Tag(name = "Attachments", description = "Story and Task attachment upload, metadata listing, and streaming download")
public class AttachFileController {

    private final AttachFileService attachFileService;

    public AttachFileController(AttachFileService attachFileService) {
        this.attachFileService = attachFileService;
    }

    @GetMapping
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "List attachment metadata for a story or task (excludes BLOB content)")
    public List<AttachFileDto> listByIssue(@PathVariable long projectId,
                                           @RequestParam IssueType issueType,
                                           @RequestParam long issueId) {
        return attachFileService.listByIssue(projectId, issueType, issueId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    @Operation(summary = "Upload an attachment to a story or task")
    public ResponseEntity<AttachFileDto> upload(@PathVariable long projectId,
                                                @RequestParam IssueType issueType,
                                                @RequestParam long issueId,
                                                @RequestPart("file") MultipartFile file,
                                                @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to read uploaded file: " + e.getMessage(), e);
        }
        AttachFileDto dto = attachFileService.upload(
                projectId, issueType, issueId,
                file.getOriginalFilename(), file.getContentType(), bytes,
                principal.getAccountId());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{attachFileId}/download")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "Stream download an attachment directly from MySQL LONGBLOB")
    public ResponseEntity<byte[]> download(@PathVariable long projectId, @PathVariable long attachFileId) {
        AttachFileDownload payload = attachFileService.download(projectId, attachFileId);
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(payload.contentType());
        } catch (IllegalArgumentException ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(payload.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentLength(payload.content().length)
                .body(payload.content());
    }

    @DeleteMapping("/{attachFileId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    @Operation(summary = "Delete an attachment")
    public ResponseEntity<Void> delete(@PathVariable long projectId, @PathVariable long attachFileId) {
        attachFileService.delete(projectId, attachFileId);
        return ResponseEntity.noContent().build();
    }
}
