package com.smartfilemanager.ui.controller;

import com.smartfilemanager.core.models.FileItem;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class FileOpener {

    public void open(FileItem item) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(item.getPath().toFile());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Collect all advanced properties of a file as a formatted string.
     */
    public String getAdvancedProperties(FileItem item) {
        Path p = item.getPath();
        StringBuilder sb = new StringBuilder();
        try {
            BasicFileAttributes attr = Files.readAttributes(p, BasicFileAttributes.class);
            FileStore store = Files.getFileStore(p);

            // ===== GENERAL =====
            sb.append("GENERAL\n");
            sb.append("Name: ").append(item.getName()).append("\n");
            sb.append("Extension: ").append(item.getExtension().isEmpty() ? "(none)" : item.getExtension()).append("\n");
            sb.append("Path: ").append(p).append("\n");
            sb.append("Parent: ").append(p.getParent()).append("\n");
            sb.append("Type: ").append(item.isDirectory() ? "Folder" : "File").append("\n");
            sb.append("Symbolic Link: ").append(Files.isSymbolicLink(p)).append("\n");
            if (Files.isSymbolicLink(p)) sb.append("Link Target: ").append(Files.readSymbolicLink(p)).append("\n");

            // ===== SIZE =====
            sb.append("\nSIZE\n");
            sb.append("Size (bytes): ").append(item.getSize()).append("\n");
            sb.append("Size (human): ").append(formatSize(item.getSize())).append("\n");
            sb.append("Empty: ").append(item.getSize() == 0).append("\n");

            // ===== DATES =====
            sb.append("\nDATES\n");
            sb.append("Last Modified: ").append(item.getLastModified()).append("\n");
            sb.append("Created: ").append(attr.creationTime()).append("\n");
            sb.append("Accessed: ").append(attr.lastAccessTime()).append("\n");

            // ===== ACCESS =====
            sb.append("\nACCESS\n");
            sb.append("Readable: ").append(Files.isReadable(p)).append("\n");
            sb.append("Writable: ").append(Files.isWritable(p)).append("\n");
            sb.append("Executable: ").append(Files.isExecutable(p)).append("\n");
            sb.append("Hidden: ").append(Files.isHidden(p)).append("\n");

            // ===== FILE SYSTEM =====
            sb.append("\nFILE SYSTEM\n");
            sb.append("File Store: ").append(store.name()).append("\n");
            sb.append("FS Type: ").append(store.type()).append("\n");
            sb.append("Total Space: ").append(formatSize(store.getTotalSpace())).append("\n");
            sb.append("Usable Space: ").append(formatSize(store.getUsableSpace())).append("\n");

            // ===== IDENTITY =====
            sb.append("\nIDENTITY\n");
            sb.append("SHA-256: ").append(sha256(p)).append("\n");
            sb.append("File Key: ").append(attr.fileKey()).append("\n");

            // ===== JVM =====
            sb.append("\nJVM\n");
            sb.append("Absolute Path: ").append(p.toAbsolutePath()).append("\n");
            sb.append("Real Path: ").append(p.toRealPath()).append("\n");
            sb.append("Exists: ").append(Files.exists(p)).append("\n");

        } catch (Exception e) {
            sb.append("Failed to read properties: ").append(e.getMessage());
        }

        return sb.toString();
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024L * 1024L * 1024L) return String.format("%.2f MB", size / (1024.0 * 1024.0));
        return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
    }

    private String sha256(Path path) {
        try (var fis = Files.newInputStream(path)) {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            var hash = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "N/A";
        }
    }
}
