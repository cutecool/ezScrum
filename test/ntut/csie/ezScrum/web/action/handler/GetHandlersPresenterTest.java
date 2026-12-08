package ntut.csie.ezScrum.web.action.handler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.Arrays;

import org.junit.Test;

import ntut.csie.ezScrum.dao.vo.AccountObject;

public class GetHandlersPresenterTest {

	@Test
	public void testGetHandlersResponseOutputsUsernamesSortedAlphabeticallyAfterAll() {
		AccountObject charlie = new AccountObject();
		charlie.setUsername("charlie");
		AccountObject alice = new AccountObject();
		alice.setUsername("Alice");
		AccountObject bob = new AccountObject();
		bob.setUsername("bob");

		GetHandlersPresenter presenter = new GetHandlersPresenter();
		presenter.setHandlers(Arrays.asList(charlie, bob, alice));

		String xml = presenter.getHandlersResponse().toString();
		String expected = "<Handlers><Result>success</Result>"
				+ "<Handler><Name>ALL</Name></Handler>"
				+ "<Handler><Name>Alice</Name></Handler>"
				+ "<Handler><Name>bob</Name></Handler>"
				+ "<Handler><Name>charlie</Name></Handler>"
				+ "</Handlers>";
		assertEquals(expected, xml);
		assertFalse(xml.contains("{"));
	}
}
