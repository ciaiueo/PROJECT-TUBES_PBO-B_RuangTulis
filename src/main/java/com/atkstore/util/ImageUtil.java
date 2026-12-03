package com.atkstore.util;

import com.atkstore.database.DatabaseConfig;
import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Utilitas untuk memuat dan menyimpan gambar barang serta bukti transfer.
 */
public final class ImageUtil {

    public static final String FALLBACK_PRODUCT_IMAGE = "/images/fallback-atk.jpg";
    private static final String IMAGES_DIR = "images";

    private ImageUtil() {
    }

    /**
     * Memuat gambar produk dan otomatis memakai gambar fallback jika tidak ditemukan.
     */
    public static Image loadProductImage(String pathOrFileName) {
        Image image = loadImage(pathOrFileName);
        if (image != null) {
            return image;
        }
        return loadImage(FALLBACK_PRODUCT_IMAGE);
    }

    public static Image loadImage(String pathOrFileName) {
        if (pathOrFileName == null || pathOrFileName.isBlank()) {
            return null;
        }
        String normalized = pathOrFileName.trim().replace('\\', '/');

        // 1. Cek langsung sebagai resource classpath (misalnya /images/buku-tulis.jpg)
        if (normalized.startsWith("/")) {
            Image directResource = tryLoadFromUrl(ImageUtil.class.getResource(normalized));
            if (directResource != null) {
                return directResource;
            }
        }

        // 2. Cek path relatif di folder images/ atau resource /images/
        String imageRelative = stripImagesPrefix(normalized);
        if (imageRelative != null) {
            Image fromImagesResource = tryLoadFromUrl(ImageUtil.class.getResource("/images/" + imageRelative));
            if (fromImagesResource != null) {
                return fromImagesResource;
            }
            Image fromImagesDir = tryLoadFromFile(new File(IMAGES_DIR, imageRelative));
            if (fromImagesDir != null) {
                return fromImagesDir;
            }
        }

        // 3. Cek sebagai path file langsung (relatif terhadap working dir atau absolut)
        Image directFile = tryLoadFromFile(new File(pathOrFileName.trim()));
        if (directFile != null) {
            return directFile;
        }

        // 4. Cek di folder uploads/barang
        Image inBarangDir = tryLoadFromFile(new File(DatabaseConfig.PRODUCT_IMAGE_DIR, normalized));
        if (inBarangDir != null) {
            return inBarangDir;
        }

        // 5. Cek di folder uploads/bukti_transfer
        Image inUploadDir = tryLoadFromFile(new File(DatabaseConfig.UPLOAD_DIR, normalized));
        if (inUploadDir != null) {
            return inUploadDir;
        }

        // 6. Cek jika hanya nama file yang disimpan (di /images/, folder images/, atau legacy /com/atkstore/images/)
        Image inClasspathImages = tryLoadFromUrl(ImageUtil.class.getResource("/images/" + normalized));
        if (inClasspathImages != null) {
            return inClasspathImages;
        }
        Image inRootImages = tryLoadFromFile(new File(IMAGES_DIR, normalized));
        if (inRootImages != null) {
            return inRootImages;
        }
        return tryLoadFromUrl(ImageUtil.class.getResource("/com/atkstore/images/" + normalized));
    }

    private static String stripImagesPrefix(String normalizedPath) {
        if (normalizedPath.startsWith("/images/")) {
            return normalizedPath.substring("/images/".length());
        }
        if (normalizedPath.startsWith("images/")) {
            return normalizedPath.substring("images/".length());
        }
        return null;
    }

    private static Image tryLoadFromFile(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return null;
        }
        return tryLoadFromUri(file.toURI().toString());
    }

    private static Image tryLoadFromUrl(URL resource) {
        if (resource == null) {
            return null;
        }
        return tryLoadFromUri(resource.toExternalForm());
    }

    private static Image tryLoadFromUri(String uri) {
        try {
            Image image = new Image(uri, false);
            return (!image.isError() && image.getWidth() > 0) ? image : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String copyToDirectory(File sourceFile, String targetDir) throws IOException {
        Path dirPath = Paths.get(targetDir);
        Files.createDirectories(dirPath);
        String uniqueName = System.currentTimeMillis() + "_" + sourceFile.getName().replaceAll("\\s+", "_");
        Path targetPath = dirPath.resolve(uniqueName);
        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return targetDir + "/" + uniqueName;
    }
}
