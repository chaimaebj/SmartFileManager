package com.smartfilemanager.ui.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.smartfilemanager.core.filemanagement.FileCategorizer;
import com.smartfilemanager.core.models.FileItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class FileIconProvider {

    private final Map<String, Image> iconCache = new HashMap<>();

    // 1️⃣ Decide which icon path to use
    public String getIconPath(FileItem item) {
        if (item == null) {
            return "/icons/file.png";
        }

        if (item.isDirectory()) {
            return "/icons/folder.png";
        }

        String extension = item.getExtension();
        if (extension == null || extension.isBlank()) {
            return "/icons/file.png";
        }

        extension = extension.toLowerCase();

        for (Map.Entry<String, Set<String>> entry
                : FileCategorizer.getCategories().entrySet()) {

            if (entry.getValue().contains(extension)) {
                return "/icons/" + entry.getKey().toLowerCase() + "-file.png";
            }
        }

        return "/icons/file.png";
    }

    // 2️⃣ Load + cache the image
    public Image getIconImage(String iconPath) {
        return iconCache.computeIfAbsent(iconPath, path -> {
            try {
                return new Image(getClass().getResource(path).toExternalForm());
            } catch (Exception e) {
                System.err.println("Missing icon: " + path);
                return null;
            }
        });
    }

    // 3️⃣ Create ImageView (ONLY UI code here)
    public ImageView getIcon(FileItem item) {
        ImageView imageView = new ImageView();

        String iconPath = getIconPath(item);
        imageView.setImage(getIconImage(iconPath));

        imageView.setFitWidth(16);
        imageView.setFitHeight(16);
        imageView.setPreserveRatio(true);

        return imageView;
    }
}
