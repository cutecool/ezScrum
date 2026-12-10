package ntut.csie.ezScrum.dao.vo;

import static org.junit.Assert.assertEquals;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Test;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.TaskStatus;

public class TaskObjectHistoryTest {

	private static Date parseDateTime(String text) throws Exception {
		return new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").parse(text);
	}

	private static Date parseDate(String text) throws Exception {
		return new SimpleDateFormat("yyyy/MM/dd").parse(text);
	}

	private static HistoryObject history(HistoryType type, String newValue, String dateTime) throws Exception {
		return new HistoryObject()
				.setHistoryType(type)
				.setNewValue(newValue)
				.setCreateTime(parseDateTime(dateTime).getTime());
	}

	private static TaskObject taskWithHistories(double estimate, double remains, TaskStatus status,
			List<HistoryObject> histories) {
		TaskObject task = new TaskObject() {
			@Override
			public List<HistoryObject> getHistories() {
				return histories;
			}
		};
		task.setEstimate(estimate);
		task.setRemains(remains);
		task.setStatus(status);
		return task;
	}

	@Test
	public void testGetRemainsWithEmptyOldValueUsesEstimationBeforeFirstRemainsChange() throws Exception {
		List<HistoryObject> histories = Arrays.asList(
				history(HistoryType.STATUS, "50", "2026/11/16 09:37:56"),
				history(HistoryType.ESTIMATION, "26", "2026/11/16 09:37:56"),
				history(HistoryType.STATUS, "90", "2026/11/24 00:00:00"),
				history(HistoryType.REMAINS, "0", "2026/11/24 10:25:37"));

		TaskObject task = taskWithHistories(26, 0, TaskStatus.DONE, histories);

		assertEquals(26.0, task.getRemains(parseDate("2026/11/16")), 0.0001);
		assertEquals(26.0, task.getRemains(parseDate("2026/11/23")), 0.0001);
		assertEquals(0.0, task.getRemains(parseDate("2026/11/24")), 0.0001);
		assertEquals(0.0, task.getRemains(parseDate("2026/11/27")), 0.0001);
	}

	@Test
	public void testGetRemainsReplaysEstimationBeforeFirstRemainsAndMultipleRemainsUpdates() throws Exception {
		List<HistoryObject> histories = Arrays.asList(
				history(HistoryType.ESTIMATION, "10", "2026/11/16 09:00:00"),
				history(HistoryType.ESTIMATION, "16", "2026/11/18 09:00:00"),
				history(HistoryType.REMAINS, "8", "2026/11/20 12:00:00"),
				history(HistoryType.REMAINS, "2.5", "2026/11/22 15:00:00"));

		TaskObject task = taskWithHistories(16, 2.5, TaskStatus.CHECKOUT, histories);

		assertEquals(10.0, task.getRemains(parseDate("2026/11/16")), 0.0001);
		assertEquals(10.0, task.getRemains(parseDate("2026/11/17")), 0.0001);
		assertEquals(16.0, task.getRemains(parseDate("2026/11/18")), 0.0001);
		assertEquals(16.0, task.getRemains(parseDate("2026/11/19")), 0.0001);
		assertEquals(8.0, task.getRemains(parseDate("2026/11/20")), 0.0001);
		assertEquals(8.0, task.getRemains(parseDate("2026/11/21")), 0.0001);
		assertEquals(2.5, task.getRemains(parseDate("2026/11/22")), 0.0001);
	}

	@Test
	public void testGetRemainsFallsBackToCurrentEstimationWhenNoEstimationHistoryExists() throws Exception {
		List<HistoryObject> histories = Collections.singletonList(
				history(HistoryType.REMAINS, "5", "2026/11/20 12:00:00"));

		TaskObject task = taskWithHistories(10, 5, TaskStatus.CHECKOUT, histories);

		assertEquals(10.0, task.getRemains(parseDate("2026/11/19")), 0.0001);
		assertEquals(5.0, task.getRemains(parseDate("2026/11/20")), 0.0001);
	}

	@Test
	public void testGetStatusBeforeFirstStatusHistoryDefaultsToUncheck() throws Exception {
		List<HistoryObject> histories = Arrays.asList(
				history(HistoryType.STATUS, "50", "2026/11/19 09:00:00"),
				history(HistoryType.STATUS, "90", "2026/11/24 10:00:00"));

		TaskObject task = taskWithHistories(8, 0, TaskStatus.DONE, histories);

		assertEquals(TaskStatus.UNCHECK, task.getStatus(parseDate("2026/11/16")));
		assertEquals(TaskStatus.UNCHECK, task.getStatus(parseDate("2026/11/18")));
		assertEquals(TaskStatus.CHECKOUT, task.getStatus(parseDate("2026/11/19")));
		assertEquals(TaskStatus.CHECKOUT, task.getStatus(parseDate("2026/11/23")));
		assertEquals(TaskStatus.DONE, task.getStatus(parseDate("2026/11/24")));
	}

	@Test
	public void testGetStatusWithoutHistoryReturnsCurrentStatus() throws Exception {
		TaskObject task = taskWithHistories(8, 8, TaskStatus.CHECKOUT, Collections.emptyList());
		assertEquals(TaskStatus.CHECKOUT, task.getStatus(parseDate("2026/11/16")));
	}
}
