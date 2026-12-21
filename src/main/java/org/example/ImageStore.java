package org.example;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

// copies the chosen photo into the "photos" folder of the project
public class ImageStore {

    private static final String FOLDER = "photos";
    private static final long MAX_SIZE = 5 * 1024 * 1024;   // 5 MB

    // returns the error message, or null if the photo is ok
    public static String checkPhoto(File file) {
        if (file == null || !file.exists()) {
            return "The selected photo does not exist";
        }
        String ext = getExtension(file);
        if (!ext.equals("png") && !ext.equals("jpg") && !ext.equals("jpeg")
                && !ext.equals("gif") && !ext.equals("bmp")) {
            return "Photo must be PNG, JPG, GIF or BMP";
        }
        if (file.length() > MAX_SIZE) {
            return "Photo must be smaller than 5 MB";
        }
        return null;
    }

    // copies the photo and returns its new path, ex: "photos/3f2a....jpg"
    public static String save(File file) throws IOException {
        File folder = new File(FOLDER);
        folder.mkdirs();
        // random name so two photos with the same name don't replace each other
        File target = new File(folder, UUID.randomUUID() + "." + getExtension(file));
        Files.copy(file.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return FOLDER + "/" + target.getName();
    }

    // returns a URL that javafx Image can open, or null if there is no photo
    public static String toUrl(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        return file.toURI().toString();
    }

    private static String getExtension(File file) {
        String name = file.getName().toLowerCase();
        return name.substring(name.lastIndexOf('.') + 1);
    }
}