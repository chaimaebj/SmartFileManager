package com.smartfilemanager.ui.controller;

import com.smartfilemanager.core.models.FileItem;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

/**
 * Controller for PreviewPanel (right side)
 */
public class PreviewPanelController implements Initializable {

    private MainController mainController;

    @FXML private ImageView previewThumbnail;
    @FXML private Label previewFileName;
    @FXML private Label previewType;
    @FXML private Label previewSize;
    @FXML private Label previewModified;
    @FXML private Label previewLocation;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initial state
        updatePreview(null);
    }

    public void setMainController(MainController controller) {
        this.mainController = controller;
    }

    public void updatePreview(FileItem item) {
        if (previewFileName == null) return;

        if (item == null) {
            previewFileName.setText("No file selected");
            if (previewType != null) previewType.setText("—");
            if (previewSize != null) previewSize.setText("—");
            if (previewModified != null) previewModified.setText("—");
            if (previewLocation != null) previewLocation.setText("—");
            return;
        }

        previewThumbnail.setImage(
            mainController.getIconProvider().getIconImage(
                mainController.getIconProvider().getIconPath(item)
            )
        );

        previewFileName.setText(item.getName());

        if (previewType != null) {
            previewType.setText(item.isDirectory() ? "Folder" : getFileType(item));
        }

        if (previewSize != null) {
            previewSize.setText(formatFileSize(item.getSize()));
        }

        if (previewModified != null) {
            previewModified.setText(formatDate(item.getLastModified()));
        }

        if (previewLocation != null) {
            previewLocation.setText(item.getPath().getParent().toString());
        }
    }

    @FXML
    private void openSelectedItem() {
        if (mainController != null) {
            mainController.getCenterContentController().openSelectedItem();
        }
    }

    @FXML
    private void openLocation() {
        if (mainController != null) {
            mainController.getCenterContentController().openLocation();
        }
    }

    @FXML
    private void openSelectedItemProperties() {
        if (mainController != null) {
            mainController.getCenterContentController().openSelectedItemProperties();
        }
    }

    private String getFileType(FileItem item) {
        String name = item.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot > 0 && lastDot < name.length() - 1) {
            return name.substring(lastDot + 1).toUpperCase() + " File";
        }
        return "File";
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024.0));
        return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
    }

    private String formatDate(LocalDateTime timestamp) {
        LocalDate date = timestamp.toLocalDate();
        LocalDate today = LocalDate.now();

        if (date.equals(today)) {
            return "Today, " + timestamp.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        } else if (date.equals(today.minusDays(1))) {
            return "Yesterday";
        } else {
            return date.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"));
        }
    }
}