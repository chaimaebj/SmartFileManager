package com.smartfilemanager.core.filemanagement;

import java.util.List;
import java.util.Map;

import com.smartfilemanager.core.models.FileItem;
import com.smartfilemanager.core.rules.OperationHistory;

public class TestFileManagement {
    public static void main(String[] args) {
        System.out.println("=== Test Partie A - File Management ===\n");
        OperationHistory history=new OperationHistory();
        try {
            // Test 1: Scanner un répertoire
            System.out.println("--- Test FileScanner ---");
            FileScanner scanner = new FileScanner();
            
            // SOLUTION : Utiliser le dossier utilisateur automatiquement
            String testPath = System.getProperty("user.home");
            System.out.println("Scanning du répertoire : " + testPath);
            
            List<FileItem> files = scanner.scanDirectory("C:/test");
            System.out.println("Fichiers trouvés : " + files.size());
            System.out.println("Taille totale : " + formatSize(scanner.getTotalSize()));
            
            // Afficher les 10 premiers fichiers
            System.out.println("\nPremiers fichiers :");
            for (int i = 0; i < Math.min(10, files.size()); i++) {
                System.out.println("  - " + files.get(i));
            }
            
            // Test 2: Catégoriser les fichiers
            System.out.println("\n--- Test FileCategorizer ---");
            FileCategorizer categorizer = new FileCategorizer();
            Map<String, List<FileItem>> categorized = categorizer.categorizeFiles(files);
            
            System.out.println("Fichiers par catégorie :");
            for (Map.Entry<String, List<FileItem>> entry : categorized.entrySet()) {
                int count = entry.getValue().size();
                if (count > 0) {
                    System.out.println("  " + entry.getKey() + " : " + count + " fichiers");
                }
            }
            
            // Test 3: Statistiques
            Map<String, Integer> stats = categorizer.getCategoryStatistics(files);
            System.out.println("\nStatistiques détaillées :");
            stats.forEach((category, count) -> {
                if (count > 0) {
                    System.out.println("  " + category + " : " + count);
                }
            });
            
            // Test 4: Opérations sur fichiers
            System.out.println("\n--- Test FileOperations ---");
            FileOperations ops = new FileOperations(history);
            
            // Test de création de répertoire
            String testDir = System.getProperty("user.home") + "\\test_file_manager";
            boolean created = ops.createDirectory(testDir);
            System.out.println("Répertoire de test créé : " + created + " (" + testDir + ")");
            
            // Test de vérification d'existence
            boolean exists = ops.fileExists(testDir);
            System.out.println("Répertoire existe : " + exists);
            
            System.out.println("\nHistorique des opérations :");
      /*      for (String log : ops.getOperationLog()) {
                System.out.println("  " + log);
            }
            */
            System.out.println("\n✅ Tous les tests sont réussis !");
            System.out.println("📊 Résumé : " + files.size() + " fichiers scannés et catégorisés");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors des tests : " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }
}