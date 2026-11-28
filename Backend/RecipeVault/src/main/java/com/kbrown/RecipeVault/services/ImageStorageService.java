package com.kbrown.RecipeVault.services;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
    // Saves the image and returns the URL path it can be fetched from (e.g. /api/v1/images/abc.png)
    String store(MultipartFile image);

    // Loads a stored image by its file name
    Resource load(String filename);

    // Deletes the image behind a URL returned by store(). Does nothing if it doesn't exist
    void deleteByUrl(String imageUrl);
}
