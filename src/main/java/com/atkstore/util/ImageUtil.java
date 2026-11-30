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

    private ImageUtil() {
    }

    public static Image loadImage(String pathOrFileName) {
        if (pathOrFileName == null || pathOrFileName.isBlank()) {
            return null;
        }
        // 1. Cek sebagai path file langsung (relatif terhadap working dir atau absolut)
        File direct = new File(pathOrFileName);
        if (direct.exists() && direct.isFile()) {
            return new Image(direct.toURI().toString(), true);
        }
        // 2. Cek di folder uploads/barang
        File inBarangDir = new File(DatabaseConfig.PRODUCT_IMAGE_DIR, pathOrFileName);
        if (inBarangDir.exists() && inBarangDir.isFile()) {
            return new Image(inBarangDir.toURI().toString(), true);
        }
        // 3. Cek di folder uploads/bukti_transfer
        File inUploadDir = new File(DatabaseConfig.UPLOAD_DIR, pathOrFileName);
        if (inUploadDir.exists() && inUploadDir.isFile()) {
            return new Image(inUploadDir.toURI().toString(), true);
        }
        // 4. Cek di classpath resources
        URL resource = ImageUtil.class.getResource("/com/atkstore/images/" + pathOrFileName);
        if (resource != null) {
            return new Image(resource.toExternalForm(), true);
        }
        return null;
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
