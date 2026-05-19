package com.smartfilemanager.ui.controller;

import com.smartfilemanager.core.filemanagement.FileOperations;
import com.smartfilemanager.core.models.FileItem;
import com.smartfilemanager.core.rules.OperationHistory;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.nio.file.Path;
import java.util.ResourceBundle;

/**
 * Main Controller - Shared instance across all sub-controllers
 * Acts as a central coordinator and data holder
 */
public class MainController implements Initializable {

    // ===== Sub-Controllers (will be injected via fx:include) =====
    @FXML private TopBarController topBarController;
    @FXML private CenterContentController centerContentController;
    @FXML private PreviewPanelController previewPanelController;
    @FXML private StatusBarController statusBarController;

    // ===== Shared Managers and State =====
    private final FileListManager listManager = new FileListManager();
    private final FileIconProvider iconProvider = new FileIconProvider();
    private final FileOpener opener = new FileOpener();
    private final OperationHistory history = new OperationHistory();
    private FileOperations fileOps;

    private Path currentDirectory;
    private ObservableList<FileItem> currentItems;
    private FileItem clipboardItem;
    private boolean cutMode = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fileOps = new FileOperations(history);
        currentDirectory = Path.of(System.getProperty("user.home"));

        // Initialize sub-controllers with reference to this main controller
        if (topBarController != null) topBarController.setMainController(this);
        if (centerContentController != null) centerContentController.setMainController(this);
        if (previewPanelController != null) previewPanelController.setMainController(this);
        if (statusBarController != null) statusBarController.setMainController(this);

        // Initial load
        load(currentDirectory);
    }

    // ===== Core Methods =====
    
    public void load(Path dir) {
        currentDirectory = dir;
        currentItems = listManager.loadFolder(dir);
        
        // Notify all sub-controllers
        if (centerContentController != null) centerContentController.onDirectoryLoaded(currentItems);
        if (statusBarController != null) statusBarController.updateStatusBar();
    }

    public void refresh() {
        load(currentDirectory);
        updateStatus("Refreshed");
    }

    public void updateStatus(String message) {
        if (statusBarController != null) {
            statusBarController.setStatus(message);
        }
    }

    // ===== Getters for Shared Resources =====
    
    public Path getCurrentDirectory() { return currentDirectory; }
    public void setCurrentDirectory(Path dir) { this.currentDirectory = dir; }
    
    public ObservableList<FileItem> getCurrentItems() { return currentItems; }
    public void setCurrentItems(ObservableList<FileItem> items) { this.currentItems = items; }
    
    public FileItem getClipboardItem() { return clipboardItem; }
    public void setClipboardItem(FileItem item) { this.clipboardItem = item; }
    
    public boolean isCutMode() { return cutMode; }
    public void setCutMode(boolean mode) { this.cutMode = mode; }
    
    public FileListManager getListManager() { return listManager; }
    public FileIconProvider getIconProvider() { return iconProvider; }
    public FileOpener getOpener() { return opener; }
    public OperationHistory getHistory() { return history; }
    public FileOperations getFileOps() { return fileOps; }
    
    public CenterContentController getCenterContentController() { return centerContentController; }
    public PreviewPanelController getPreviewPanelController() { return previewPanelController; }
    public StatusBarController getStatusBarController() { return statusBarController; }
    public TopBarController getTopBarController() { return topBarController; }
}