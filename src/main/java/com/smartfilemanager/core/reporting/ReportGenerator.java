package com.smartfilemanager.core.reporting;

import com.smartfilemanager.core.models.FileItem;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportGenerator {

    public ReportData generate(List<FileItem> files) {
        ReportData data = new ReportData();

        data.totalFiles = (int) files.stream().filter(f -> !f.isDirectory()).count();
        data.totalFolders = (int) files.stream().filter(FileItem::isDirectory).count();

        data.totalSize = files.stream()
                .filter(f -> !f.isDirectory())
                .mapToLong(FileItem::getSize)
                .sum();

        data.filesByExtension = files.stream()
                .filter(f -> !f.isDirectory())
                .collect(Collectors.groupingBy(
                        FileItem::getExtension,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        data.sizeByExtension = files.stream()
                .filter(f -> !f.isDirectory())
                .collect(Collectors.groupingBy(
                        FileItem::getExtension,
                        Collectors.summingLong(FileItem::getSize)
                ));

        return data;
    }
}
