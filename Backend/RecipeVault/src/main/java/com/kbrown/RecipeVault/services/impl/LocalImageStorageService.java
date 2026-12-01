package com.kbrown.RecipeVault.services.impl;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.kbrown.RecipeVault.exceptions.ImageStorageException;
import com.kbrown.RecipeVault.services.ImageStorageService;

// Stores uploaded images in a folder on disk (configured by app.image-dir).
// Can be swapped for a cloud storage implementation later without changing callers.
@Service
public class LocalImageStorageService implements ImageStorageService {
    public static final String URL_PREFIX = "/api/v1/images/";

    // Only these types are accepted; the file extension is chosen from the type,
    // never from the user's original file name
    private static final Map<String, String> ALLOWED_TYPES = Map.of(
        "image/jpeg", ".jpg",
        "image/png", ".png",
        "image/webp", ".webp",
        "image/gif", ".gif"
    );

    private final Path rootDir;

    public LocalImageStorageService(@Value("${app.image-dir}") String imageDir) {
        this.rootDir = Path.of(imageDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(rootDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create image directory: " + rootDir, ex);
        }
    }

    @Override
    public String store(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ImageStorageException("Image file is empty");
        }

        // Map.of() throws on a null key, so a missing content type is checked first
        String contentType = image.getContentType();
        String extension = contentType == null ? null : ALLOWED_TYPES.get(contentType);

        if (extension == null) {
            throw new ImageStorageException("Image must be a JPEG, PNG, WebP, or GIF");
        }

        String filename = UUID.randomUUID() + extension;
        Path destination = rootDir.resolve(filename);

        try (InputStream in = image.getInputStream()) {
            Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ImageStorageException("Failed to save image", ex);
        }

        return URL_PREFIX + filename;
    }

    @Override
    public Resource load(String filename) {
        Path file = resolveSafely(filename);

        try {
            Resource resource = new UrlResource(file.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ImageStorageException("Image not found");
            }

            return resource;
        } catch (MalformedURLException ex) {
            throw new ImageStorageException("Image not found", ex);
        }
    }

    @Override
    public void deleteByUrl(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(URL_PREFIX)) {
            return;
        }

        try {
            Files.deleteIfExists(resolveSafely(imageUrl.substring(URL_PREFIX.length())));
        } catch (IOException ex) {
            // Not fatal - leaves an unused file behind
            System.out.println("Failed to delete image " + imageUrl + ": " + ex);
        }
    }

    // Prevents requests like "../../secret.txt" from reading files outside the image folder
    private Path resolveSafely(String filename) {
        Path file = rootDir.resolve(filename).normalize();

        if (!file.getParent().equals(rootDir)) {
            throw new ImageStorageException("Image not found");
        }

        return file;
    }
}
