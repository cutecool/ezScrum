package ntut.csie.ezScrum.test;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.AccountDaoTest;
import ntut.csie.ezScrum.dao.HistoryDaoTest;
import ntut.csie.ezScrum.dao.ProjectDaoTest;
import ntut.csie.ezScrum.dao.SprintDaoTest;
import ntut.csie.ezScrum.dao.StoryDaoTest;
import ntut.csie.ezScrum.dao.TagDaoTest;
import ntut.csie.ezScrum.dao.TaskDaoTest;

@RunWith(Suite.class)
@SuiteClasses({
	AccountDaoTest.class, 
	HistoryDaoTest.class,
	ProjectDaoTest.class,
	SprintDaoTest.class,
	StoryDaoTest.class,
	TagDaoTest.class,
	TaskDaoTest.class
})
public class TestManager {
	
	private TestManager() {}
	
	private static final Logger LOGGER = LoggerFactory.getLogger(TestManager.class);

    @BeforeClass 
    public static void setUpClass() {      
    	LOGGER.debug("Master setup");
    }

    @AfterClass
    public static void tearDownClass() { 
    	LOGGER.debug("Master tearDown");
    }
}