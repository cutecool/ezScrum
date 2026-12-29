package com.ezscrum.report.application.usecase;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.report.application.dto.ReleaseBurndownPoint;
import com.ezscrum.report.application.dto.ReleaseBurndownReportDto;
import com.ezscrum.report.application.support.ReportSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.domain.model.StoryObject;

public class GetReleaseBurndownReportUseCaseImpl implements GetReleaseBurndownReportUseCase {

    private final ReleaseGateway releaseGateway;
    private final SprintGateway sprintGateway;
    private final StoryGateway storyGateway;
    private final HistoryGateway historyGateway;

    public GetReleaseBurndownReportUseCaseImpl(ReleaseGateway releaseGateway, SprintGateway sprintGateway,
                                               StoryGateway storyGateway, HistoryGateway historyGateway) {
        this.releaseGateway = releaseGateway;
        this.sprintGateway = sprintGateway;
        this.storyGateway = storyGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<ReleaseBurndownReportDto> output) throws UsecaseException {
        ReleaseObject release = ReleaseSupport.requireRelease(releaseGateway, input.projectId(), input.releaseId());
        try {
            long rStart = release.getStartDate() != null ? release.getStartDate().getTime() : 0L;
            long rDue = release.getDueDate() != null ? release.getDueDate().getTime() : Long.MAX_VALUE;
            List<SprintObject> releaseSprints = sprintGateway.getSprintsByProjectId(input.projectId()).stream()
                    .filter(s -> s.getStartDate() != null && s.getEndDate() != null
                            && s.getStartDate().getTime() >= rStart
                            && s.getEndDate().getTime() <= rDue)
                    .sorted(Comparator.comparingLong(SprintObject::getSprintId))
                    .toList();

            List<StoryObject> allStories = new ArrayList<>();
            Map<Long, List<HistoryObject>> historyMap = new HashMap<>();
            for (SprintObject sp : releaseSprints) {
                for (StoryObject st : storyGateway.getStoriesBySprintId(sp.getId())) {
                    allStories.add(st);
                    historyMap.put(st.getId(), historyGateway.getByIssue(st.getId(), IssueType.STORY));
                }
            }

            double totalPoints = allStories.stream().mapToDouble(StoryObject::getEstimate).sum();
            int sprintCount = releaseSprints.size();
            LocalDate today = LocalDate.now();
            List<ReleaseBurndownPoint> points = new ArrayList<>();

            points.add(new ReleaseBurndownPoint("Start", 0L, ReportSupport.round1(totalPoints), ReportSupport.round1(totalPoints)));

            for (int i = 0; i < sprintCount; i++) {
                SprintObject sp = releaseSprints.get(i);
                double ideal = ReportSupport.round1(totalPoints * (1.0 - (double) (i + 1) / sprintCount));
                LocalDate sprintEnd = ReportSupport.toLocalDate(sp.getEndDate());
                Double real = null;
                if (!sprintEnd.isAfter(today) || !ReportSupport.toLocalDate(sp.getStartDate()).isAfter(today)) {
                    LocalDate cutoffDate = sprintEnd.isAfter(today) ? today : sprintEnd;
                    long cutoffMillis = cutoffDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1;
                    real = ReportSupport.round1(ReportSupport.computeStoryRemainingAt(allStories, historyMap, cutoffMillis));
                }
                points.add(new ReleaseBurndownPoint("Sprint #" + sp.getSprintId(), sp.getId(), ideal, real));
            }

            output.setResult(new ReleaseBurndownReportDto(
                    release.getId(),
                    release.getReleaseId(),
                    release.getName(),
                    release.getStartDateString(),
                    release.getEndDateString(),
                    ReportSupport.round1(totalPoints),
                    points
            ));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to build release burndown report: " + e.getMessage(), e);
        }
    }
}