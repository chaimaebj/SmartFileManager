package com.smartfilemanager.core.filemanagement;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

import com.smartfilemanager.core.models.FileItem;
import com.smartfilemanager.core.rules.Operation;
import com.smartfilemanager.core.rules.OperationHistory;

/**
 * Classe pour les opérations de gestion de fichiers
 * @author Membre A
 */
public class FileOperations {
    
    private final OperationHistory history;
    
    public FileOperations(OperationHistory history) {
        this.history = history;
    }
    
    /**
     * Copier un fichier vers une destination
     * @param sourcePath Chemin source
     * @param destPath Chemin destination
     * @return true si succès
     */
    // =====================
    // COPY (no undo)
    // =====================
    public boolean copyFile(String sourcePath, String destPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path destination = Paths.get(destPath);

            Files.createDirectories(destination.getParent());
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);

            return true;
        } catch (IOException e) {
            System.err.println("Erreur copie : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Déplacer un fichier
     * @param sourcePath Chemin source
     * @param destPath Chemin destination
     * @return true si succès
     */
    public boolean moveFile(String sourcePath, String destPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path destination = Paths.get(destPath);

            FileItem before = new FileItem(source);
            Files.createDirectories(destination.getParent());
            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
            FileItem after = new FileItem(destination);

            history.record(new Operation("MOVE", before, after));
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    
    /**
     * Supprimer un fichier
     * @param filePath Chemin du fichier à supprimer
     * @return true si succès
     */
    // =====================
    // DELETE (no undo)
    // =====================
    public boolean deleteFile(String filePath) {
        try {
            return Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            System.err.println("Erreur suppression : " + e.getMessage());
            return false;
        }
    }
    
    public boolean softDelete(Path sourcePath) {
        try {
            Path trash = Path.of(System.getProperty("user.home"), ".smart-trash");
            Path destination = trash.resolve(sourcePath.getFileName());

            Files.createDirectories(trash);

            FileItem before = new FileItem(sourcePath);
            Files.move(sourcePath, destination, StandardCopyOption.REPLACE_EXISTING);
            FileItem after = new FileItem(destination);

            history.record(new Operation("SOFT_DELETE", before, after));
            return true;

        } catch (IOException e) {
            System.err.println("Soft delete failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Renommer un fichier
     * @param oldPath Ancien chemin
     * @param newName Nouveau nom
     * @return true si succès
     */
    public boolean renameFile(String oldPath, String newName) {
        try {
            Path source = Paths.get(oldPath);
            Path destination = source.getParent().resolve(newName);

            FileItem before = new FileItem(source);
            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
            FileItem after = new FileItem(destination);

            history.record(new Operation("RENAME", before, after));
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    
    /**
     * Créer un nouveau répertoire
     * @param dirPath Chemin du répertoire
     * @return true si succès
     */

    // =====================
    // CREATE DIR (no undo)
    // =====================
    public boolean createDirectory(String dirPath) {
        try {
            Path path = Paths.get(dirPath);

            Files.createDirectories(path);

            // Record operation for undo
            history.record(new Operation(
                "CREATE", 
                null,           // nothing existed before
                new FileItem(path)
            ));

            return true;
        } catch (IOException e) {
            System.err.println("Erreur création dossier : " + e.getMessage());
            return false;
        }
    }
    
    public boolean createFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.createFile(path);

            history.record(new Operation(
                "CREATE",
                null,
                new FileItem(path)
            ));
            return true;

        } catch (IOException e) {
            System.err.println("Erreur création fichier : " + e.getMessage());
            return false;
        }
    }


    
    /**
     * Vérifier si un fichier existe
     */
    public boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * Obtenir la taille d'un fichier
     */
    public long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            return -1;
        }
    }
    

}