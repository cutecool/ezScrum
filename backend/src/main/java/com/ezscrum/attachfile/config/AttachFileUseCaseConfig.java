package com.ezscrum.attachfile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCase;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCaseImpl;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;

@Configuration(proxyBeanMethods = false)
public class AttachFileUseCaseConfig {

    @Bean
    public DeleteAttachFileUseCase deleteAttachFileUseCase(AttachFileGateway attachFileGateway) {
        return new DeleteAttachFileUseCaseImpl(attachFileGateway);
    }

    @Bean
    public DownloadAttachFileUseCase downloadAttachFileUseCase(AttachFileGateway attachFileGateway) {
        return new DownloadAttachFileUseCaseImpl(attachFileGateway);
    }

    @Bean
    public ListAttachFilesUseCase listAttachFilesUseCase(AttachFileGateway attachFileGateway, ProjectGateway projectGateway) {
        return new ListAttachFilesUseCaseImpl(attachFileGateway, projectGateway);
    }

    @Bean
    public UploadAttachFileUseCase uploadAttachFileUseCase(AttachFileGateway attachFileGateway,
                                                           ProjectGateway projectGateway,
                                                           HistoryGateway historyGateway) {
        return new UploadAttachFileUseCaseImpl(attachFileGateway, projectGateway, historyGateway);
    }
}