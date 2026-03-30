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
 * Main JavaFX application for Maze Solver.
 * UI is created programmatically without FXML and without CSS.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class MazeSolverApp extends Application {
    
    // ==================== UI COMPONENTS ====================
    
    private Stage primaryStage;
    private Scene mainScene;
    
    // Canvas for maze display
    private Canvas mazeCanvas;
    
    // Control buttons
    private Button btnUpload;
    private Button btnSolve;
    private Button btnReset;
    private Button btnSave;
    
    // Radio buttons for algorithm selection
    private ToggleGroup algorithmGroup;
    private RadioButton rbAStar;
    private RadioButton rbDijkstra;
    
    // Labels for information display
    private Label lblStart;
    private Label lblEnd;
    private Label lblStatus;
    
    // Text areas for output
    private TextArea txtDirections;
    private TextArea txtStatistics;
    
    // Controller
    private MazeController controller;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Build the UI programmatically (no CSS)
        BorderPane root = buildUI();
        
        // Create scene - no CSS stylesheet needed
        mainScene = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        
        // Configure stage
        primaryStage.setTitle(Constants.APP_TITLE);
        primaryStage.setScene(mainScene);
        primaryStage.setMinWidth(Constants.WINDOW_WIDTH);
        primaryStage.setMinHeight(Constants.WINDOW_HEIGHT);
        
        // Initialize controller
        controller = new MazeController(mazeCanvas, primaryStage);
        
        // Set up event handlers
        setupEventHandlers();
        
        // Show the application
        primaryStage.show();
        
        System.out.println("Maze Solver Application started (Pure JavaFX UI)");
        System.out.println("Version: " + Constants.APP_VERSION);
    }
    
    /**
     * Builds the entire UI programmatically.
     * 
     * @return BorderPane containing all UI elements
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
     * 
     * @return VBox with canvas and header
     */
    private VBox createCenterPanel() {
        VBox centerPanel = new VBox(5);
        centerPanel.setAlignment(Pos.TOP_CENTER);
        
        // Header label
        Label lblMazeDisplay = new Label("Maze Display");
        lblMazeDisplay.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // Scroll pane with canvas (for scrolling if canvas is large)
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        
        // Create canvas (fixed size initially)
        mazeCanvas = new Canvas(500, 500);
        scrollPane.setContent(mazeCanvas);
        
        // Allow canvas to resize with scroll pane
        scrollPane.setPrefViewportWidth(500);
        scrollPane.setPrefViewportHeight(500);
        
        // Add components to panel
        centerPanel.getChildren().addAll(lblMazeDisplay, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        return centerPanel;
    }
    
    /**
     * Creates the right panel with all controls.
     * 
     * @return VBox containing all control elements
     */
    private VBox createRightPanel() {
        VBox rightPanel = new VBox(10);
        rightPanel.setMinWidth(280);
        rightPanel.setMaxWidth(320);
        
        // Title
        Label lblControls = new Label("Controls");
        lblControls.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // Create all control sections
        rightPanel.getChildren().addAll(
            lblControls,
            createUploadSection(),
            createAlgorithmSection(),
            createActionSection(),
            createStatisticsSection()
        );
        
        return rightPanel;
    }
    
    /**
     * Creates the upload section.
     * 
     * @return TitledPane with upload controls
     */
    private TitledPane createUploadSection() {
        VBox content = new VBox(5);
        
        // Upload button
        btnUpload = new Button("Upload Maze Image");
        btnUpload.setMaxWidth(Double.MAX_VALUE);
        
        // Start and end labels
        lblStart = new Label("Start: Not loaded");
        lblEnd = new Label("End: Not loaded");
        
        content.getChildren().addAll(btnUpload, lblStart, lblEnd);
        
        TitledPane titledPane = new TitledPane("1. Load Maze", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the algorithm selection section.
     * 
     * @return TitledPane with radio buttons
     */
    private TitledPane createAlgorithmSection() {
        VBox content = new VBox(5);
        
        // Create toggle group
        algorithmGroup = new ToggleGroup();
        
        // A* radio button
        rbAStar = new RadioButton("A* (A-Star)");
        rbAStar.setToggleGroup(algorithmGroup);
        rbAStar.setSelected(true);
        
        // Dijkstra radio button
        rbDijkstra = new RadioButton("Dijkstra's Algorithm");
        rbDijkstra.setToggleGroup(algorithmGroup);
        
        content.getChildren().addAll(rbAStar, rbDijkstra);
        
        TitledPane titledPane = new TitledPane("2. Select Algorithm", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the action buttons section.
     * 
     * @return TitledPane with action buttons
     */
    private TitledPane createActionSection() {
        VBox content = new VBox(5);
        
        // Solve button
        btnSolve = new Button("Solve Maze");
        btnSolve.setMaxWidth(Double.MAX_VALUE);
        btnSolve.setDisable(true);
        
        // Reset and Save buttons in HBox
        HBox buttonRow = new HBox(5);
        btnReset = new Button("Reset");
        btnSave = new Button("Save");
        
        btnReset.setMaxWidth(Double.MAX_VALUE);
        btnSave.setMaxWidth(Double.MAX_VALUE);
        
        HBox.setHgrow(btnReset, Priority.ALWAYS);
        HBox.setHgrow(btnSave, Priority.ALWAYS);
        
        buttonRow.getChildren().addAll(btnReset, btnSave);
        
        content.getChildren().addAll(btnSolve, buttonRow);
        
        TitledPane titledPane = new TitledPane("3. Solve", content);
        titledPane.setExpanded(true);
        
        return titledPane;
    }
    
    /**
     * Creates the statistics section.
     * 
     * @return TitledPane with statistics text area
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
     * 
     * @return VBox containing directions and status
     */
    private VBox createBottomPanel() {
        VBox bottomPanel = new VBox(5);
        
        // Directions section (as TitledPane)
        VBox directionsContent = new VBox(5);
        txtDirections = new TextArea();
        txtDirections.setEditable(false);
        txtDirections.setPrefRowCount(8);
        txtDirections.setWrapText(true);
        
        directionsContent.getChildren().add(txtDirections);
        
        TitledPane directionsPane = new TitledPane("Directions", directionsContent);
        directionsPane.setExpanded(true);
        
        // Status bar
        HBox statusBar = createStatusBar();
        
        bottomPanel.getChildren().addAll(directionsPane, statusBar);
        
        return bottomPanel;
    }
    
    /**
     * Creates the status bar at the bottom.
     * 
     * @return HBox containing status information
     */
    private HBox createStatusBar() {
        HBox statusBar = new HBox(5);
        // Simple inline styling instead of CSS
        statusBar.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 5;");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        
        lblStatus = new Label("Status: Ready");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label lblVersion = new Label("Maze Solver v1.0");
        
        statusBar.getChildren().addAll(lblStatus, spacer, lblVersion);
        
        return statusBar;
    }
    
    /**
     * Sets up all event handlers for UI components.
     */
    private void setupEventHandlers() {
        // Upload button handler
        btnUpload.setOnAction(e -> handleUpload());
        
        // Solve button handler
        btnSolve.setOnAction(e -> handleSolve());
        
        // Reset button handler
        btnReset.setOnAction(e -> handleReset());
        
        // Save button handler
        btnSave.setOnAction(e -> handleSave());
        
        // Algorithm selection handlers
        rbAStar.setOnAction(e -> handleAlgorithmChange());
        rbDijkstra.setOnAction(e -> handleAlgorithmChange());
        
        // Canvas resize handling
        mazeCanvas.widthProperty().addListener((obs, oldVal, newVal) -> {
            if (controller != null && controller.getCurrentImage() != null) {
                controller.handleReset();
            }
        });
        
        mazeCanvas.heightProperty().addListener((obs, oldVal, newVal) -> {
            if (controller != null && controller.getCurrentImage() != null) {
                controller.handleReset();
            }
        });
    }
    
    /**
     * Handles upload button click.
     */
    private void handleUpload() {
        updateStatus("Loading image...");
        
        boolean success = controller.handleLoadImage();
        
        if (success) {
            btnSolve.setDisable(false);
            btnReset.setDisable(false);
            
            // Update labels
            if (controller.getStartNode() != null) {
                lblStart.setText("Start: (" + controller.getStartNode().getX() + 
                                ", " + controller.getStartNode().getY() + ")");
            } else {
                lblStart.setText("Start: Not found");
            }
            
            if (controller.getEndNode() != null) {
                lblEnd.setText("End: (" + controller.getEndNode().getX() + 
                              ", " + controller.getEndNode().getY() + ")");
            } else {
                lblEnd.setText("End: Not found");
            }
            
            // Clear previous results
            txtDirections.clear();
            txtStatistics.clear();
            
            updateStatus("Image loaded successfully");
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
            // Update directions display
            txtDirections.setText(controller.getDirectionsString());
            
            // Update statistics
            txtStatistics.setText(controller.getStatisticsString());
            
            // Enable save button
            btnSave.setDisable(false);
            
            updateStatus("Path found! Length: " + controller.getPathLength() + " steps");
            
            // Show success alert (optional)
            showAlert("Success", "Path found!", 
                     "Found path with " + controller.getPathLength() + " steps",
                     Alert.AlertType.INFORMATION);
        } else {
            updateStatus("No path found");
            
            showAlert("No Path", "Could not find path", 
                     "The maze may be unsolvable or start/end not properly detected",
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
                updateStatus("Algorithm: A* selected");
            } else if (rbDijkstra.isSelected()) {
                controller.setAlgorithm("Dijkstra");
                updateStatus("Algorithm: Dijkstra selected");
            }
        }
    }
    
    /**
     * Updates the status bar text.
     * 
     * @param status Status message
     */
    private void updateStatus(String status) {
        lblStatus.setText("Status: " + status);
        System.out.println("[Status] " + status);
    }
    
    /**
     * Shows an alert dialog.
     * 
     * @param title Alert title
     * @param header Alert header
     * @param content Alert content
     * @param type Alert type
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
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}