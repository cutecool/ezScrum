package com.ezscrum.attachfile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DeleteAttachFileUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.DownloadAttachFileUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCase;
import com.ezscrum.attachfile.application.usecase.ListAttachFilesUseCaseImpl;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCase;
import com.ezscrum.attachfile.application.usecase.UploadAttachFileUseCaseImpl;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;

@Configuration(proxyBeanMethods = false)
public class AttachFileUseCaseConfig {

    @Bean
    public DeleteAttachFileUseCase deleteAttachFileUseCase(AttachFileDao attachFileDao) {
        return new DeleteAttachFileUseCaseImpl(attachFileDao);
    }

    @Bean
    public DownloadAttachFileUseCase downloadAttachFileUseCase(AttachFileDao attachFileDao) {
        return new DownloadAttachFileUseCaseImpl(attachFileDao);
    }

    @Bean
    public ListAttachFilesUseCase listAttachFilesUseCase(AttachFileDao attachFileDao, ProjectDao projectDao) {
        return new ListAttachFilesUseCaseImpl(attachFileDao, projectDao);
    }

    @Bean
    public UploadAttachFileUseCase uploadAttachFileUseCase(AttachFileDao attachFileDao,
                                                           ProjectDao projectDao,
                                                           HistoryDao historyDao) {
        return new UploadAttachFileUseCaseImpl(attachFileDao, projectDao, historyDao);
    }
}