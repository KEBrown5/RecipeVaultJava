package com.kbrown.RecipeVault.controllers;

import org.apache.catalina.connector.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.domain.CreateTagRequest;
import com.kbrown.RecipeVault.domain.UpdateTagRequest;
import com.kbrown.RecipeVault.domain.dtos.tagDtos.TagDto;
import com.kbrown.RecipeVault.domain.entities.Tag;
import com.kbrown.RecipeVault.mappers.TagMapper;
import com.kbrown.RecipeVault.repositories.TagRepository;
import com.kbrown.RecipeVault.services.TagService;

import jakarta.transaction.Transactional;

@RestController 
@CrossOrigin 
@RequestMapping(path = "/api/v1/tags")
public class TagController {
    private final TagService tagService;
    private final TagMapper tagMapper;

    public TagController(TagService tagService, TagMapper tagMapper) {
        this.tagService = tagService;
        this.tagMapper = tagMapper;
    }

    @PostMapping 
    @Transactional 
    public ResponseEntity<TagDto> createTag(@RequestAttribute UUID userId, @RequestBody TagDto dto) {
        CreateTagRequest createTagRequest = tagMapper.fromTagDto(dto);
        Tag tag = tagService.createTagForUser(userId, createTagRequest);
        TagDto responseDto = tagMapper.toTagDto(tag);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Transactional
    @PutMapping(path = "/{id}")
    public ResponseEntity<TagDto> updateTag(@RequestAttribute UUID userId, @PathVariable UUID id, @RequestBody TagDto dto) {
        UpdateTagRequest updateTagRequest = tagMapper.fromUpdateTagRequestDto(dto);
        Tag tag = tagService.updateTagForUser(userId, id, updateTagRequest);
        TagDto responseDto = tagMapper.toTagDto(tag);
        return ResponseEntity.ok(responseDto);
    }
    
    @Transactional
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deleteTag(@RequestAttribute UUID userId, @PathVariable UUID id) {
        tagService.deleteTagForUser(userId, id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping 
    public ResponseEntity<Page<TagDto>> getTags(@RequestAttribute UUID userId, Pageable pageable) {
        Page<Tag> tags = tagService.getTagsForUser(userId, pageable);

        return ResponseEntity.ok(tags.map(tagMapper::toTagDto));
    }
}
