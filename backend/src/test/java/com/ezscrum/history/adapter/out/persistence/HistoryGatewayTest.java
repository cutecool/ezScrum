package com.ezscrum.history.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.history.domain.model.HistoryObject;

class HistoryGatewayTest extends BaseGatewayTest {

    @Autowired
    private HistoryGateway historyGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateHistory() {
        final HistoryType historyType = HistoryType.CREATE_TASK;
        final IssueType issueType = IssueType.TASK;
        final long issueObjectId = 123;
        final long accountObjectId = 555;
        final long projectObjectId = 1;
        final long createTime = System.currentTimeMillis();

        HistoryObject history = new HistoryObject();
        history.setHistoryType(historyType).setIssueType(issueType)
                .setIssueObjectId(issueObjectId).setProjectObjectId(projectObjectId)
                .setAccountObjectId(accountObjectId).setCreateTime(createTime);

        long id = historyGateway.create(history);

        HistoryObject historyFromDB = getHistoryById(id);

        assertEquals(1, historyFromDB.getObjectId());
        assertEquals(issueObjectId, historyFromDB.getIssueObjectId());
        assertEquals(issueType, historyFromDB.getIssueType());
        assertEquals(historyType, historyFromDB.getHistoryType());
        assertNull(historyFromDB.getNewValue());
        assertEquals(projectObjectId, historyFromDB.getProjectObjectId());
        assertEquals(accountObjectId, historyFromDB.getAccountObjectId());
        assertEquals(createTime, historyFromDB.getCreateTime());
    }

    @Test
    void Should_GetOneHistory_When_GetHistoryById() throws GatewayCheckException {
        final long id = 2;
        createHistoryData();

        HistoryObject history = historyGateway.get(id);

        assertEquals(id, history.getObjectId());
        assertEquals(11, history.getIssueObjectId());
        assertEquals(IssueType.TASK, history.getIssueType());
        assertEquals(HistoryType.ESTIMATION, history.getHistoryType());
        assertEquals("13", history.getNewValue());
        assertEquals(1, history.getProjectObjectId());
        assertEquals(123, history.getAccountObjectId());
        assertTrue(history.getCreateTime() > 0);
    }

    @Test
    void Should_ThrowException_When_UpdateHistory() {
        HistoryObject history = new HistoryObject();

        assertThrows(UnsupportedOperationException.class, () -> historyGateway.update(history));
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneHistory() throws GatewayCheckException {
        createHistoryData();

        boolean result = historyGateway.delete(1);

        assertTrue(result);
        HistoryObject history = historyGateway.get(1);
        assertNull(history);
    }

    @Test
    void Should_GetExpectHistories_When_QueryByIssueIdAndType() throws GatewayCheckException {
        final long issueId = 11;
        createHistoryData();

        List<HistoryObject> histories = historyGateway.getByIssue(issueId, IssueType.TASK);

        assertEquals(3, histories.size());
        assertEquals(HistoryType.CREATE_TASK, histories.get(0).getHistoryType());
        assertEquals(HistoryType.ESTIMATION, histories.get(1).getHistoryType());
        assertEquals("13", histories.get(1).getNewValue());
        assertEquals(HistoryType.ACTUAL, histories.get(2).getHistoryType());
        assertEquals("13", histories.get(2).getNewValue());

        List<HistoryObject> notExistHistories = historyGateway.getByIssue(issueId, IssueType.STORY);

        assertEquals(0, notExistHistories.size());
    }

    @Test
    void Should_GetEmptyHistory_When_DeleteByIssue() throws GatewayCheckException {
        final long issueId = 11;
        createHistoryData();

        boolean result = historyGateway.deleteByIssue(issueId, IssueType.TASK);

        assertTrue(result);
        List<HistoryObject> histories = historyGateway.getByIssue(issueId, IssueType.TASK);
        assertEquals(0, histories.size());
    }
}
