package utils;

import javafx.scene.paint.Color;

/**
 * Application-wide constants
 */
public class Constants {
    
    // Application info
    public static final String APP_TITLE = "Maze Solver - Graph-Based Path Finding";
    public static final String APP_VERSION = "1.0";
    
    // Window dimensions
    public static final int WINDOW_WIDTH = 1000;
    public static final int WINDOW_HEIGHT = 700;
    public static final int MAZE_DISPLAY_WIDTH = 500;
    public static final int MAZE_DISPLAY_HEIGHT = 500;
    
    // Colors for classification
    public static final Color COLOR_WALL = Color.BLACK;
    public static final Color COLOR_PATH = Color.WHITE;
    public static final Color COLOR_START = Color.RED;
    public static final Color COLOR_END = Color.GREEN;
    public static final Color COLOR_SOLUTION = Color.BLUE;
    public static final Color COLOR_SOLUTION_ALT = Color.MAGENTA;
    
    // Color thresholds (for detection)
    public static final double COLOR_TOLERANCE = 0.1; // 10% tolerance
    
    // Image processing
    public static final int GRID_CELL_SIZE = 5; // Group pixels into cells (for performance)
    public static final boolean USE_GRID = true; // Use grid-based nodes vs pixel-based
    
    // Path finding
    public static final double DEFAULT_EDGE_WEIGHT = 1.0;
    public static final double DIAGONAL_WEIGHT = 1.4; // √2 approx
    
    // File types
    public static final String[] SUPPORTED_IMAGE_FORMATS = 
        {"*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif"};
    
    // Direction strings
    public static final String DIR_UP = "Up";
    public static final String DIR_DOWN = "Down";
    public static final String DIR_LEFT = "Left";
    public static final String DIR_RIGHT = "Right";
}