package com.kbrown.RecipeVault.controllers;

import java.time.Duration;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kbrown.RecipeVault.exceptions.ImageStorageException;
import com.kbrown.RecipeVault.services.ImageStorageService;
import com.kbrown.RecipeVault.services.RecipeService;
import com.kbrown.RecipeVault.services.impl.LocalImageStorageService;

// Serves uploaded recipe images. The route is open to logged-out visitors, but an image is
// only returned if its recipe is viewable: the user's own, or published and public
@RestController
@CrossOrigin
@RequestMapping(path = "/api/v1/images")
public class ImageController {
    private final ImageStorageService imageStorageService;
    private final RecipeService recipeService;

    public ImageController(ImageStorageService imageStorageService, RecipeService recipeService) {
        this.imageStorageService = imageStorageService;
        this.recipeService = recipeService;
    }

    // userId is absent for logged-out visitors (or an invalid token)
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename, @RequestAttribute(required = false) UUID userId) {
        // 404 rather than 403, so a hidden image looks the same as one that doesn't exist
        if (!recipeService.canViewImage(userId, LocalImageStorageService.URL_PREFIX + filename)) {
            return ResponseEntity.notFound().build();
        }

        Resource image;

        try {
            image = imageStorageService.load(filename);
        } catch (ImageStorageException ex) {
            return ResponseEntity.notFound().build();
        }

        MediaType type = MediaTypeFactory.getMediaType(image).orElse(MediaType.APPLICATION_OCTET_STREAM);

        // File names are random UUIDs and never reused, so browsers can cache them for a long time.
        // Private so shared caches (proxies, CDNs) never store an image and serve it to someone else
        return ResponseEntity.ok()
            .contentType(type)
            .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
            .body(image);
    }
}
