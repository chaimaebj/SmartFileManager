package com.smartfilemanager.core.rules;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.smartfilemanager.core.filemanagement.FileCategorizer;
import com.smartfilemanager.core.models.FileItem;

public class FilterEngine {
	FileCategorizer fileCategorizer=new FileCategorizer();
    public List<FileItem> filterByExtension(List<FileItem> files, String ext) {
        return files.stream()
            .filter(f -> f.getExtension().equalsIgnoreCase(ext))
            .collect(Collectors.toList());
    }

    public List<FileItem> filterBySize(List<FileItem> files, long min, long max) {
        return files.stream()
            .filter(f -> f.getSize() >= min && f.getSize() <= max)
            .collect(Collectors.toList());
    }

    public List<FileItem> filterByDate(List<FileItem> files, LocalDateTime from, LocalDateTime to) {
        return files.stream()
            .filter(f -> !f.getLastModified().isBefore(from)
                      && !f.getLastModified().isAfter(to))
            .collect(Collectors.toList());
    }
    public List<FileItem> applyFilters(
            List<FileItem> files,
            String ext,
            Long minSize,
            Long maxSize) {

        Stream<FileItem> stream = files.stream();

        if (ext != null)
            stream = stream.filter(f -> f.getExtension().equalsIgnoreCase(ext));

        if (minSize != null && maxSize != null)
            stream = stream.filter(f -> f.getSize() >= minSize && f.getSize() <= maxSize);

        return stream.collect(Collectors.toList());
    }

    public List<FileItem> filterModifiedToday(List<FileItem> files) {
        LocalDate today = LocalDate.now();

        return files.stream()
                .filter(f -> f.getLastModified().toLocalDate().equals(today))
                .collect(Collectors.toList());
    }
    
    public List<FileItem> filterByCategory(List<FileItem> files, String category) {
        List<FileItem> filtered = new ArrayList<>();
        
        for (FileItem file : files) {
            if (fileCategorizer.getCategoryForFile(file).equals(category)) {
                filtered.add(file);
            }
        }
        
        return filtered;
    }

    
}
