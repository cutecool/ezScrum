package com.ezscrum.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.ezscrum.account.config.AccountUseCaseConfig;
import com.ezscrum.attachfile.config.AttachFileUseCaseConfig;
import com.ezscrum.history.config.HistoryUseCaseConfig;
import com.ezscrum.pat.config.PatUseCaseConfig;
import com.ezscrum.project.config.ProjectUseCaseConfig;
import com.ezscrum.release.config.ReleaseUseCaseConfig;
import com.ezscrum.report.config.ReportUseCaseConfig;
import com.ezscrum.retrospective.config.RetrospectiveUseCaseConfig;
import com.ezscrum.sprint.config.SprintUseCaseConfig;
import com.ezscrum.story.config.StoryUseCaseConfig;
import com.ezscrum.tag.config.TagUseCaseConfig;
import com.ezscrum.task.config.TaskUseCaseConfig;
import com.ezscrum.unplanned.config.UnplannedUseCaseConfig;

/**
 * Root Spring configuration aggregating all feature-level UseCase configurations.
 */
@Configuration(proxyBeanMethods = false)
@Import({
        AccountUseCaseConfig.class,
        ProjectUseCaseConfig.class,
        StoryUseCaseConfig.class,
        TagUseCaseConfig.class,
        TaskUseCaseConfig.class,
        SprintUseCaseConfig.class,
        ReleaseUseCaseConfig.class,
        UnplannedUseCaseConfig.class,
        RetrospectiveUseCaseConfig.class,
        AttachFileUseCaseConfig.class,
        HistoryUseCaseConfig.class,
        ReportUseCaseConfig.class,
        PatUseCaseConfig.class
})
public class SharedSpringConfig {
}