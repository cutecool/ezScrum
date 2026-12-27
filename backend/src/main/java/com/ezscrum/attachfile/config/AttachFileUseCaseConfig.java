package com.ezscrum.attachfile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.attachfile.application.service.AttachFileService;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCase;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class AttachFileUseCaseConfig {

    @Bean
    public DeleteAttachFileUseCase deleteAttachFileUseCase(AttachFileService attachFileService) {
        return new DeleteAttachFileUseCaseImpl(attachFileService);
    }

    @Bean
    public DownloadAttachFileUseCase downloadAttachFileUseCase(AttachFileService attachFileService) {
        return new DownloadAttachFileUseCaseImpl(attachFileService);
    }

    @Bean
    public ListAttachFilesUseCase listAttachFilesUseCase(AttachFileService attachFileService) {
        return new ListAttachFilesUseCaseImpl(attachFileService);
    }

    @Bean
    public UploadAttachFileUseCase uploadAttachFileUseCase(AttachFileService attachFileService) {
        return new UploadAttachFileUseCaseImpl(attachFileService);
    }
}