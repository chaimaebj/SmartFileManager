package com.smartfilemanager.ui.controller;

import com.smartfilemanager.core.models.FileItem;
import com.smartfilemanager.core.rules.Operation;
import com.smartfilemanager.ui.preview.CSSManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for TopBar (MenuBar + Toolbar)
 */
public class TopBarController implements Initializable {

    private MainController mainController;

    // FXML Components
    @FXML private RadioMenuItem listViewMode;
    @FXML private RadioMenuItem gridViewMode;
    @FXML private ToggleButton listViewButton;
    @FXML private ToggleButton gridViewButton;
    @FXML private Button undoButton;
    @FXML private Button undoHistoryButton;
    @FXML private ListView<String> undoHistoryView;

    private ToggleGroup viewModeGroup;
    private Popup undoHistoryPopup;
    
    
    //theme
    private Scene scene;
    @FXML private MenuBar menuBar;

    @FXML private RadioMenuItem darkBlueTheme;
    @FXML private RadioMenuItem lightTheme;
    @FXML private RadioMenuItem draculaTheme;

    private ToggleGroup themeGroup;


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        menuBar.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                scene = newScene;
            }
        });
        setupViewModeToggles();
        setupUndoHistoryPopup();
        setupThemeMenu();

    }

    public void setMainController(MainController controller) {
        this.mainController = controller;
    }

    private void setupViewModeToggles() {
        viewModeGroup = new ToggleGroup();
        if (listViewMode != null) listViewMode.setToggleGroup(viewModeGroup);
        if (gridViewMode != null) gridViewMode.setToggleGroup(viewModeGroup);

        listViewMode.setSelected(true);

        listViewButton.setOnAction(e -> listViewMode.fire());
        gridViewButton.setOnAction(e -> gridViewMode.fire());

        listViewButton.selectedProperty().bindBidirectional(listViewMode.selectedProperty());
        gridViewButton.selectedProperty().bindBidirectional(gridViewMode.selectedProperty());

        listViewMode.setOnAction(e -> setListView());
        gridViewMode.setOnAction(e -> setGridView());
    }

    private void setupUndoHistoryPopup() {
        undoHistoryPopup = new Popup();
        undoHistoryPopup.setAutoHide(true);
        undoHistoryPopup.setHideOnEscape(true);

        if (undoHistoryView == null) {
            undoHistoryView = new ListView<>();
        }
        undoHistoryView.setPrefHeight(200);
        undoHistoryView.setPrefWidth(300);
        undoHistoryView.getStyleClass().add("list-view");

        VBox popupContent = new VBox(8);
        popupContent.setStyle(
            "-fx-background-color: #242840; " +
            "-fx-padding: 12; " +
            "-fx-border-color: rgba(120, 130, 180, 0.4); " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 12, 0, 0, 4);"
        );

        Label title = new Label("Undo History");
        title.setStyle(
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #7aa2ff; " +
            "-fx-font-size: 14px;"
        );

        Label emptyLabel = new Label("No actions to undo");
        emptyLabel.setStyle(
            "-fx-text-fill: #8890bb; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 20 0;"
        );
        undoHistoryView.setPlaceholder(emptyLabel);

        popupContent.getChildren().addAll(title, undoHistoryView);
        undoHistoryPopup.getContent().add(popupContent);

        if (undoHistoryButton != null) {
            undoHistoryButton.setOnAction(e -> toggleUndoHistoryPopup());
        }
    }

    // ===== Menu Actions =====

    @FXML
    private void handleCreateFile() {
        mainController.getCenterContentController().handleCreateFile();
    }

    @FXML
    private void handleCreateFolder() {
        mainController.getCenterContentController().handleCreateFolder();
    }

    @FXML
    private void handleOpenAction() {
        mainController.getCenterContentController().handleOpenAction();
    }

    @FXML
    private void handleCopy() {
        mainController.getCenterContentController().handleCopy();
    }

    @FXML
    private void handleCut() {
        mainController.getCenterContentController().handleCut();
    }

    @FXML
    private void handlePaste() {
        mainController.getCenterContentController().handlePaste();
    }

    @FXML
    private void handleDelete() {
        mainController.getCenterContentController().handleDelete();
    }

    @FXML
    private void handleRename() {
        mainController.getCenterContentController().handleRename();
    }

    @FXML
    private void setListView() {
        if (mainController != null) {
            mainController.getCenterContentController().setListView();
        }
    }

    @FXML
    private void setGridView() {
        if (mainController != null) {
            mainController.getCenterContentController().setGridView();
        }
    }

    @FXML
    private void refresh() {
        if (mainController != null) {
            mainController.refresh();
        }
    }

    @FXML
    private void handleUndo() {
        Operation last = mainController.getHistory().peek();
        if (last == null) {
            mainController.updateStatus("Nothing to undo");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Undo");
        confirm.setHeaderText(last.description());
        confirm.setContentText("Are you sure?");

        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                mainController.getHistory().undoLast();
                mainController.load(mainController.getCurrentDirectory());
                mainController.updateStatus("Undo successful");
                refreshUndoHistory();
            }
        });
    }

    private void toggleUndoHistoryPopup() {
        if (undoHistoryPopup.isShowing()) {
            undoHistoryPopup.hide();
        } else {
            refreshUndoHistory();

            Bounds bounds = undoHistoryButton.localToScreen(
                undoHistoryButton.getBoundsInLocal()
            );

            if (bounds != null) {
                undoHistoryPopup.show(
                    undoHistoryButton,
                    bounds.getMinX() - 50,
                    bounds.getMaxY() + 5
                );
            }
        }
    }

    public void refreshUndoHistory() {
        if (undoHistoryView == null || mainController == null) return;

        List<String> actions = mainController.getHistory().getAll().stream()
            .map(Operation::actionDescription)
            .toList();

        undoHistoryView.setItems(FXCollections.observableArrayList(actions));
    }
    
    //theme
    private void setupThemeMenu() {
        themeGroup = new ToggleGroup();

        darkBlueTheme.setToggleGroup(themeGroup);
        lightTheme.setToggleGroup(themeGroup);
        draculaTheme.setToggleGroup(themeGroup);

        // Select current theme on startup
        switch (CSSManager.getCurrentTheme()) {
            case DARK_BLUE -> darkBlueTheme.setSelected(true);
            case LIGHT -> lightTheme.setSelected(true);
            case DRACULA -> draculaTheme.setSelected(true);
        }
    }
    @FXML
    private void setDarkBlueTheme() {
        CSSManager.apply(scene, CSSManager.Theme.DARK_BLUE);
    }

    @FXML
    private void setLightTheme() {
        CSSManager.apply(scene, CSSManager.Theme.LIGHT);
    }

    @FXML
    private void setDraculaTheme() {
        CSSManager.apply(scene, CSSManager.Theme.DRACULA);
    }



}