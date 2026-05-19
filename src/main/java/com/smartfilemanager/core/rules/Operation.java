package com.smartfilemanager.core.rules;

import com.smartfilemanager.core.models.FileItem;

public record Operation(String type, FileItem before, FileItem after) {
	public String description() {
	    return switch (type) {
	        case "RENAME" -> "Rename " + after.getName() + " → " + before.getName();
	        case "MOVE" -> "Move " + after.getName() + " back";
	        case "SOFT_DELETE" -> "Restore " + before.getName();
	        case "CREATE" -> "Delete created "+after.getName();
	        default -> "Undo operation";
	    };
	}
    public String actionDescription() {
        return switch (type) {
            case "RENAME" -> "Renamed " + before.getName() + " → " + after.getName();
            case "MOVE" -> "Moved " + before.getName() + " → " + after.getPath();
            case "SOFT_DELETE" -> "Moved " + before.getName() + " to trash";
            case "CREATE" -> "Created " + after.getName();
            default -> "Performed operation";
        };
    }
}



