package ntut.csie.ezScrum.test;

import ntut.csie.ezScrum.dao.AccountDaoTest;
import ntut.csie.ezScrum.dao.HistoryDaoTest;
import ntut.csie.ezScrum.dao.ProjectDaoTest;
import ntut.csie.ezScrum.dao.SerialNumberDAOTest;
import ntut.csie.ezScrum.dao.SprintDaoTest;
import ntut.csie.ezScrum.dao.StoryDaoTest;
import ntut.csie.ezScrum.dao.TagDaoTest;
import ntut.csie.ezScrum.dao.TaskDaoTest;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

@RunWith(Suite.class)
@SuiteClasses({
	// dao
	AccountDaoTest.class, 
	HistoryDaoTest.class,
	ProjectDaoTest.class,
	SerialNumberDAOTest.class,
	SprintDaoTest.class,
	StoryDaoTest.class,
	TagDaoTest.class,
	TaskDaoTest.class
})
public class TestManager {

    @BeforeClass 
    public static void setUpClass() {      
        System.out.println("Master setup");

    }

    @AfterClass public static void tearDownClass() { 
        System.out.println("Master tearDown");
    }

}