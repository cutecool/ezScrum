package com.ezscrum.history.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.history.adapter.out.persistence.entity.HistoryEntity;
import com.ezscrum.history.adapter.out.persistence.repository.HistoryPoRepository;

@Repository
public class HistoryGateway {

    private final HistoryPoRepository historyPoRepository;

    public HistoryGateway(HistoryPoRepository historyPoRepository) {
        this.historyPoRepository = historyPoRepository;
    }

    @Transactional
    public long create(HistoryObject historyInfo) {
        long currentTime = historyInfo.getCreateTime() > 0
                ? historyInfo.getCreateTime()
                : System.currentTimeMillis();

        HistoryEntity entity = new HistoryEntity();
        entity.setIssueObjectId(historyInfo.getIssueObjectId());
        entity.setIssueType(historyInfo.getIssueType().getIndex());
        entity.setHistoryType(historyInfo.getHistoryType().getIndex());
        entity.setNewValue(historyInfo.getNewValue());
        entity.setProjectObjectId(historyInfo.getProjectObjectId());
        entity.setAccountObjectId(historyInfo.getAccountObjectId());
        entity.setCreateTime(currentTime);

        return historyPoRepository.saveAndFlush(entity).getObjectId();
    }

    @Transactional(readOnly = true)
    public HistoryObject get(long historyObjectId) throws GatewayCheckException {
        return historyPoRepository.findById(historyObjectId)
                .map(this::toDomain)
                .orElse(null);
    }

    public boolean update(HistoryObject object) {
        throw new UnsupportedOperationException();
    }

    @Transactional
    public boolean delete(long historyObjectId) {
        if (!historyPoRepository.existsById(historyObjectId)) {
            return false;
        }
        historyPoRepository.deleteById(historyObjectId);
        historyPoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<HistoryObject> getByIssue(long issueObjectId, IssueType issueType) throws GatewayCheckException {
        return historyPoRepository
                .findByIssueObjectIdAndIssueTypeOrderByCreateTimeAsc(issueObjectId, issueType.getIndex())
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional
    public boolean deleteByIssue(long issueObjectId, IssueType issueType) {
        return historyPoRepository.deleteByIssueObjectIdAndIssueType(issueObjectId, issueType.getIndex()) > 0;
    }

    private HistoryObject toDomain(HistoryEntity entity) {
        return new HistoryObject()
                .setObjectId(entity.getObjectId())
                .setIssueObjectId(entity.getIssueObjectId())
                .setIssueType(IssueType.getTypeByIndex(entity.getIssueType()))
                .setHistoryType(HistoryType.getTypeByIndex(entity.getHistoryType()))
                .setNewValue(entity.getNewValue())
                .setProjectObjectId(entity.getProjectObjectId())
                .setAccountObjectId(entity.getAccountObjectId())
                .setCreateTime(entity.getCreateTime());
    }
}
