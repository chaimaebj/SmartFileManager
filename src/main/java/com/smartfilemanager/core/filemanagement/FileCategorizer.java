package com.smartfilemanager.core.filemanagement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.smartfilemanager.core.models.FileItem;

/**
 * Classe pour catégoriser les fichiers par type
 * @author Membre A
 */
public class FileCategorizer {
    
    // Définir les catégories et leurs extensions
    private static final Map<String, Set<String>> CATEGORIES = new HashMap<>();
    
    static {
        CATEGORIES.put("Images", new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "svg", "webp", "ico"
        )));
        
        CATEGORIES.put("Documents", new HashSet<>(Arrays.asList(
            "pdf", "doc", "docx", "txt", "rtf", "odt", "xls", "xlsx", "ppt", "pptx"
        )));
        
        CATEGORIES.put("Vidéos", new HashSet<>(Arrays.asList(
            "mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v"
        )));
        
        CATEGORIES.put("Audio", new HashSet<>(Arrays.asList(
            "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a"
        )));
        
        CATEGORIES.put("Archives", new HashSet<>(Arrays.asList(
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz"
        )));
        
        CATEGORIES.put("Code", new HashSet<>(Arrays.asList(
            "java", "py", "js", "html", "css", "cpp", "c", "h", "php", "xml", "json"
        )));
        
        CATEGORIES.put("Exécutables", new HashSet<>(Arrays.asList(
            "exe", "msi", "app", "deb", "rpm", "dmg"
        )));
    }
    
    /**
     * Catégoriser une liste de fichiers
     * @param files Liste des fichiers à catégoriser
     * @return Map avec les catégories et leurs fichiers
     */
    public Map<String, List<FileItem>> categorizeFiles(List<FileItem> files) {
        Map<String, List<FileItem>> categorized = new HashMap<>();
        
        // Initialiser toutes les catégories
        for (String category : CATEGORIES.keySet()) {
            categorized.put(category, new ArrayList<>());
        }
        categorized.put("Autres", new ArrayList<>());
        
        // Catégoriser chaque fichier
        for (FileItem file : files) {
            String category = getCategoryForFile(file);
            categorized.get(category).add(file);
        }
        
        return categorized;
    }
    
    /**
     * Obtenir la catégorie d'un fichier
     */
    public String getCategoryForFile(FileItem file) {
        String extension = file.getExtension().toLowerCase();
        
        for (Map.Entry<String, Set<String>> entry : CATEGORIES.entrySet()) {
            if (entry.getValue().contains(extension)) {
                return entry.getKey();
            }
        }
        
        return "Autres";
    }
    
    /**
     * Obtenir toutes les catégories disponibles
     */
    public Set<String> getAllCategories() {
        Set<String> allCategories = new HashSet<>(CATEGORIES.keySet());
        allCategories.add("Autres");
        return allCategories;
    }
    
    /**
     * Filtrer les fichiers par catégorie
     */
 
    
    /**
     * Obtenir les statistiques par catégorie
     */
    public Map<String, Integer> getCategoryStatistics(List<FileItem> files) {
        Map<String, Integer> stats = new HashMap<>();
        
        for (String category : getAllCategories()) {
            stats.put(category, 0);
        }
        
        for (FileItem file : files) {
            String category = getCategoryForFile(file);
            stats.put(category, stats.get(category) + 1);
        }
        
        return stats;
    }
    
    /**
     * Ajouter une nouvelle extension à une catégorie existante
     */
    public boolean addExtensionToCategory(String category, String extension) {
        if (CATEGORIES.containsKey(category)) {
            return CATEGORIES.get(category).add(extension.toLowerCase());
        }
        return false;
    }
    
    /**
     * Créer une nouvelle catégorie personnalisée
     */
    public void createCategory(String categoryName, Set<String> extensions) {
        Set<String> lowerCaseExtensions = new HashSet<>();
        for (String ext : extensions) {
            lowerCaseExtensions.add(ext.toLowerCase());
        }
        CATEGORIES.put(categoryName, lowerCaseExtensions);
    }

	public static Map<String, Set<String>> getCategories() {
		return CATEGORIES;
	}
    
    
}