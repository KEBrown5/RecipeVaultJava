package com.kbrown.RecipeVault.controllers;

import java.time.Duration;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.exceptions.ImageStorageException;
import com.kbrown.RecipeVault.services.ImageStorageService;

// Serves uploaded recipe images. Public so <img> tags can load them without a token
@RestController
@CrossOrigin
@RequestMapping(path = "/api/v1/images")
public class ImageController {
    private final ImageStorageService imageStorageService;

    public ImageController(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        Resource image;

        try {
            image = imageStorageService.load(filename);
        } catch (ImageStorageException ex) {
            return ResponseEntity.notFound().build();
        }

        MediaType type = MediaTypeFactory.getMediaType(image).orElse(MediaType.APPLICATION_OCTET_STREAM);

        // File names are random UUIDs and never reused, so browsers can cache them for a long time
        return ResponseEntity.ok()
            .contentType(type)
            .cacheControl(CacheControl.maxAge(Duration.ofDays(30)))
            .body(image);
    }
}
