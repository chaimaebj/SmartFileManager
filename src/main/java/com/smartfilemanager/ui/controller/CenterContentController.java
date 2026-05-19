package com.smartfilemanager.ui.controller;

import com.smartfilemanager.core.filemanagement.FileCategorizer;
import com.smartfilemanager.core.models.FileItem;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.FileStore;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for CenterContent (Navigation, Search, Filters, FileView, Insights)
 * ✅ Files/Folders = contenu du dossier courant
 * ✅ Total Size + Camembert = espace du disque C:\
 * ✅ TOUT le texte dans Overview est TOUJOURS en noir
 */
public class CenterContentController implements Initializable {

    private MainController mainController;

    // Navigation
    @FXML private Button backButton;
    @FXML private Button forwardButton;
    @FXML private TextField pathField;

    // Search & Filters
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> extensionFilter;
    @FXML private ComboBox<String> sizeFilter;
    @FXML private CheckBox todayFilter;
    @FXML private ComboBox<String> sortTypeCombo;
    @FXML private ToggleButton sortOrderToggle;

    // File View
    @FXML private ListView<FileItem> fileListView;
    @FXML private TilePane gridView;
    @FXML private ScrollPane gridScroll;

    // Status Info
    @FXML private Label itemCountLabel;
    @FXML private Label selectedCountLabel;
    @FXML private Label totalSizeLabel;
    @FXML private Label statusLabel;

    // Insights — uniquement Overview avec PieChart de stockage
    @FXML private TitledPane insightsPane;
    @FXML private PieChart storagePieChart;
    @FXML private Label filesCountLabel;
    @FXML private Label foldersCountLabel;
    @FXML private Label totalSizeInsightLabel;

    // State
    private final Deque<Path> backStack = new ArrayDeque<>();
    private final Deque<Path> forwardStack = new ArrayDeque<>();
    private boolean ascending = true;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupFilters();
        setupSorting();
        setupFileListView();

        // 🔹 Forcer TOUS les textes en NOIR (indépendamment du thème)
        filesCountLabel.setStyle("-fx-text-fill: black; -fx-font-size: 14px;");
        foldersCountLabel.setStyle("-fx-text-fill: black; -fx-font-size: 14px;");
        totalSizeInsightLabel.setStyle("-fx-text-fill: black; -fx-font-size: 14px;");
    }

    public void setMainController(MainController controller) {
        this.mainController = controller;
        pathField.setText(mainController.getCurrentDirectory().toString());
    }

    private void setupFilters() {
        if (categoryFilter != null) {
            categoryFilter.getItems().add("ALL");
            categoryFilter.getItems().addAll(new FileCategorizer().getAllCategories());
            categoryFilter.setValue("ALL");
        }

        if (extensionFilter != null) {
            extensionFilter.getItems().addAll("ALL", "txt", "pdf", "jpg", "png", "mp3", "mp4", "doc", "docx", "xls", "xlsx", "zip", "rar");
            extensionFilter.setValue("ALL");
        }

        if (sizeFilter != null) {
            sizeFilter.getItems().addAll("ALL", "<1MB", "1-10MB", ">10MB");
            sizeFilter.setValue("ALL");
        }
    }

    private void setupSorting() {
        sortTypeCombo.getItems().addAll("Name", "Size", "Date Modified", "Type");
        sortTypeCombo.setValue("Name");
        sortOrderToggle.setText("↑");
    }

    private void setupFileListView() {
        fileListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (mainController != null) {
                if (mainController.getPreviewPanelController() != null) {
                    mainController.getPreviewPanelController().updatePreview(newVal);
                }
                updateStatusBar();
            }
        });

        fileListView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                FileItem item = fileListView.getSelectionModel().getSelectedItem();
                if (item == null) return;

                if (item.isDirectory()) {
                    searchField.setText("");
                    navigateTo(item.getPath(), true);
                    mainController.updateStatus("Opened folder: " + item.getName());
                } else {
                    mainController.getOpener().open(item);
                    mainController.updateStatus("Opened file: " + item.getName());
                }
            }
        });
    }

    public void onDirectoryLoaded(ObservableList<FileItem> items) {
        fileListView.setItems(items);
        refreshGrid(items);
        
        fileListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(FileItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getName());
                    setGraphic(mainController.getIconProvider().getIcon(item));
                }
            }
        });

        updateExtensionFilter();
        updateStatusBar();
        updateNavigationButtons();
    }

    // ===== Navigation =====

    @FXML
    private void handlePathEntered() {
        Path entered = Path.of(pathField.getText());
        if (Files.exists(entered) && Files.isDirectory(entered)) {
            navigateTo(entered, true);
            mainController.updateStatus("Navigated to: " + entered.getFileName());
        } else {
            pathField.setText(mainController.getCurrentDirectory().toString());
            mainController.updateStatus("Invalid path");
        }
    }

    @FXML
    public void handleOpenAction() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Folder");
        chooser.setInitialDirectory(mainController.getCurrentDirectory().toFile());

        File dir = chooser.showDialog(null);
        if (dir != null) {
            navigateTo(dir.toPath(), true);
            mainController.updateStatus("Opened folder");
        }
    }

    @FXML
    private void goUpDirectory() {
        Path parent = mainController.getCurrentDirectory().getParent();
        if (parent != null && Files.exists(parent)) {
            navigateTo(parent, true);
        }
    }

    @FXML
    private void goBack() {
        if (backStack.isEmpty()) return;
        forwardStack.push(mainController.getCurrentDirectory());
        Path previous = backStack.pop();
        navigateTo(previous, false);
    }

    @FXML
    private void goForward() {
        if (forwardStack.isEmpty()) return;
        backStack.push(mainController.getCurrentDirectory());
        Path next = forwardStack.pop();
        navigateTo(next, false);
    }

    private void navigateTo(Path target, boolean recordHistory) {
        if (target == null || !Files.exists(target)) return;

        if (recordHistory && mainController.getCurrentDirectory() != null) {
            backStack.push(mainController.getCurrentDirectory());
            forwardStack.clear();
        }

        mainController.setCurrentDirectory(target);
        pathField.setText(target.toString());
        mainController.load(target);
        updateNavigationButtons();
    }

    private void updateNavigationButtons() {
        if (backButton != null) backButton.setDisable(backStack.isEmpty());
        if (forwardButton != null) forwardButton.setDisable(forwardStack.isEmpty());
    }

    // ===== Filters =====

    @FXML
    public void updateView() {
        String query = searchField.getText();
        String category = categoryFilter.getValue();
        String ext = extensionFilter.getValue();

        Long min = null, max = null;
        switch (sizeFilter.getValue()) {
            case "<1MB" -> max = 1_000_000L;
            case "1-10MB" -> { min = 1_000_000L; max = 10_000_000L; }
            case ">10MB" -> {min = 10_000_000L; max = Long.MAX_VALUE;}
        }

        var items = mainController.getListManager().applySearchAndFilters(
                query,
                "ALL".equals(ext) ? null : ext,
                min, max,
                todayFilter.isSelected(),
                "ALL".equals(category) ? null : category
        );

        applySorting(items);
        fileListView.setItems(items);
        refreshGrid(items);
        updateStatusBar();
        mainController.updateStatus("Filters applied");
    }

    @FXML
    public void clearFilters() {
        searchField.clear();
        categoryFilter.setValue("ALL");
        extensionFilter.setValue("ALL");
        sizeFilter.setValue("ALL");
        todayFilter.setSelected(false);

        mainController.load(mainController.getCurrentDirectory());
        mainController.updateStatus("Filters cleared");
    }

    private void updateExtensionFilter() {
        extensionFilter.getItems().clear();
        extensionFilter.getItems().add("ALL");

        fileListView.getItems().stream()
                .filter(f -> !f.isDirectory())
                .map(FileItem::getExtension)
                .filter(ext -> ext != null && !ext.isBlank())
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .forEach(extensionFilter.getItems()::add);

        extensionFilter.setValue("ALL");
    }

    // ===== Sorting =====

    @FXML
    public void toggleSortOrder() {
        ascending = !ascending;
        sortOrderToggle.setText(ascending ? "↑" : "↓");
        updateView();
    }

    private void applySorting(ObservableList<FileItem> items) {
        var type = switch (sortTypeCombo.getValue()) {
            case "Size" -> "SIZE";
            case "Date Modified" -> "DATE";
            case "Type" -> "TYPE";
            default -> "NAME";
        };

        FXCollections.sort(items, (a, b) -> {
            if (a.isDirectory() && !b.isDirectory()) return -1;
            if (!a.isDirectory() && b.isDirectory()) return 1;
            return 0;
        });

        FXCollections.sort(items, (a, b) -> {
            int result = switch (type) {
                case "SIZE" -> Long.compare(a.getSize(), b.getSize());
                case "DATE" -> a.getLastModified().compareTo(b.getLastModified());
                case "TYPE" -> a.getExtension().compareToIgnoreCase(b.getExtension());
                default -> a.getName().compareToIgnoreCase(b.getName());
            };
            return ascending ? result : -result;
        });
    }

    // ===== View Mode =====

    public void setListView() {
        gridScroll.setVisible(false);
        gridScroll.setManaged(false);
        fileListView.setVisible(true);
        fileListView.setManaged(true);
    }

    public void setGridView() {
        gridScroll.setVisible(true);
        gridScroll.setManaged(true);
        fileListView.setVisible(false);
        fileListView.setManaged(false);
        refreshGrid(fileListView.getItems());
    }

    private void refreshGrid(List<FileItem> items) {
        gridView.getChildren().clear();
        if (items == null) return;

        for (FileItem item : items) {
            VBox cell = new VBox(6);
            cell.setAlignment(Pos.CENTER);
            cell.getStyleClass().add("grid-cell");

            ImageView icon = mainController.getIconProvider().getIcon(item);
            icon.setFitWidth(48);
            icon.setFitHeight(48);

            Label name = new Label(item.getName());
            name.setWrapText(true);
            name.setMaxWidth(100);
            name.setAlignment(Pos.CENTER);

            cell.getChildren().addAll(icon, name);
            cell.setPickOnBounds(true);
            cell.setOnMouseClicked(e -> {
                gridView.getChildren().forEach(n -> n.getStyleClass().remove("selected"));
                cell.getStyleClass().add("selected");
                fileListView.getSelectionModel().select(item);

                if (e.getClickCount() == 2) {
                    if (item.isDirectory()) {
                        searchField.setText("");
                        navigateTo(item.getPath(), true);
                        mainController.updateStatus("Opened folder: " + item.getName());
                    } else {
                        mainController.getOpener().open(item);
                        mainController.updateStatus("Opened file: " + item.getName());
                    }
                }
            });

            gridView.getChildren().add(cell);
        }
    }

    // ===== File Operations =====

    @FXML
    public void handleCreateFile() {
        TextInputDialog dialog = new TextInputDialog("newfile.txt");
        dialog.setTitle("Create File");
        dialog.setHeaderText("File name");

        dialog.showAndWait().ifPresent(name -> {
            Path filePath = mainController.getCurrentDirectory().resolve(name);
            if (Files.exists(filePath)) {
                mainController.updateStatus("File already exists: " + name);
                showAlert("File Exists", "Cannot create file", "A file or folder with this name already exists.");
                return;
            }

            boolean success = mainController.getFileOps().createFile(filePath.toString());
            if (success) {
                mainController.load(mainController.getCurrentDirectory());
                mainController.updateStatus("File created: " + name);
            } else {
                mainController.updateStatus("Failed to create file: " + name);
            }
        });
    }

    @FXML
    public void handleCreateFolder() {
        TextInputDialog dialog = new TextInputDialog("New Folder");
        dialog.setTitle("Create Folder");
        dialog.setHeaderText("Folder name");

        dialog.showAndWait().ifPresent(name -> {
            Path targetPath = mainController.getCurrentDirectory().resolve(name);
            if (Files.exists(targetPath)) {
                mainController.updateStatus("Folder already exists: " + name);
                showAlert("Folder Exists", "Cannot create folder", "A folder or file with this name already exists.");
                return;
            }

            boolean success = mainController.getFileOps().createDirectory(targetPath.toString());
            if (success) {
                mainController.load(mainController.getCurrentDirectory());
                mainController.updateStatus("Folder created: " + name);
            } else {
                mainController.updateStatus("Failed to create folder: " + name);
            }
        });
    }

    @FXML
    public void handleRename() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item == null) return;

        TextInputDialog dialog = new TextInputDialog(item.getName());
        dialog.setTitle("Rename");
        dialog.setHeaderText("Rename file");
        dialog.setContentText("New name:");

        dialog.showAndWait().ifPresent(newName -> {
            boolean success = mainController.getFileOps().renameFile(item.getPath().toString(), newName);
            if (success) {
                mainController.load(mainController.getCurrentDirectory());
                mainController.updateStatus("Renamed successfully");
            } else {
                mainController.updateStatus("Rename failed");
            }
        });
    }

    @FXML
    public void handleDelete() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete");
        confirm.setHeaderText("Move to Trash?");
        confirm.setContentText(item.getName());

        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                boolean success = mainController.getFileOps().softDelete(item.getPath());
                if (success) {
                    mainController.load(mainController.getCurrentDirectory());
                    mainController.updateStatus("Moved to trash");
                } else {
                    mainController.updateStatus("Delete failed");
                }
            }
        });
    }

    @FXML
    public void handleCopy() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item != null) {
            mainController.setClipboardItem(item);
            mainController.setCutMode(false);
            mainController.updateStatus("Copied: " + item.getName());
        }
    }

    @FXML
    public void handleCut() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item == null) return;

        mainController.setClipboardItem(item);
        mainController.setCutMode(true);
        mainController.updateStatus("Cut: " + item.getName());
    }

    @FXML
    public void handlePaste() {
        FileItem clipboardItem = mainController.getClipboardItem();
        if (clipboardItem == null) return;

        Path destination = mainController
                .getCurrentDirectory()
                .resolve(clipboardItem.getName());

        if (Files.exists(destination)) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("File Already Exists");
            alert.setHeaderText("A file or folder with the same name already exists.");
            alert.setContentText("Replace it?\n\n" + destination.getFileName());

            ButtonType replace = new ButtonType("Replace");
            ButtonType cancel = ButtonType.CANCEL;
            alert.getButtonTypes().setAll(replace, cancel);

            if (alert.showAndWait().orElse(cancel) != replace) {
                mainController.updateStatus("Paste cancelled");
                return;
            }
        }

        boolean success;
        if (mainController.isCutMode()) {
            success = mainController.getFileOps().moveFile(
                    clipboardItem.getPath().toString(),
                    destination.toString()
            );
        } else {
            success = mainController.getFileOps().copyFile(
                    clipboardItem.getPath().toString(),
                    destination.toString()
            );
        }

        if (success) {
            mainController.load(mainController.getCurrentDirectory());
            mainController.updateStatus(
                    (mainController.isCutMode() ? "Moved: " : "Copied: ")
                            + clipboardItem.getName()
            );
            mainController.setClipboardItem(null);
            mainController.setCutMode(false);
        } else {
            mainController.updateStatus("Paste failed");
        }
    }

    @FXML
    void openSelectedItem() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item != null) {
            mainController.getOpener().open(item);
        }
    }

    @FXML
    void openSelectedItemProperties() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item == null) return;

        String props = mainController.getOpener().getAdvancedProperties(item);
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Properties");
        dialog.setHeaderText(item.getName());
        dialog.setContentText(props);
        dialog.getDialogPane().setMinHeight(600);
        dialog.showAndWait();
    }

    @FXML
    void openLocation() {
        FileItem item = fileListView.getSelectionModel().getSelectedItem();
        if (item == null) return;

        Path folderPath = item.getPath().getParent();
        if (java.awt.Desktop.isDesktopSupported()) {
            try {
                java.awt.Desktop.getDesktop().open(folderPath.toFile());
            } catch (Exception e) {
                mainController.updateStatus("Failed to open location");
            }
        }
    }

    // ===== Insights =====

    @FXML
    private void toggleInsights() {
        boolean show = !insightsPane.isVisible();
        insightsPane.setVisible(show);
        insightsPane.setManaged(show);

        if (show) {
            insightsPane.setExpanded(true);
            generateDiskSpaceInsights();
            mainController.updateStatus("Directory insights generated");
        }
    }

    // ✅ MÉTHODE MISE À JOUR — Files/Folders = dossier courant, Camembert = disque C:\, TEXTES TOUJOURS NOIRS
    private void generateDiskSpaceInsights() {
        // 1. Calculer fichiers et dossiers du dossier courant
        ObservableList<FileItem> items = fileListView.getItems();
        if (items == null) {
            items = FXCollections.observableArrayList();
        }

        long fileCount = 0;
        long folderCount = 0;
        for (FileItem item : items) {
            if (item.isDirectory()) {
                folderCount++;
            } else {
                fileCount++;
            }
        }

        // Mettre à jour les labels (déjà forcés en noir dans initialize())
        filesCountLabel.setText(String.valueOf(fileCount));
        foldersCountLabel.setText(String.valueOf(folderCount));

        // 2. Calculer l'espace disque du disque C:\
        try {
            Path rootPath = Paths.get("C:\\");
            FileStore store = Files.getFileStore(rootPath);

            long totalSpace = store.getTotalSpace();
            long usableSpace = store.getUsableSpace();
            long usedSpace = totalSpace - usableSpace;

            double usedPercent = (double) usedSpace / totalSpace * 100;
            double freePercent = (double) usableSpace / totalSpace * 100;

            // Mettre à jour TOTAL SIZE avec la taille du disque
            totalSizeInsightLabel.setText(formatFileSize(totalSpace));

            // Camembert : espace disque
            storagePieChart.getData().clear();

            PieChart.Data usedData = new PieChart.Data("Used Space " + String.format("%.1f", usedPercent) + " %", usedSpace);
            storagePieChart.getData().add(usedData);

            PieChart.Data freeData = new PieChart.Data("Free Space " + String.format("%.1f", freePercent) + " %", usableSpace);
            storagePieChart.getData().add(freeData);

            // Couleurs avec contours blancs (visibles sur fond sombre)
            usedData.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-pie-color: #ff6b6b; -fx-stroke: white; -fx-stroke-width: 1;");
                }
            });

            freeData.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-pie-color: #ffc107; -fx-stroke: white; -fx-stroke-width: 1;");
                }
            });

            // 👇 Forcer la légende en NOIR (lisible dans tous les thèmes)
            Platform.runLater(() -> {
                try {
                    Node legend = storagePieChart.lookup(".chart-legend");
                    if (legend != null) {
                        legend.setStyle("-fx-text-fill: black;");
                        legend.lookupAll(".chart-legend-item").forEach(item -> {
                            item.setStyle("-fx-text-fill: black;");
                            var text = item.lookup(".text");
                            if (text != null) {
                                text.setStyle("-fx-fill: black;");
                            }
                        });
                    }
                } catch (Exception ignored) {}
            });

        } catch (Exception e) {
            System.err.println("Erreur disque : " + e.getMessage());
            totalSizeInsightLabel.setText("Error");
            storagePieChart.getData().clear();
            storagePieChart.getData().add(new PieChart.Data("Error", 1));
        }
    }

    // ===== Helpers =====

    private void updateStatusBar() {
        int totalItems = fileListView.getItems().size();
        int selectedItems = fileListView.getSelectionModel().getSelectedItems().size();
        long totalSize = fileListView.getItems().stream().mapToLong(FileItem::getSize).sum();

        itemCountLabel.setText(totalItems + " item" + (totalItems != 1 ? "s" : ""));
        selectedCountLabel.setText(selectedItems + " selected");
        totalSizeLabel.setText("Total: " + formatFileSize(totalSize));
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024.0));
        return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}