# SmartFileManager

SmartFileManager is a JavaFX desktop application for browsing, organizing, and previewing files. It provides a modern graphical interface with file operations, filtering, sorting, duplicate detection, file previews, and light and dark themes.

## Features

- Browse the local file system
- Create, rename, copy, cut, and delete files or folders
- Preview supported files directly in the application
- Search, filter, and sort files
- Detect duplicate files
- View file operations and history
- Switch between list and grid views
- Choose from default, light, and Dracula themes
- Categorize files by documents, images, audio, video, archives, code, and executables

## Technology

- Java 21
- JavaFX 21.0.4
- Maven
- FXML
- CSS

## Prerequisites

- JDK 21 or newer
- Maven 3.8 or newer

Verify the required tools are available:

```bash
java -version
mvn -version
```

## Getting Started

Clone the repository:

```bash
git clone https://github.com/chaimaebj/SmartFileManager.git
cd SmartFileManager
```

Run the application with Maven:

```bash
mvn clean javafx:run
```

### Platform scripts

On macOS or Linux:

```bash
./run.sh
```

On Windows:

```bat
run.bat
```

## Project Structure

```text
src/main/java/com/smartfilemanager/
├── core/
│   ├── filemanagement/  # Scanning, categorizing, and file operations
│   ├── models/          # Application data models
│   ├── reporting/       # Reporting support
│   └── rules/           # Filtering, sorting, search, and duplicate rules
└── ui/
    ├── controller/      # JavaFX controllers
    └── preview/         # Application entry point and theme management

src/main/resources/
├── css/                 # Application themes
├── fxml/                # JavaFX interface layouts
└── icons/               # Toolbar and file type icons
```

## Main Entry Point

The JavaFX application starts from:

```text
com.smartfilemanager.ui.preview.MainApp
```

## Build

Compile and package the project:

```bash
mvn clean package
```

## Themes

The interface supports multiple CSS themes:

- Default: `src/main/resources/css/styles.css`
- Light: `src/main/resources/css/styles-light.css`
- Dracula: `src/main/resources/css/styles-dracula.css`

## Contributing

Contributions are welcome. Fork the repository, create a feature branch, make your changes, and open a pull request.

## License

No license has been specified for this repository yet.
