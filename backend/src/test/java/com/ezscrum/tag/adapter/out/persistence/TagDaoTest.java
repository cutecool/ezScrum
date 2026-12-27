package com.ezscrum.tag.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseDaoTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.tag.domain.model.TagObject;

class TagDaoTest extends BaseDaoTest {

    @Autowired
    private TagDao tagDao;

    @BeforeEach
    void setUp() {
        clearAllData();
        createProjectData();
    }

    @Test
    void Should_CreateSuccess_When_CreateTag() throws DaoCheckException {
        final long projectId = 1;
        final String tagName = "TEST_TAG_NAME_1";

        TagObject tag = new TagObject();
        tag.setName(tagName).setProjectId(projectId);

        long id = tagDao.create(tag);

        TagObject tagFromDB = getTagById(id);
        assertEquals(1, tagFromDB.getObjectId());
        assertEquals(1, tagFromDB.getViewId());
        assertEquals(projectId, tagFromDB.getProjectId());
        assertEquals(tagName, tagFromDB.getName());
        assertTrue(tagFromDB.getCreateTime() > 0);
        assertTrue(tagFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneTag_When_GetTagById() throws DaoCheckException {
        final long id = 2;
        createTagData();

        TagObject tag = tagDao.get(id);

        assertNotNull(tag);
        assertEquals(id, tag.getObjectId());
        assertEquals(222, tag.getViewId());
        assertEquals("TEST_TAG_2", tag.getName());
        assertEquals(2, tag.getProjectId());
        assertTrue(tag.getCreateTime() > 0);
        assertTrue(tag.getUpdateTime() > 0);
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstTag() throws DaoCheckException, InterruptedException {
        final long id = 1;
        createTagData();

        String name = "Update_Tag";

        TagObject tag = tagDao.get(id);
        Thread.sleep(100);
        tag.setName(name);
        boolean result = tagDao.update(tag);
        assertTrue(result);

        TagObject tagFromDB = tagDao.get(id);
        assertEquals(id, tagFromDB.getObjectId());
        assertEquals(tag.getViewId(), tagFromDB.getViewId());
        assertEquals(name, tagFromDB.getName());
        assertEquals(tag.getProjectId(), tagFromDB.getProjectId());
        assertEquals(tag.getCreateTime(), tagFromDB.getCreateTime());
        assertTrue(tagFromDB.getUpdateTime() > tag.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneTag() throws DaoCheckException {
        createTagData();

        boolean result = tagDao.delete(1);

        assertTrue(result);
        TagObject tag = tagDao.get(1);
        assertNull(tag);
    }

    @Test
    void Should_GetOneTag_When_GetTagByIdInSpecificProject() throws DaoCheckException {
        final long projectId = 1;
        final String tagName = "TEST_TAG_3";
        createTagData();

        TagObject tag = tagDao.getTagByNameInSpecificProject(projectId, tagName);

        assertNotNull(tag);
        assertEquals(projectId, tag.getProjectId());
        assertEquals(tagName, tag.getName());
    }

    @Test
    void Should_GetThreeTags_WhenGetTagInSpecificProject() throws DaoCheckException {
        create9TagData();
        final long projectId = 2L;

        List<TagObject> tags = tagDao.getTagsOfProject(projectId);

        assertEquals(3, tags.size());
        assertEquals(2, tags.get(0).getObjectId());
        assertEquals(5, tags.get(1).getObjectId());
        assertEquals(8, tags.get(2).getObjectId());
    }

    @Test
    void Should_GetTwoTags_When_GetTagsInSpecificStory() throws DaoCheckException {
        final long storyUniqueId = 333L;
        create9TagData();
        createStoryTagRelationData();

        List<TagObject> tags = tagDao.getTagsOfStory(storyUniqueId);

        assertEquals(2, tags.size());
        assertEquals(3, tags.get(0).getObjectId());
        assertEquals(4, tags.get(1).getObjectId());
    }

    @Test
    void Should_AddSuccess_When_AddTagToStory() throws DaoCheckException {
        final long projectId = 1;
        final long storyObjectId = 3;
        final long tag1ObjectId = 1;
        final long tag2ObjectId = 3;
        createTagData();

        tagDao.addTagToStory(storyObjectId, tag1ObjectId, projectId);
        tagDao.addTagToStory(storyObjectId, tag2ObjectId, projectId);

        List<TagObject> tags = tagDao.getTagsOfStory(storyObjectId);
        assertEquals(2, tags.size());
        assertEquals(tag1ObjectId, tags.get(0).getObjectId());
        assertEquals(tag2ObjectId, tags.get(1).getObjectId());
    }

    @Test
    void Should_RemoveSuccess_When_RemoveTagById() throws DaoCheckException {
        create9TagData();
        createStoryTagRelationData();
        final long storyObjectId = 333;
        final long tagObjectId = 4;

        boolean result = tagDao.removeTagFromStory(storyObjectId, tagObjectId);

        assertTrue(result);
        List<TagObject> tags = tagDao.getTagsOfStory(storyObjectId);
        assertEquals(1, tags.size());
        assertEquals(3, tags.get(0).getObjectId());
    }
}
