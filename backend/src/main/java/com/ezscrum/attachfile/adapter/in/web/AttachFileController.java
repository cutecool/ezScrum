package com.ezscrum.attachfile.adapter.in.web;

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

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDownload;
import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCase;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCase;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.enums.IssueType;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/attach-files")
@Tag(name = "Attachments", description = "Story and Task attachment upload, metadata listing, and streaming download")
public class AttachFileController {

    private final ListAttachFilesUseCase listAttachFilesUseCase;
    private final UploadAttachFileUseCase uploadAttachFileUseCase;
    private final DownloadAttachFileUseCase downloadAttachFileUseCase;
    private final DeleteAttachFileUseCase deleteAttachFileUseCase;

    public AttachFileController(ListAttachFilesUseCase listAttachFilesUseCase,
                                UploadAttachFileUseCase uploadAttachFileUseCase,
                                DownloadAttachFileUseCase downloadAttachFileUseCase,
                                DeleteAttachFileUseCase deleteAttachFileUseCase) {
        this.listAttachFilesUseCase = listAttachFilesUseCase;
        this.uploadAttachFileUseCase = uploadAttachFileUseCase;
        this.downloadAttachFileUseCase = downloadAttachFileUseCase;
        this.deleteAttachFileUseCase = deleteAttachFileUseCase;
    }

    @GetMapping
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public List<AttachFileDto> listByIssue(@PathVariable long projectId, @RequestParam IssueType issueType, @RequestParam long issueId) throws UsecaseException {
        ResultOutput<List<AttachFileDto>> output = new ResultOutput<>();
        listAttachFilesUseCase.execute(new ListAttachFilesUseCase.Input(projectId, issueType, issueId), output);
        return output.getResult();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public ResponseEntity<AttachFileDto> upload(@PathVariable long projectId, @RequestParam IssueType issueType,
                                                @RequestParam long issueId, @RequestPart("file") MultipartFile file,
                                                @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to read uploaded file: " + e.getMessage(), e);
        }
        ResultOutput<AttachFileDto> output = new ResultOutput<>();
        uploadAttachFileUseCase.execute(new UploadAttachFileUseCase.Input(
                projectId, issueType, issueId, file.getOriginalFilename(), file.getContentType(), bytes, principal.getAccountId()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @GetMapping("/{attachFileId}/download")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public ResponseEntity<byte[]> download(@PathVariable long projectId, @PathVariable long attachFileId) throws UsecaseException {
        ResultOutput<AttachFileDownload> output = new ResultOutput<>();
        downloadAttachFileUseCase.execute(new DownloadAttachFileUseCase.Input(projectId, attachFileId), output);
        AttachFileDownload payload = output.getResult();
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
    public ResponseEntity<Void> delete(@PathVariable long projectId, @PathVariable long attachFileId) throws UsecaseException {
        deleteAttachFileUseCase.execute(new DeleteAttachFileUseCase.Input(projectId, attachFileId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}