package processing;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import model.NodeType;
import utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Classifies pixels in a maze image into NodeTypes
 * Rule-based classification (no ML needed)
 */
public class MazeClassifier {
    
    private Image image;
    private int width;
    private int height;
    private PixelReader pixelReader;
    
    // Classification results
    private NodeType[][] classifiedGrid;
    private List<PixelInfo> startPixels;
    private List<PixelInfo> endPixels;
    
    /**
     * Inner class to store pixel information
     */
    public static class PixelInfo {
        public int x;
        public int y;
        public Color color;
        public NodeType type;
        
        public PixelInfo(int x, int y, Color color, NodeType type) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.type = type;
        }
    }
    
    public MazeClassifier(Image image) {
        this.image = image;
        this.width = (int) image.getWidth();
        this.height = (int) image.getHeight();
        this.pixelReader = image.getPixelReader();
        this.startPixels = new ArrayList<>();
        this.endPixels = new ArrayList<>();
        
        // Initialize classification grid
        if (Constants.USE_GRID) {
            int gridWidth = width / Constants.GRID_CELL_SIZE + 1;
            int gridHeight = height / Constants.GRID_CELL_SIZE + 1;
            this.classifiedGrid = new NodeType[gridWidth][gridHeight];
        } else {
            this.classifiedGrid = new NodeType[width][height];
        }
    }
    
    /**
     * Classify the entire image
     */
    public void classify() {
        System.out.println("Classifying image: " + width + "x" + height);
        
        if (Constants.USE_GRID) {
            classifyGridBased();
        } else {
            classifyPixelBased();
        }
        
        System.out.println("Classification complete. Found " + 
                           startPixels.size() + " start pixels, " + 
                           endPixels.size() + " end pixels");
    }
    
    /**
     * Classify using grid cells (for performance)
     */
    private void classifyGridBased() {
        int cellSize = Constants.GRID_CELL_SIZE;
        int gridWidth = width / cellSize + 1;
        int gridHeight = height / cellSize + 1;
        
        for (int gx = 0; gx < gridWidth; gx++) {
            for (int gy = 0; gy < gridHeight; gy++) {
                // Sample the center of the cell
                int x = Math.min(gx * cellSize + cellSize/2, width - 1);
                int y = Math.min(gy * cellSize + cellSize/2, height - 1);
                
                Color color = pixelReader.getColor(x, y);
                NodeType type = classifyColor(color);
                classifiedGrid[gx][gy] = type;
                
                // Track special pixels
                if (type == NodeType.START) {
                    startPixels.add(new PixelInfo(x, y, color, type));
                } else if (type == NodeType.END) {
                    endPixels.add(new PixelInfo(x, y, color, type));
                }
            }
        }
    }
    
    /**
     * Classify every pixel (accurate but slower)
     */
    private void classifyPixelBased() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color color = pixelReader.getColor(x, y);
                NodeType type = classifyColor(color);
                classifiedGrid[x][y] = type;
                
                // Track special pixels
                if (type == NodeType.START) {
                    startPixels.add(new PixelInfo(x, y, color, type));
                } else if (type == NodeType.END) {
                    endPixels.add(new PixelInfo(x, y, color, type));
                }
            }
        }
    }
    
    /**
     * Classify a single color based on rules
     */
    private NodeType classifyColor(Color color) {
        // Check for red (start)
        if (isRed(color)) {
            return NodeType.START;
        }
        
        // Check for green (end)
        if (isGreen(color)) {
            return NodeType.END;
        }
        
        // Check for black (wall)
        if (isBlack(color)) {
            return NodeType.WALL;
        }
        
        // Default to path (white/other)
        return NodeType.PATH;
    }
    
    /**
     * Check if color is red (start point)
     */
    private boolean isRed(Color color) {
        return color.getRed() > 0.7 && 
               color.getGreen() < 0.3 && 
               color.getBlue() < 0.3;
    }
    
    /**
     * Check if color is green (end point)
     */
    private boolean isGreen(Color color) {
        return color.getRed() < 0.3 && 
               color.getGreen() > 0.7 && 
               color.getBlue() < 0.3;
    }
    
    /**
     * Check if color is black/dark (wall)
     */
    private boolean isBlack(Color color) {
        // Wall if all channels are low
        return color.getRed() < 0.3 && 
               color.getGreen() < 0.3 && 
               color.getBlue() < 0.3;
    }
    
    /**
     * Get classification at specific coordinates
     */
    public NodeType getClassification(int x, int y) {
        if (Constants.USE_GRID) {
            int gx = x / Constants.GRID_CELL_SIZE;
            int gy = y / Constants.GRID_CELL_SIZE;
            
            if (gx >= 0 && gx < classifiedGrid.length && 
                gy >= 0 && gy < classifiedGrid[0].length) {
                return classifiedGrid[gx][gy];
            }
        } else {
            if (x >= 0 && x < classifiedGrid.length && 
                y >= 0 && y < classifiedGrid[0].length) {
                return classifiedGrid[x][y];
            }
        }
        return NodeType.WALL; // Default to wall if out of bounds
    }
    
    /**
     * Get the classified grid
     */
    public NodeType[][] getClassifiedGrid() {
        return classifiedGrid;
    }
    
    /**
     * Get start pixels found
     */
    public List<PixelInfo> getStartPixels() {
        return startPixels;
    }
    
    /**
     * Get end pixels found
     */
    public List<PixelInfo> getEndPixels() {
        return endPixels;
    }
    
    /**
     * Get the average start position
     */
    public PixelInfo getAverageStart() {
        if (startPixels.isEmpty()) return null;
        
        int avgX = 0, avgY = 0;
        for (PixelInfo p : startPixels) {
            avgX += p.x;
            avgY += p.y;
        }
        avgX /= startPixels.size();
        avgY /= startPixels.size();
        
        return new PixelInfo(avgX, avgY, Constants.COLOR_START, NodeType.START);
    }
    
    /**
     * Get the average end position
     */
    public PixelInfo getAverageEnd() {
        if (endPixels.isEmpty()) return null;
        
        int avgX = 0, avgY = 0;
        for (PixelInfo p : endPixels) {
            avgX += p.x;
            avgY += p.y;
        }
        avgX /= endPixels.size();
        avgY /= endPixels.size();
        
        return new PixelInfo(avgX, avgY, Constants.COLOR_END, NodeType.END);
    }
}