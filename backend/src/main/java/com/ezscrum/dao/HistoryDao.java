package com.ezscrum.dao;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.enums.HistoryType;
import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.HistoryObject;
import com.ezscrum.persistence.entity.HistoryEntity;
import com.ezscrum.persistence.repository.HistoryPoRepository;

@Repository
public class HistoryDao {

    private final HistoryPoRepository historyPoRepository;

    public HistoryDao(HistoryPoRepository historyPoRepository) {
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
    public HistoryObject get(long historyObjectId) throws DaoCheckException {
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
    public List<HistoryObject> getByIssue(long issueObjectId, IssueType issueType) throws DaoCheckException {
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
