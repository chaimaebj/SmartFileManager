package com.smartfilemanager.core.rules;

import com.smartfilemanager.core.models.FileItem;

import java.util.Comparator;
import java.util.List;

public class FileSorter {

    public static void sort(List<FileItem> items, SortType type, boolean ascending) {
        Comparator<FileItem> comparator = switch (type) {
            case NAME -> FileItem.BY_NAME;
            case SIZE -> FileItem.BY_SIZE;
            case DATE_MODIFIED -> FileItem.BY_DATE;
            case TYPE -> FileItem.BY_TYPE;
        };

        if (!ascending) {
            comparator = comparator.reversed();
        }

        items.sort(comparator);
    }
}
