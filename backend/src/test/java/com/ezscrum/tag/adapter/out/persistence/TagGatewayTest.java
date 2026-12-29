package com.ezscrum.tag.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.tag.domain.model.TagObject;

class TagGatewayTest extends BaseGatewayTest {

    @Autowired
    private TagGateway tagGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateTag() throws GatewayCheckException {
        final long projectId = 1;
        final String tagName = "TEST_TAG_NAME_1";

        TagObject tag = new TagObject();
        tag.setName(tagName).setProjectId(projectId);

        long id = tagGateway.create(tag);

        TagObject tagFromDB = getTagById(id);
        assertEquals(1, tagFromDB.getObjectId());
        assertEquals(1, tagFromDB.getViewId());
        assertEquals(projectId, tagFromDB.getProjectId());
        assertEquals(tagName, tagFromDB.getName());
        assertTrue(tagFromDB.getCreateTime() > 0);
        assertTrue(tagFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneTag_When_GetTagById() throws GatewayCheckException {
        final long id = 2;
        createTagData();

        TagObject tag = tagGateway.get(id);

        assertNotNull(tag);
        assertEquals(id, tag.getObjectId());
        assertEquals(222, tag.getViewId());
        assertEquals("TEST_TAG_2", tag.getName());
        assertEquals(2, tag.getProjectId());
        assertTrue(tag.getCreateTime() > 0);
        assertTrue(tag.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstTag() throws GatewayCheckException, InterruptedException {
        final long id = 1;
        createTagData();

        String name = "Update_Tag";

        TagObject tag = tagGateway.get(id);
        Thread.sleep(100);
        tag.setName(name);
        boolean result = tagGateway.update(tag);
        assertTrue(result);

        TagObject tagFromDB = tagGateway.get(id);
        assertEquals(id, tagFromDB.getObjectId());
        assertEquals(tag.getViewId(), tagFromDB.getViewId());
        assertEquals(name, tagFromDB.getName());
        assertEquals(tag.getProjectId(), tagFromDB.getProjectId());
        assertEquals(tag.getCreateTime(), tagFromDB.getCreateTime());
        assertTrue(tagFromDB.getUpdateTime() > tag.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneTag() throws GatewayCheckException {
        createTagData();

        boolean result = tagGateway.delete(1);

        assertTrue(result);
        TagObject tag = tagGateway.get(1);
        assertNull(tag);
    }

    @Test
    void Should_GetOneTag_When_GetTagByIdInSpecificProject() throws GatewayCheckException {
        final long projectId = 1;
        final String tagName = "TEST_TAG_3";
        createTagData();

        TagObject tag = tagGateway.getTagByNameInSpecificProject(projectId, tagName);

        assertNotNull(tag);
        assertEquals(projectId, tag.getProjectId());
        assertEquals(tagName, tag.getName());
    }

    @Test
    void Should_GetThreeTags_WhenGetTagInSpecificProject() throws GatewayCheckException {
        create9TagData();
        final long projectId = 2L;

        List<TagObject> tags = tagGateway.getTagsOfProject(projectId);

        assertEquals(3, tags.size());
        assertEquals(2, tags.get(0).getObjectId());
        assertEquals(5, tags.get(1).getObjectId());
        assertEquals(8, tags.get(2).getObjectId());
    }

    @Test
    void Should_GetTwoTags_When_GetTagsInSpecificStory() throws GatewayCheckException {
        final long storyUniqueId = 333L;
        create9TagData();
        createStoryTagRelationData();

        List<TagObject> tags = tagGateway.getTagsOfStory(storyUniqueId);

        assertEquals(2, tags.size());
        assertEquals(3, tags.get(0).getObjectId());
        assertEquals(4, tags.get(1).getObjectId());
    }

    @Test
    void Should_AddSuccess_When_AddTagToStory() throws GatewayCheckException {
        final long projectId = 1;
        final long storyObjectId = 3;
        final long tag1ObjectId = 1;
        final long tag2ObjectId = 3;
        createTagData();

        tagGateway.addTagToStory(storyObjectId, tag1ObjectId, projectId);
        tagGateway.addTagToStory(storyObjectId, tag2ObjectId, projectId);

        List<TagObject> tags = tagGateway.getTagsOfStory(storyObjectId);
        assertEquals(2, tags.size());
        assertEquals(tag1ObjectId, tags.get(0).getObjectId());
        assertEquals(tag2ObjectId, tags.get(1).getObjectId());
    }

    @Test
    void Should_RemoveSuccess_When_RemoveTagById() throws GatewayCheckException {
        create9TagData();
        createStoryTagRelationData();
        final long storyObjectId = 333;
        final long tagObjectId = 4;

        boolean result = tagGateway.removeTagFromStory(storyObjectId, tagObjectId);

        assertTrue(result);
        List<TagObject> tags = tagGateway.getTagsOfStory(storyObjectId);
        assertEquals(1, tags.size());
        assertEquals(3, tags.get(0).getObjectId());
    }
}
