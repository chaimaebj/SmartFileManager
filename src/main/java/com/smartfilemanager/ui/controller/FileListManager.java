package com.smartfilemanager.ui.controller;

import com.smartfilemanager.core.filemanagement.FileScanner;
import com.smartfilemanager.core.models.FileItem;
import com.smartfilemanager.core.rules.FilterEngine;
import com.smartfilemanager.core.rules.SearchEngine;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class FileListManager {

    private final FileScanner scanner = new FileScanner();
    private final SearchEngine searchEngine = new SearchEngine();
    private final FilterEngine filterEngine = new FilterEngine();

    private List<FileItem> currentFiles;

    public ObservableList<FileItem> loadFolder(Path dir) {
        currentFiles = scanner.scanFolder(dir);
        return FXCollections.observableArrayList(currentFiles);
    }

    public ObservableList<FileItem> applySearchAndFilters(
            String query,
            String extension,
            Long minSize,
            Long maxSize,
            boolean modifiedToday,
            String category
    ) {
        List<FileItem> result = currentFiles;

        // 🔍 Search
        if (query != null && !query.isBlank()) {
            result = searchEngine.searchByName(result, query);
        }

        // 🧰 Filters
        if (extension != null) {
            result = filterEngine.filterByExtension(result, extension);
        }

        if (minSize != null && maxSize != null) {
            result = filterEngine.filterBySize(result, minSize, maxSize);
        }
        if(category!=null) {
            result = filterEngine.filterByCategory(result, category);

        }
        if (modifiedToday) {
            result = filterEngine.filterModifiedToday(result);
        }

        return FXCollections.observableArrayList(result);
    }
}
