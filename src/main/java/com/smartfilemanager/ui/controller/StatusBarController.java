package com.smartfilemanager.ui.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for StatusBar (bottom)
 */
public class StatusBarController implements Initializable {

    private MainController mainController;

    @FXML private Label bottomStatusLabel;
    @FXML private Label progressLabel;
    @FXML private ProgressBar progressBar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initial state
        if (bottomStatusLabel != null) {
            bottomStatusLabel.setText("Ready");
        }
        if (progressBar != null) {
            progressBar.setVisible(false);
        }
    }

    public void setMainController(MainController controller) {
        this.mainController = controller;
    }

    public void setStatus(String message) {
        if (bottomStatusLabel != null) {
            bottomStatusLabel.setText(message);
        }
    }

    public void updateStatusBar() {
        // Status bar updates are handled by CenterContentController
        // This method exists for compatibility
    }

    public void showProgress(String message, double progress) {
        if (progressLabel != null) {
            progressLabel.setText(message);
        }
        if (progressBar != null) {
            progressBar.setProgress(progress);
            progressBar.setVisible(true);
        }
    }

    public void hideProgress() {
        if (progressBar != null) {
            progressBar.setVisible(false);
        }
        if (progressLabel != null) {
            progressLabel.setText("");
        }
    }
}