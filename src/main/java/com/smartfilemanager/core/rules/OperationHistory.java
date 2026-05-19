package com.smartfilemanager.core.rules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;

public class OperationHistory {

    private final Deque<Operation> history = new ArrayDeque<>();

    public void record(Operation op) {
        history.push(op);
    }

    public void undoLast() {
        if (history.isEmpty()) return;

        Operation op = history.pop();

        switch (op.type()) {
            case "RENAME" -> undoRename(op);
            case "MOVE" -> undoMove(op);
            case "SOFT_DELETE" -> undoSoftDelete(op);
            case "CREATE" -> undoCreate(op);

        }
    }
    
    private void undoSoftDelete(Operation op) {
        try {
            Files.move(op.after().getPath(), op.before().getPath());
        } catch (IOException e) {
            System.err.println("Undo delete failed");
        }
    }


    private void undoMove(Operation op) {

        Path currentPath = op.after().getPath();
        Path originalPath = op.before().getPath();

        try {
            if (Files.exists(currentPath)) {
                Files.move(currentPath, originalPath);
            }
        } catch (IOException e) {
            System.err.println("Undo move failed: " + e.getMessage());
        }
    }


	private void undoRename(Operation op) {

	    Path currentPath = op.after().getPath();
	    Path originalPath = op.before().getPath();

	    try {
	        if (Files.exists(currentPath)) {
	            Files.move(currentPath, originalPath);
	        }
	    } catch (IOException e) {
	        System.err.println("Undo rename failed: " + e.getMessage());
	    }
	}
	private void undoCreate(Operation op) {
	    try {
	        Files.deleteIfExists(op.after().getPath());
	    } catch (IOException e) {
	        System.err.println("Undo create failed: " + e.getMessage());
	    }
	}

	
	public Operation peek() {
	    return history.peek();
	}

	public Collection<Operation> getAll() {
	    return new ArrayList<>(history); // copy so outside code can't modify original deque
	}



}
