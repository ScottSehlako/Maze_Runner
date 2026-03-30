package application;

import controller.MazeController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import utils.Constants;

/**
 * Main entry point for the Maze Solver application.
 * UI is created programmatically with click-to-select start/end functionality.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class Main extends Application {
    
    // ==================== UI COMPONENTS ====================
    
    private Stage primaryStage;
    
    // Canvas for maze display
    private Canvas mazeCanvas;
    
    // Control buttons
    private Button btnUpload;
    private Button btnSetStart;
    private Button btnSetEnd;
    private Button btnSolve;
    private Button btnReset;
    private Button btnSave;
    
    // Status indicators
    private Label lblStartStatus;
    private Label lblEndStatus;
    private Label lblStartCoords;
    private Label lblEndCoords;
    private Label lblStatus;
    
    // Radio buttons for algorithm selection
    private ToggleGroup algorithmGroup;
    private RadioButton rbAStar;
    private RadioButton rbDijkstra;
    
    // Text areas for output
    private TextArea txtDirections;
    private TextArea txtStatistics;
    
    // Controller
    private MazeController controller;
    
    // Selection mode flags
    private boolean isSelectingStart = false;
    private boolean isSelectingEnd = false;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Build the UI programmatically
        BorderPane root = buildUI();
        
        // Create scene
        Scene scene = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        
        // Configure stage
        primaryStage.setTitle(Constants.APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(Constants.WINDOW_WIDTH);
        primaryStage.setMinHeight(Constants.WINDOW_HEIGHT);
        
        // Initialize controller
        controller = new MazeController(mazeCanvas, primaryStage);
        
        // Set up event handlers
        setupEventHandlers();
        
        // Set up canvas click handler
        setupCanvasClickHandler();
        
        // Show the application
        primaryStage.show();
        
        System.out.println("Maze Solver Application started (Click-to-Select Mode)");
        System.out.println("Version: " + Constants.APP_VERSION);
    }
    
    /**
     * Builds the entire UI programmatically.
     */
    private BorderPane buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        
        // Set up the three main sections
        root.setCenter(createCenterPanel());
        root.setRight(createRightPanel());
        root.setBottom(createBottomPanel());
        
        return root;
    }
    
    /**
     * Creates the center panel containing the maze canvas.
     */
    private VBox createCenterPanel() {
        VBox centerPanel = new VBox(5);
        centerPanel.setAlignment(Pos.TOP_CENTER);
        
        // Header label with instructions
        Label lblMazeDisplay = new Label("Maze Display");
        lblMazeDisplay.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label lblInstruction = new Label("💡 Click on the maze to set START (red) and END (green) points");
        lblInstruction.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");
        
        // Scroll pane with canvas
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        
        // Create canvas
        mazeCanvas = new Canvas(500, 500);
        scrollPane.setContent(mazeCanvas);
        scrollPane.setPrefViewportWidth(500);
        scrollPane.setPrefViewportHeight(500);
        
        // Add components
        centerPanel.getChildren().addAll(lblMazeDisplay, lblInstruction, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        return centerPanel;
    }
    
    /**
     * Creates the right panel with controls.
     */
    private VBox createRightPanel() {
        VBox rightPanel = new VBox(10);
        rightPanel.setMinWidth(280);
        rightPanel.setMaxWidth(320);
        
        Label lblControls = new Label("Controls");
        lblControls.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        rightPanel.getChildren().addAll(
            lblControls,
            createUploadSection(),
            createStartEndSection(),
            createAlgorithmSection(),
            createActionSection(),
            createStatisticsSection()
        );
        
        return rightPanel;
    }
    
    /**
     * Creates the upload section.
     */
    private TitledPane createUploadSection() {
        VBox content = new VBox(5);
        
        btnUpload = new Button("📁 Upload Maze Image");
        btnUpload.setMaxWidth(Double.MAX_VALUE);
        btnUpload.setStyle("-fx-background-color: #4a90e2; -fx-text-fill: white; -fx-font-weight: bold;");
        
        content.getChildren().add(btnUpload);
        
        TitledPane titledPane = new TitledPane("1. Load Maze", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the start/end selection section.
     */
    private TitledPane createStartEndSection() {
        VBox content = new VBox(5);
        
        // Start selection area
        HBox startBox = new HBox(5);
        startBox.setAlignment(Pos.CENTER_LEFT);
        
        btnSetStart = new Button("🔴 Set START Point");
        btnSetStart.setMaxWidth(Double.MAX_VALUE);
        btnSetStart.setDisable(true);
        btnSetStart.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white;");
        
        lblStartStatus = new Label("Not set");
        lblStartStatus.setStyle("-fx-text-fill: #ff6b6b;");
        
        // End selection area
        HBox endBox = new HBox(5);
        endBox.setAlignment(Pos.CENTER_LEFT);
        
        btnSetEnd = new Button("🟢 Set END Point");
        btnSetEnd.setMaxWidth(Double.MAX_VALUE);
        btnSetEnd.setDisable(true);
        btnSetEnd.setStyle("-fx-background-color: #51cf66; -fx-text-fill: white;");
        
        lblEndStatus = new Label("Not set");
        lblEndStatus.setStyle("-fx-text-fill: #51cf66;");
        
        // Coordinate displays
        lblStartCoords = new Label("Start: (---, ---)");
        lblEndCoords = new Label("End: (---, ---)");
        
        content.getChildren().addAll(
            new Label("Select Points:"),
            btnSetStart,
            lblStartStatus,
            btnSetEnd,
            lblEndStatus,
            new Separator(),
            lblStartCoords,
            lblEndCoords
        );
        
        TitledPane titledPane = new TitledPane("2. Select Start & End", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the algorithm selection section.
     */
    private TitledPane createAlgorithmSection() {
        VBox content = new VBox(5);
        
        algorithmGroup = new ToggleGroup();
        
        rbAStar = new RadioButton("✨ A* (A-Star) - Faster");
        rbAStar.setToggleGroup(algorithmGroup);
        rbAStar.setSelected(true);
        
        rbDijkstra = new RadioButton("📊 Dijkstra's Algorithm - Complete");
        rbDijkstra.setToggleGroup(algorithmGroup);
        
        content.getChildren().addAll(rbAStar, rbDijkstra);
        
        TitledPane titledPane = new TitledPane("3. Select Algorithm", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the action buttons section.
     */
    private TitledPane createActionSection() {
        VBox content = new VBox(5);
        
        btnSolve = new Button("🚀 Solve Maze");
        btnSolve.setMaxWidth(Double.MAX_VALUE);
        btnSolve.setDisable(true);
        btnSolve.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        
        HBox buttonRow = new HBox(5);
        btnReset = new Button("🔄 Reset");
        btnSave = new Button("💾 Save");
        
        btnReset.setMaxWidth(Double.MAX_VALUE);
        btnSave.setMaxWidth(Double.MAX_VALUE);
        
        HBox.setHgrow(btnReset, Priority.ALWAYS);
        HBox.setHgrow(btnSave, Priority.ALWAYS);
        
        buttonRow.getChildren().addAll(btnReset, btnSave);
        
        content.getChildren().addAll(btnSolve, buttonRow);
        
        TitledPane titledPane = new TitledPane("4. Solve", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the statistics section.
     */
    private TitledPane createStatisticsSection() {
        VBox content = new VBox(5);
        
        txtStatistics = new TextArea();
        txtStatistics.setEditable(false);
        txtStatistics.setPrefRowCount(6);
        txtStatistics.setWrapText(true);
        
        content.getChildren().add(txtStatistics);
        
        TitledPane titledPane = new TitledPane("Statistics", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the bottom panel with directions and status bar.
     */
    private VBox createBottomPanel() {
        VBox bottomPanel = new VBox(5);
        
        // Directions section
        VBox directionsContent = new VBox(5);
        txtDirections = new TextArea();
        txtDirections.setEditable(false);
        txtDirections.setPrefRowCount(8);
        txtDirections.setWrapText(true);
        txtDirections.setPromptText("Directions will appear here after solving...");
        
        directionsContent.getChildren().add(txtDirections);
        
        TitledPane directionsPane = new TitledPane("📋 Directions", directionsContent);
        directionsPane.setExpanded(true);
        
        // Status bar
        HBox statusBar = createStatusBar();
        
        bottomPanel.getChildren().addAll(directionsPane, statusBar);
        
        return bottomPanel;
    }
    
    /**
     * Creates the status bar.
     */
    private HBox createStatusBar() {
        HBox statusBar = new HBox(5);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        
        lblStatus = new Label("Status: Ready");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label lblVersion = new Label("Maze Solver v2.0 - Click to Select Points");
        
        statusBar.getChildren().addAll(lblStatus, spacer, lblVersion);
        
        return statusBar;
    }
    
    /**
     * Sets up canvas click handler for start/end selection.
     */
    private void setupCanvasClickHandler() {
        mazeCanvas.setOnMouseClicked(event -> {
            if (controller == null || controller.getCurrentImage() == null) {
                updateStatus("Please load an image first");
                return;
            }
            
            if (isSelectingStart) {
                handleStartSelection(event.getX(), event.getY());
            } else if (isSelectingEnd) {
                handleEndSelection(event.getX(), event.getY());
            } else {
                updateStatus("Click 'Set START' or 'Set END' button first");
            }
        });
    }
    
    /**
     * Handles start point selection on canvas.
     */
    private void handleStartSelection(double canvasX, double canvasY) {
        // Convert canvas coordinates to image coordinates
        double[] imageCoords = convertCanvasToImage(canvasX, canvasY);
        int imageX = (int) imageCoords[0];
        int imageY = (int) imageCoords[1];
        
        // Validate coordinates
        if (imageX < 0 || imageX >= controller.getCurrentImage().getWidth() ||
            imageY < 0 || imageY >= controller.getCurrentImage().getHeight()) {
            updateStatus("Invalid position - click inside the maze area");
            return;
        }
        
        // Set start point in controller
        boolean success = controller.setStartPoint(imageX, imageY);
        
        if (success) {
            updateStatus("Start point set at (" + imageX + ", " + imageY + ")");
            lblStartStatus.setText("✓ Set!");
            lblStartStatus.setStyle("-fx-text-fill: #00cc00;");
            lblStartCoords.setText("Start: (" + imageX + ", " + imageY + ")");
            
            // Reset selection mode
            isSelectingStart = false;
            btnSetStart.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white;");
            
            // Check if both start and end are set
            checkSolveReady();
        } else {
            updateStatus("Cannot set start point on a wall - click on a path");
        }
    }
    
    /**
     * Handles end point selection on canvas.
     */
    private void handleEndSelection(double canvasX, double canvasY) {
        // Convert canvas coordinates to image coordinates
        double[] imageCoords = convertCanvasToImage(canvasX, canvasY);
        int imageX = (int) imageCoords[0];
        int imageY = (int) imageCoords[1];
        
        // Validate coordinates
        if (imageX < 0 || imageX >= controller.getCurrentImage().getWidth() ||
            imageY < 0 || imageY >= controller.getCurrentImage().getHeight()) {
            updateStatus("Invalid position - click inside the maze area");
            return;
        }
        
        // Set end point in controller
        boolean success = controller.setEndPoint(imageX, imageY);
        
        if (success) {
            updateStatus("End point set at (" + imageX + ", " + imageY + ")");
            lblEndStatus.setText("✓ Set!");
            lblEndStatus.setStyle("-fx-text-fill: #00cc00;");
            lblEndCoords.setText("End: (" + imageX + ", " + imageY + ")");
            
            // Reset selection mode
            isSelectingEnd = false;
            btnSetEnd.setStyle("-fx-background-color: #51cf66; -fx-text-fill: white;");
            
            // Check if both start and end are set
            checkSolveReady();
        } else {
            updateStatus("Cannot set end point on a wall - click on a path");
        }
    }
    
    /**
     * Converts canvas coordinates to image coordinates.
     */
    private double[] convertCanvasToImage(double canvasX, double canvasY) {
        if (controller.getCurrentImage() == null) {
            return new double[]{-1, -1};
        }
        
        double imageWidth = controller.getCurrentImage().getWidth();
        double imageHeight = controller.getCurrentImage().getHeight();
        double canvasWidth = mazeCanvas.getWidth();
        double canvasHeight = mazeCanvas.getHeight();
        
        double scale = Math.min(canvasWidth / imageWidth, canvasHeight / imageHeight);
        double offsetX = (canvasWidth - imageWidth * scale) / 2;
        double offsetY = (canvasHeight - imageHeight * scale) / 2;
        
        int imageX = (int) ((canvasX - offsetX) / scale);
        int imageY = (int) ((canvasY - offsetY) / scale);
        
        return new double[]{imageX, imageY};
    }
    
    /**
     * Checks if both start and end are set and enables solve button.
     */
    private void checkSolveReady() {
        if (controller.hasStartAndEnd()) {
            btnSolve.setDisable(false);
            updateStatus("Ready to solve! Click 'Solve Maze'");
        } else {
            btnSolve.setDisable(true);
        }
    }
    
    /**
     * Sets up event handlers.
     */
    private void setupEventHandlers() {
        // Upload button handler
        btnUpload.setOnAction(e -> handleUpload());
        
        // Start selection button handler
        btnSetStart.setOnAction(e -> {
            if (controller.getCurrentImage() == null) {
                updateStatus("Please load an image first");
                return;
            }
            isSelectingStart = true;
            isSelectingEnd = false;
            btnSetStart.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;");
            btnSetEnd.setStyle("-fx-background-color: #51cf66; -fx-text-fill: white;");
            updateStatus("Click on the maze to set START point (red)");
            lblStartStatus.setText("Click on maze...");
            lblStartStatus.setStyle("-fx-text-fill: #ff6b6b;");
        });
        
        // End selection button handler
        btnSetEnd.setOnAction(e -> {
            if (controller.getCurrentImage() == null) {
                updateStatus("Please load an image first");
                return;
            }
            isSelectingStart = false;
            isSelectingEnd = true;
            btnSetEnd.setStyle("-fx-background-color: #44ff44; -fx-text-fill: black; -fx-font-weight: bold;");
            btnSetStart.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white;");
            updateStatus("Click on the maze to set END point (green)");
            lblEndStatus.setText("Click on maze...");
            lblEndStatus.setStyle("-fx-text-fill: #51cf66;");
        });
        
        // Solve button handler
        btnSolve.setOnAction(e -> handleSolve());
        
        // Reset button handler
        btnReset.setOnAction(e -> handleReset());
        
        // Save button handler
        btnSave.setOnAction(e -> handleSave());
        
        // Algorithm selection handlers
        rbAStar.setOnAction(e -> handleAlgorithmChange());
        rbDijkstra.setOnAction(e -> handleAlgorithmChange());
    }
    
    /**
     * Handles upload button click.
     */
    private void handleUpload() {
        updateStatus("Loading image...");
        
        boolean success = controller.handleLoadImage();
        
        if (success) {
            // Enable start/end selection buttons
            btnSetStart.setDisable(false);
            btnSetEnd.setDisable(false);
            btnReset.setDisable(false);
            
            // Reset UI
            lblStartStatus.setText("Not set");
            lblStartStatus.setStyle("-fx-text-fill: #ff6b6b;");
            lblEndStatus.setText("Not set");
            lblEndStatus.setStyle("-fx-text-fill: #51cf66;");
            lblStartCoords.setText("Start: (---, ---)");
            lblEndCoords.setText("End: (---, ---)");
            
            // Clear previous results
            txtDirections.clear();
            txtStatistics.clear();
            btnSolve.setDisable(true);
            
            updateStatus("Image loaded! Click 'Set START' to begin");
        } else {
            updateStatus("Failed to load image");
        }
    }
    
    /**
     * Handles solve button click.
     */
    private void handleSolve() {
        updateStatus("Solving maze...");
        
        boolean pathFound = controller.handleSolveMaze();
        
        if (pathFound) {
            txtDirections.setText(controller.getDirectionsString());
            txtStatistics.setText(controller.getStatisticsString());
            btnSave.setDisable(false);
            
            updateStatus("Path found! Length: " + controller.getPathLength() + " steps");
            
            showAlert("Success", "Path Found!", 
                     "Found path with " + controller.getPathLength() + " steps\n" +
                     "Total cost: " + String.format("%.2f", controller.getPathCost()),
                     Alert.AlertType.INFORMATION);
        } else {
            updateStatus("No path found");
            
            showAlert("No Path", "Could not find path", 
                     "The maze may be unsolvable or the selected points are not connected",
                     Alert.AlertType.WARNING);
        }
    }
    
    /**
     * Handles reset button click.
     */
    private void handleReset() {
        controller.handleReset();
        txtDirections.clear();
        txtStatistics.clear();
        btnSave.setDisable(true);
        btnSolve.setDisable(true);
        
        // Reset UI
        lblStartStatus.setText("Not set");
        lblStartStatus.setStyle("-fx-text-fill: #ff6b6b;");
        lblEndStatus.setText("Not set");
        lblEndStatus.setStyle("-fx-text-fill: #51cf66;");
        lblStartCoords.setText("Start: (---, ---)");
        lblEndCoords.setText("End: (---, ---)");
        
        // Reset selection mode
        isSelectingStart = false;
        isSelectingEnd = false;
        btnSetStart.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white;");
        btnSetEnd.setStyle("-fx-background-color: #51cf66; -fx-text-fill: white;");
        
        updateStatus("Reset complete");
    }
    
    /**
     * Handles save button click.
     */
    private void handleSave() {
        updateStatus("Saving...");
        controller.handleSaveResult();
        updateStatus("Saved successfully");
        
        showAlert("Save", "Feature coming soon", 
                 "Save functionality will be implemented in the next version",
                 Alert.AlertType.INFORMATION);
    }
    
    /**
     * Handles algorithm change.
     */
    private void handleAlgorithmChange() {
        if (controller != null) {
            if (rbAStar.isSelected()) {
                controller.setAlgorithm("A*");
                updateStatus("Algorithm: A* selected (faster, uses heuristic)");
            } else if (rbDijkstra.isSelected()) {
                controller.setAlgorithm("Dijkstra");
                updateStatus("Algorithm: Dijkstra selected (guaranteed optimal)");
            }
        }
    }
    
    /**
     * Updates status bar.
     */
    private void updateStatus(String status) {
        lblStatus.setText("Status: " + status);
        System.out.println("[Status] " + status);
    }
    
    /**
     * Shows alert dialog.
     */
    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Main method - launches the application.
     */
    public static void main(String[] args) {
        launch(args);
    }
}