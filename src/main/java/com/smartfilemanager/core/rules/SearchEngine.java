package com.smartfilemanager.core.rules;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.smartfilemanager.core.models.FileItem;

public class SearchEngine {
	 public List<FileItem> searchByName(List<FileItem> files, String query) {
	        return files.stream()
	            .filter(f -> f.getName().toLowerCase().contains(query.toLowerCase()))
	            .collect(Collectors.toList());
	    }
	 public List<FileItem> searchByRegex(List<FileItem> files, String regex) {
		    Pattern p = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
		    return files.stream()
		        .filter(f -> p.matcher(f.getName()).find())
		        .collect(Collectors.toList());
		}
}
