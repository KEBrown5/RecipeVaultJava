package com.kbrown.RecipeVault;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import com.kbrown.RecipeVault.exceptions.ImageStorageException;
import com.kbrown.RecipeVault.services.impl.LocalImageStorageService;

/**
 * Tests image storage against a real (temporary) folder on disk. It doesn't touch the
 * database, so it runs without Spring or Docker.
 */
class LocalImageStorageServiceTest {

    private static final byte[] PNG_BYTES = {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3};

    @TempDir Path tempDir;
    Path imageDir;
    LocalImageStorageService storage;

    @BeforeEach
    void setUp() {
        imageDir = tempDir.resolve("images");
        storage = new LocalImageStorageService(imageDir.toString());
    }

    private static MockMultipartFile image(String contentType, byte[] bytes) {
        return new MockMultipartFile("image", "original-name.whatever", contentType, bytes);
    }

    private static String filenameOf(String url) {
        return url.substring(LocalImageStorageService.URL_PREFIX.length());
    }

    @Test
    void constructor_createsImageDirectory() {
        assertTrue(Files.isDirectory(imageDir));
    }

    @Test
    void store_savesFileAndReturnsUrlWithExtensionFromContentType() throws IOException {
        String url = storage.store(image("image/png", PNG_BYTES));

        assertTrue(url.startsWith(LocalImageStorageService.URL_PREFIX));
        assertTrue(url.endsWith(".png"), "Extension comes from the content type, not the original file name");
        assertArrayEquals(PNG_BYTES, Files.readAllBytes(imageDir.resolve(filenameOf(url))));
    }

    @Test
    void store_givesEveryUploadAUniqueName() {
        String first = storage.store(image("image/jpeg", PNG_BYTES));
        String second = storage.store(image("image/jpeg", PNG_BYTES));

        assertFalse(first.equals(second));
    }

    @Test
    void store_rejectsEmptyOrMissingFile() {
        assertThrows(ImageStorageException.class, () -> storage.store(null));
        assertThrows(ImageStorageException.class, () -> storage.store(image("image/png", new byte[0])));
    }

    @Test
    void store_rejectsUnsupportedContentType() {
        assertThrows(ImageStorageException.class, () -> storage.store(image("text/html", PNG_BYTES)));
        assertThrows(ImageStorageException.class, () -> storage.store(image(null, PNG_BYTES)));
    }

    @Test
    void load_returnsStoredImage() throws IOException {
        String url = storage.store(image("image/webp", PNG_BYTES));

        Resource resource = storage.load(filenameOf(url));

        assertTrue(resource.exists());
        assertArrayEquals(PNG_BYTES, resource.getContentAsByteArray());
    }

    @Test
    void load_missingFile_throws() {
        assertThrows(ImageStorageException.class, () -> storage.load("missing.png"));
    }

    @Test
    void load_pathTraversal_isBlocked() throws IOException {
        Files.writeString(tempDir.resolve("secret.txt"), "secret");

        assertThrows(ImageStorageException.class, () -> storage.load("../secret.txt"));
    }

    @Test
    void deleteByUrl_removesStoredFile() {
        String url = storage.store(image("image/gif", PNG_BYTES));
        Path file = imageDir.resolve(filenameOf(url));

        storage.deleteByUrl(url);

        assertFalse(Files.exists(file));
    }

    @Test
    void deleteByUrl_ignoresNullForeignAndMissingUrls() {
        assertDoesNotThrow(() -> storage.deleteByUrl(null));
        assertDoesNotThrow(() -> storage.deleteByUrl("https://example.com/pic.png"));
        assertDoesNotThrow(() -> storage.deleteByUrl(LocalImageStorageService.URL_PREFIX + "missing.png"));
    }

    @Test
    void deleteByUrl_pathTraversal_doesNotDeleteOutsideFiles() throws IOException {
        Path outside = Files.writeString(tempDir.resolve("keep.txt"), "keep");

        assertThrows(ImageStorageException.class,
            () -> storage.deleteByUrl(LocalImageStorageService.URL_PREFIX + "../keep.txt"));
        assertTrue(Files.exists(outside));
    }
}
