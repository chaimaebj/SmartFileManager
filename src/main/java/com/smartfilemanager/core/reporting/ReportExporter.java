package com.smartfilemanager.core.reporting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportExporter {

    public void exportTxt(ReportData data, Path output) throws IOException {

        StringBuilder sb = new StringBuilder();

        sb.append("SMART FILE MANAGER REPORT\n");
        sb.append("=========================\n\n");

        sb.append("Total files: ").append(data.totalFiles).append("\n");
        sb.append("Total folders: ").append(data.totalFolders).append("\n");
        sb.append("Total size: ").append(data.totalSize).append(" bytes\n\n");

        sb.append("Files by extension:\n");
        data.filesByExtension.forEach((ext, count) ->
                sb.append("  .").append(ext).append(" → ").append(count).append("\n")
        );

        Files.writeString(output, sb.toString());
    }
}
