package ntut.csie.ezScrum.web.action.v180;

import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.util.EncryptUtil;
import ntut.csie.ezScrum.web.form.LogonForm;

/**
 * Action-level integration tests for PBKDF2 login with transparent MD5 upgrade (/logonSubmit)
 * and dynamic System_Version / System_Copyright_Year loading (/GetTopTitleInfo).
 */
public class LogonAndTopTitleActionIntegrationTest extends AbstractV180ActionIntegrationTest {

	public LogonAndTopTitleActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testLogonSubmitUpgradesLegacyMd5PasswordToPbkdf2AndAllowsRelogin() throws Exception {
		String rawPassword = "LegacyPassword!2026";
		AccountObject user = createDbAccount("legacy_user", "Legacy User", "TempPass1!", true);

		// Overwrite stored hash with legacy 32-char MD5 hex (simulating migrated v1.5/v1.7 account)
		String md5Hash = EncryptUtil.getMd5Padded(rawPassword);
		executeRawSql("UPDATE `account` SET `password` = '" + md5Hash + "' WHERE `id` = " + user.getId());
		assertFalse("Before login, stored hash should be legacy MD5",
				AccountDao.getInstance().get("legacy_user").getPassword().startsWith("$pbkdf2-sha256$"));

		// First login with legacy MD5 password
		LogonForm form = new LogonForm();
		form.setUserId("legacy_user");
		form.setPassword(rawPassword);
		setRequestPathInfo("/logonSubmit");
		setActionForm(form);
		actionPerform();

		verifyNoActionErrors();
		verifyForward("success");
		assertNotNull(request.getSession().getAttribute("UserSession"));

		// Verify transparent upgrade to PBKDF2-HMAC-SHA256 in DB
		String upgradedHash = AccountDao.getInstance().get("legacy_user").getPassword();
		assertTrue("Password should be transparently upgraded to PBKDF2, actual=" + upgradedHash,
				upgradedHash.startsWith("$pbkdf2-sha256$"));

		// Second login with same password against upgraded PBKDF2 hash
		resetRequestForNextAction("/logonSubmit");
		LogonForm secondForm = new LogonForm();
		secondForm.setUserId("legacy_user");
		secondForm.setPassword(rawPassword);
		setActionForm(secondForm);
		actionPerform();

		verifyNoActionErrors();
		verifyForward("success");
	}

	public void testGetTopTitleInfoReturnsDynamicSystemVersionAndCopyrightYearAndFallbacks() throws Exception {
		ProjectObject project = createDbProject("TITLE_PROJ", "Title Project");
		AccountObject member = createProjectMember("allen", "Allen Huang", "Pass1234!", project, RoleEnum.ScrumMaster);

		String prevVersion = System.getProperty("System_Version");
		String prevYear = System.getProperty("System_Copyright_Year");
		try {
			// 1. Dynamic properties loaded (as initialized by InitialPlugIn from SystemVersion.properties)
			System.setProperty("System_Version", "ezScrum v1.8.0");
			System.setProperty("System_Copyright_Year", "2009-2026");

			loginSession(member);
			setRequestPathInfo("/GetTopTitleInfo");
			request.setHeader("Referer", "?PID=" + project.getName());
			actionPerform();

			verifyNoActionErrors();
			JSONObject json = new JSONObject(response.getWriterBuffer().toString());
			assertEquals("ezScrum v1.8.0", json.getString("SystemVersion"));
			assertEquals("2009-2026", json.getString("SystemCopyrightYear"));
			assertEquals("TITLE_PROJ", json.getString("ProjectName"));
			assertEquals("allen(Allen Huang)", json.getString("UserName"));

			// 2. Fallback defaults when system properties are missing
			System.clearProperty("System_Version");
			System.clearProperty("System_Copyright_Year");

			resetRequestForNextAction("/GetTopTitleInfo");
			request.setHeader("Referer", "?PID=" + project.getName());
			actionPerform();

			verifyNoActionErrors();
			JSONObject fallbackJson = new JSONObject(response.getWriterBuffer().toString());
			assertEquals("ezScrum", fallbackJson.getString("SystemVersion"));
			assertEquals("2009-2026", fallbackJson.getString("SystemCopyrightYear"));
		} finally {
			if (prevVersion != null) {
				System.setProperty("System_Version", prevVersion);
			} else {
				System.clearProperty("System_Version");
			}
			if (prevYear != null) {
				System.setProperty("System_Copyright_Year", prevYear);
			} else {
				System.clearProperty("System_Copyright_Year");
			}
		}
	}
}
