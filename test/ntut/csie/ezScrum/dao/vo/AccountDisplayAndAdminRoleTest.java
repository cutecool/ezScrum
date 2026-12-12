package ntut.csie.ezScrum.dao.vo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.web.action.handler.GetHandlersPresenter;
import ntut.csie.ezScrum.web.logic.ScrumRoleLogic;

public class AccountDisplayAndAdminRoleTest {

	@Test
	public void testAccountDisplayNameUsesNickNameAndFallsBackToUsername() {
		AccountObject withNick = new AccountObject().setUsername("William").setNickName("William Huang");
		AccountObject blankNick = new AccountObject().setUsername("admin").setNickName("  ");
		AccountObject nullNick = new AccountObject().setUsername("ctchen").setNickName(null);

		assertEquals("William Huang", withNick.getDisplayName());
		assertEquals("admin", blankNick.getDisplayName());
		assertEquals("ctchen", nullNick.getDisplayName());
	}

	@Test
	public void testAdminAccountGetsFullScrumRoleForAnyProject() {
		AccountObject admin = new AccountObject() {
			@Override
			public boolean isAdmin() {
				return true;
			}
		};
		admin.setId(1L).setUsername("admin");
		ProjectObject project = new ProjectObject().setId(2L).setName("SSM");

		ScrumRole role = new ScrumRoleLogic().getScrumRole(project, admin);
		assertNotNull(role);
		assertTrue(role.isAdmin());
		assertTrue(role.getAccessProductBacklog());
		assertTrue(role.getAccessSprintBacklog());
		assertTrue(role.getAccessTaskBoard());
		assertTrue(role.getReadReport());
		assertTrue(role.getEditProject());
	}

	@Test
	public void testHandlersPresenterOutputsSortedDisplayNames() {
		AccountObject william = new AccountObject().setUsername("William").setNickName("William Huang");
		AccountObject allen = new AccountObject().setUsername("allen").setNickName("Allen");
		AccountObject noNick = new AccountObject().setUsername("Brian").setNickName("");

		GetHandlersPresenter presenter = new GetHandlersPresenter();
		presenter.setHandlers(Arrays.asList(william, noNick, allen));
		String xml = presenter.getHandlersResponse().toString();

		int allIdx = xml.indexOf("<Name>ALL</Name>");
		int allenIdx = xml.indexOf("<Name>Allen</Name>");
		int brianIdx = xml.indexOf("<Name>Brian</Name>");
		int williamIdx = xml.indexOf("<Name>William Huang</Name>");

		assertTrue("Expected ALL first: " + xml, allIdx >= 0 && allIdx < allenIdx);
		assertTrue("Expected Allen before Brian: " + xml, allenIdx < brianIdx);
		assertTrue("Expected Brian before William Huang: " + xml, brianIdx < williamIdx);
	}

	@Test
	public void testTaskPartnersDisplayNameJoinsNickNames() {
		TaskObject task = new TaskObject() {
			@Override
			public List<AccountObject> getPartners() {
				return Arrays.asList(
						new AccountObject().setUsername("allen").setNickName("Allen"),
						new AccountObject().setUsername("William").setNickName("William Huang"),
						new AccountObject().setUsername("Jess").setNickName(""));
			}
		};
		assertEquals("Allen;William Huang;Jess", task.getPartnersDisplayName());

		TaskObject noPartners = new TaskObject() {
			@Override
			public List<AccountObject> getPartners() {
				return Collections.emptyList();
			}
		};
		assertEquals("", noPartners.getPartnersDisplayName());
	}
}
