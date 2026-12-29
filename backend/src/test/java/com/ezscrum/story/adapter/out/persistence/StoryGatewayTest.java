package com.ezscrum.story.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.domain.model.StoryObject;

class StoryGatewayTest extends BaseGatewayTest {

    @Autowired
    private StoryGateway storyGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateStory() throws GatewayCheckException {
        final long projectId = 1;
        final Long sprintId = 1L;
        final String storyName = "TEST_STORY";
        final String storyNote = "TEST_NOTE";
        final int estimation = 13;
        final int importance = 99;
        final int value = 99;

        StoryObject story = new StoryObject();
        story.setProjectId(projectId)
                .setSprintId(sprintId)
                .setName(storyName)
                .setNotes(storyNote)
                .setEstimate(estimation)
                .setImportance(importance)
                .setValue(value);

        long id = storyGateway.create(story);

        StoryObject storyFromDB = getStoryById(id);
        Objects.requireNonNull(storyFromDB);
        assertEquals(1, storyFromDB.getId());
        assertEquals(1, storyFromDB.getStoryId());
        assertEquals(projectId, storyFromDB.getProjectId());
        assertEquals(storyName, storyFromDB.getName());
        assertEquals(StoryObject.STATUS_UNCHECK, storyFromDB.getStatus());
        assertEquals(storyNote, storyFromDB.getNotes());
        assertEquals(sprintId, storyFromDB.getSprintId());
        assertEquals(estimation, storyFromDB.getEstimate());
        assertEquals(importance, storyFromDB.getImportance());
        assertEquals(value, storyFromDB.getValue());
        assertTrue(storyFromDB.getCreateTime() > 0);
        assertTrue(storyFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneStory_When_GetStoryById() throws GatewayCheckException {
        final long id = 2;
        createStoryData();

        StoryObject story = storyGateway.get(id);

        assertNotNull(story);
        assertEquals(id, story.getId());
        assertEquals(222, story.getStoryId());
        assertEquals("TEST_STORY_2", story.getName());
        assertEquals(8, story.getEstimate());
        assertEquals(98, story.getImportance());
        assertEquals(80, story.getValue());
        assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());
        assertEquals("TEST_NOTE", story.getNotes());
        assertEquals("TEST_DEMO", story.getHowToDemo());
        assertEquals(2, story.getProjectId());
        assertNull(story.getSprintId());
        assertTrue(story.getCreateTime() > 0);
        assertTrue(story.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstStory() throws GatewayCheckException, InterruptedException {
        final long id = 1;
        createStoryData();

        final String name = "Update_Story";
        final String note = "Update_Note";
        final int estimation = 20;
        final int importance = 50;
        final int value = 10;
        final int status = StoryObject.STATUS_DONE;
        final Long sprintId = 35L;

        StoryObject story = storyGateway.get(id);
        Thread.sleep(100);
        story.setName(name)
                .setNotes(note)
                .setEstimate(estimation)
                .setImportance(importance)
                .setValue(value)
                .setStatus(status)
                .setSprintId(sprintId);
        boolean result = storyGateway.update(story);
        assertTrue(result);

        StoryObject storyFromDB = storyGateway.get(id);
        assertEquals(id, storyFromDB.getId());
        assertEquals(111, storyFromDB.getStoryId());
        assertEquals(name, storyFromDB.getName());
        assertEquals(note, storyFromDB.getNotes());
        assertEquals(estimation, storyFromDB.getEstimate());
        assertEquals(importance, storyFromDB.getImportance());
        assertEquals(value, storyFromDB.getValue());
        assertEquals(StoryObject.STATUS_DONE, storyFromDB.getStatus());
        assertEquals(story.getProjectId(), storyFromDB.getProjectId());
        assertEquals(sprintId, storyFromDB.getSprintId());
        assertEquals(story.getCreateTime(), storyFromDB.getCreateTime());
        assertTrue(storyFromDB.getUpdateTime() > story.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneStory() throws GatewayCheckException {
        createStoryData();

        boolean result = storyGateway.delete(1);

        assertTrue(result);
        StoryObject story = storyGateway.get(1);
        assertNull(story);
    }

    @Test
    void Should_GetThreeStories_WhenGetStoryInSpecificSprint() throws GatewayCheckException {
        create9StoryData();
        final long sprintId = 1L;

        List<StoryObject> stories = storyGateway.getStoriesBySprintId(sprintId);

        assertEquals(3, stories.size());
        assertEquals(1, stories.get(0).getId());
        assertEquals(3, stories.get(1).getId());
        assertEquals(9, stories.get(2).getId());
    }

    @Test
    void Should_GetTwoStories_WhenGetStoriesWithoutSprint() throws GatewayCheckException {
        create9StoryData();
        final long projectId = 1;

        List<StoryObject> stories = storyGateway.getStoriesWithoutSprint(projectId);

        assertEquals(2, stories.size());
        assertEquals(2, stories.get(0).getId());
        assertEquals(8, stories.get(1).getId());
    }

    @Test
    void Should_GetSixStories_WhenGetStoryByProjectId() throws GatewayCheckException {
        create9StoryData();
        final long projectId = 1;

        List<StoryObject> stories = storyGateway.getStoriesByProjectId(projectId);

        assertEquals(6, stories.size());
        assertEquals(1, stories.get(0).getId());
        assertEquals(2, stories.get(1).getId());
        assertEquals(3, stories.get(2).getId());
        assertEquals(7, stories.get(3).getId());
        assertEquals(8, stories.get(4).getId());
        assertEquals(9, stories.get(5).getId());
    }
}
