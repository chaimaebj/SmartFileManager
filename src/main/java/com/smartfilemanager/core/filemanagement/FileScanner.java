package com.smartfilemanager.core.filemanagement;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.smartfilemanager.core.models.FileItem;

/**
 * Classe responsable du scanning des répertoires
 * @author Membre A
 */
public class FileScanner {
    
    private List<FileItem> scannedFiles;
    
    public FileScanner() {
        this.scannedFiles = new ArrayList<>();
    }
    
    /**
     * Scanner un répertoire de manière récursive
     * @param directoryPath Chemin du répertoire à scanner
     * @return Liste des fichiers trouvés
     */
    public List<FileItem> scanDirectory(String directoryPath) throws IOException {
        scannedFiles.clear();
        Path startPath = Paths.get(directoryPath);
        
        if (!Files.exists(startPath)) {
            throw new IOException("Le répertoire n'existe pas : " + directoryPath);
        }
        
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (!attrs.isDirectory()) {
                    scannedFiles.add(createFileItem(file, attrs));
                }
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                System.err.println("Erreur lors de l'accès à : " + file);
                return FileVisitResult.CONTINUE;
            }
        });
        
        return scannedFiles;
    }
    
    /**
     * Scanner seulement le premier niveau (non-récursif)
     */
    public List<FileItem> scanDirectoryShallow(String directoryPath) throws IOException {
        scannedFiles.clear();
        Path dirPath = Paths.get(directoryPath);
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dirPath)) {
            for (Path path : stream) {
                if (Files.isRegularFile(path)) {
                    BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                    scannedFiles.add(createFileItem(path, attrs));
                }
            }
        }
        
        return scannedFiles;
    }
    
    /**
     * Créer un objet FileItem à partir d'un Path
     * @throws IOException 
     */
    private FileItem createFileItem(Path path, BasicFileAttributes attrs) throws IOException {
        return new FileItem(
            path
        );
    }
    
    /**
     * Extraire l'extension d'un fichier
     */
    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return (lastDot > 0) ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }
    
    /**
     * Obtenir le nombre de fichiers scannés
     */
    public int getFileCount() {
        return scannedFiles.size();
    }
    
    /**
     * Obtenir la taille totale des fichiers scannés
     */
    public long getTotalSize() {
        return scannedFiles.stream()
                          .mapToLong(FileItem::getSize)
                          .sum();
    }
    
    
    public List<FileItem> scanFolder(Path root) {
        try (Stream<Path> paths = Files.list(root)) {
            return paths
                .map(this::toFileItem)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        } catch (IOException e) {
            return List.of();
        }
    }

    private FileItem toFileItem(Path path) {
        try {
            return new FileItem(path);
        } catch (IOException e) {
            return null;
        }
    }
    
    
}