package com.kbrown.RecipeVault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.domain.entities.User;
import com.kbrown.RecipeVault.exceptions.TagException;
import com.kbrown.RecipeVault.exceptions.TagNotFoundException;
import com.kbrown.RecipeVault.exceptions.UserNotFoundException;

class TagServiceIntegrationTest extends AbstractIntegrationTest {

    // ---------------------------------------------------------------- createTagForUser

    @Test
    void createTag_normalizesNameAndSetsOwner() {
        User user = persistUser("owner", "owner@example.com");

        Tag tag = tagService.createTagForUser(user.getId(), new CreateTagRequest("  Vegan Dinner  "));
        flushAndClear();

        Tag fetched = tagRepository.findById(tag.getId()).orElseThrow();
        assertEquals("vegan dinner", fetched.getName());
        assertEquals(user.getId(), fetched.getOwner().getId());
    }

    @Test
    void createTag_duplicateNameIgnoringCase_throws() {
        User user = persistUser("owner", "owner@example.com");
        createTag(user, "vegan");
        flushAndClear();

        assertThrows(TagException.class, () -> createTag(user, "VEGAN "));
    }

    @Test
    void createTag_sameNameForDifferentUsers_isAllowed() {
        User alice = persistUser("alice", "alice@example.com");
        User bob = persistUser("bob", "bob@example.com");

        UUID aliceTag = createTag(alice, "vegan");
        UUID bobTag = createTag(bob, "vegan");
        flushAndClear();

        assertTrue(tagRepository.findById(aliceTag).isPresent());
        assertTrue(tagRepository.findById(bobTag).isPresent());
    }

    @Test
    void createTag_blankOrNullName_throws() {
        User user = persistUser("owner", "owner@example.com");

        assertThrows(TagException.class, () -> tagService.createTagForUser(user.getId(), new CreateTagRequest("   ")));
        assertThrows(TagException.class, () -> tagService.createTagForUser(user.getId(), new CreateTagRequest(null)));
    }

    @Test
    void createTag_unknownUser_throwsUserNotFound() {
        assertThrows(UserNotFoundException.class,
            () -> tagService.createTagForUser(UUID.randomUUID(), new CreateTagRequest("vegan")));
    }

    // ---------------------------------------------------------------- getTagsForUser

    @Test
    void getTagsForUser_returnsOnlyThatUsersTags() {
        User alice = persistUser("alice", "alice@example.com");
        User bob = persistUser("bob", "bob@example.com");
        createTag(alice, "one");
        createTag(alice, "two");
        createTag(bob, "three");
        flushAndClear();

        Set<String> names = tagService.getTagsForUser(alice.getId(), PageRequest.of(0, 10)).stream()
            .map(Tag::getName).collect(Collectors.toSet());
        assertEquals(Set.of("one", "two"), names);
    }

    @Test
    void getTagsForUser_isPaged() {
        User user = persistUser("owner", "owner@example.com");
        createTag(user, "one");
        createTag(user, "two");
        createTag(user, "three");
        flushAndClear();

        Page<Tag> page = tagService.getTagsForUser(user.getId(), PageRequest.of(0, 2));
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    // ---------------------------------------------------------------- getTagsForUserByIds

    @Test
    void getTagsByIds_nullOrEmpty_returnsEmptySet() {
        User user = persistUser("owner", "owner@example.com");

        assertTrue(tagService.getTagsForUserByIds(user.getId(), null).isEmpty());
        assertTrue(tagService.getTagsForUserByIds(user.getId(), Set.of()).isEmpty());
    }

    @Test
    void getTagsByIds_returnsRequestedOwnTags() {
        User user = persistUser("owner", "owner@example.com");
        UUID one = createTag(user, "one");
        UUID two = createTag(user, "two");
        createTag(user, "three");
        flushAndClear();

        Set<UUID> ids = tagService.getTagsForUserByIds(user.getId(), Set.of(one, two)).stream()
            .map(Tag::getId).collect(Collectors.toSet());
        assertEquals(Set.of(one, two), ids);
    }

    @Test
    void getTagsByIds_withAnotherUsersTag_throwsTagNotFound() {
        User alice = persistUser("alice", "alice@example.com");
        User bob = persistUser("bob", "bob@example.com");
        UUID aliceTag = createTag(alice, "mine");
        UUID bobTag = createTag(bob, "theirs");
        flushAndClear();

        Set<UUID> ids = new HashSet<>(Set.of(aliceTag, bobTag));
        assertThrows(TagNotFoundException.class, () -> tagService.getTagsForUserByIds(alice.getId(), ids));
    }

    @Test
    void getTagsByIds_withUnknownId_throwsTagNotFound() {
        User user = persistUser("owner", "owner@example.com");
        UUID real = createTag(user, "real");
        flushAndClear();

        Set<UUID> ids = Set.of(real, UUID.randomUUID());
        assertThrows(TagNotFoundException.class, () -> tagService.getTagsForUserByIds(user.getId(), ids));
    }
}
