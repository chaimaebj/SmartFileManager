package com.smartfilemanager.core.models;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;

public class FileItem {
    private Path path;
    private String name;
    private long size;
    private LocalDateTime lastModified;
    private String extension;
    private boolean directory;
    
    public static final Comparator<FileItem> BY_NAME =
            Comparator.comparing(FileItem::getName, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<FileItem> BY_SIZE =
            Comparator.comparingLong(FileItem::getSize);

    public static final Comparator<FileItem> BY_DATE =
            Comparator.comparing(FileItem::getLastModified);

    public static final Comparator<FileItem> BY_TYPE =
            Comparator.comparing(
                f -> f.isDirectory() ? "" : f.getExtension(),
                String.CASE_INSENSITIVE_ORDER
            );
    
    public FileItem(Path path) throws IOException {
        this.path = path;
        this.name = path.getFileName().toString();
        this.directory = Files.isDirectory(path);
        this.size = directory ? 0 : Files.size(path);
        this.lastModified = LocalDateTime.ofInstant(
                Files.getLastModifiedTime(path).toInstant(),
                ZoneId.systemDefault()
        );
        this.extension = directory ? "" : extractExtension(name);
    }

    private String extractExtension(String name) {
        int i = name.lastIndexOf('.');
        return (i > 0) ? name.substring(i + 1) : "";
    }
	public Path getPath() {
		return path;
	}
	public void setPath(Path path) {
		this.path = path;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public long getSize() {
		return size;
	}
	public void setSize(long size) {
		this.size = size;
	}
	public LocalDateTime getLastModified() {
		return lastModified;
	}
	public void setLastModified(LocalDateTime lastModified) {
		this.lastModified = lastModified;
	}
	public String getExtension() {
		return extension;
	}
	public void setExtension(String extension) {
		this.extension = extension;
	}
	public boolean isDirectory() {
		return directory;
	}
	public void setDirectory(boolean directory) {
		this.directory = directory;
	}

	@Override
	public String toString() {
		return "FileItem [path=" + path + ", name=" + name + ", size=" + size + ", lastModified=" + lastModified
				+ ", extension=" + extension + ", directory=" + directory + "]";
	}
    
    
	
}
