package com.smartfilemanager.core.reporting;

import java.util.Map;

public class ReportData {

    public int totalFiles;
    public int totalFolders;
    public long totalSize;

    public Map<String, Integer> filesByExtension;
    public Map<String, Long> sizeByExtension;

}
