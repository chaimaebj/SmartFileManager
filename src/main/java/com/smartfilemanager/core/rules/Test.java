package com.smartfilemanager.core.rules;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import com.smartfilemanager.core.filemanagement.FileScanner;
import com.smartfilemanager.core.models.FileItem;

public class Test {
	   public static void main(String[] args) {

	        FileScanner scanner = new FileScanner();
	        List<FileItem> files;
			try {
				files = scanner.scanDirectoryShallow("C:/test");
				System.out.println("=== ALL FILES ===");
		        files.forEach(System.out::println);

		        // SEARCH
		        SearchEngine searchEngine = new SearchEngine();
		        List<FileItem> searchResult =
		                searchEngine.searchByName(files, "report");

		        System.out.println("\n=== SEARCH: report ===");
		        searchResult.forEach(System.out::println);

		        assert !searchResult.isEmpty();

		        // FILTERS
		        FilterEngine filterEngine = new FilterEngine();

		        List<FileItem> pdfFiles =
		                filterEngine.filterByExtension(files, "pdf");

		        System.out.println("\n=== FILTER: PDF ===");
		        pdfFiles.forEach(System.out::println);

		        List<FileItem> smallFiles =
		                filterEngine.filterBySize(files, 0, 1_000_000);

		        System.out.println("\n=== FILTER: < 1MB ===");
		        smallFiles.forEach(System.out::println);

		        // DATE FILTER
		        List<FileItem> recentFiles =
		                filterEngine.filterModifiedToday(files);

		        System.out.println("\n=== FILTER: MODIFIED TODAY ===");
		        recentFiles.forEach(System.out::println);

		        // BASIC ASSERTIONS
		        assert files.size() > 0;
		        assert pdfFiles.stream().allMatch(f -> f.getExtension().equals("pdf"));

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

	        
	        System.out.println("\n MANUAL TEST PASSED");
	    }
}
