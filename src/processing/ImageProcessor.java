package processing;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import model.Graph;
import model.Node;
import model.NodeType;
import utils.Constants;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

/**
 * Handles image loading and graph construction from maze images
 */
public class ImageProcessor {
    
    private Image originalImage;
    private MazeClassifier classifier;
    private Graph graph;
    
    /**
     * Load an image from file
     */
    public Image loadImage(File file) throws FileNotFoundException {
        try {
            FileInputStream fis = new FileInputStream(file);
            originalImage = new Image(fis);
            System.out.println("Image loaded: " + file.getName() + 
                               " (" + originalImage.getWidth() + "x" + 
                               originalImage.getHeight() + ")");
            return originalImage;
        } catch (Exception e) {
            throw new FileNotFoundException("Could not load image: " + e.getMessage());
        }
    }
    
    /**
     * Process the loaded image and build a graph
     */
    public Graph processImage(Image image) {
        this.originalImage = image;
        this.classifier = new MazeClassifier(image);
        
        // Step 1: Classify the image
        classifier.classify();
        
        // Step 2: Build graph from classification
        this.graph = buildGraph();
        
        return graph;
    }
    
    /**
     * Build a graph from the classified image
     */
    private Graph buildGraph() {
        Graph graph = new Graph();
        
        if (Constants.USE_GRID) {
            buildGridGraph(graph);
        } else {
            buildPixelGraph(graph);
        }
        
        System.out.println("Graph built: " + graph.getNodeCount() + " nodes, " + 
                           graph.getEdgeCount() + " edges");
        
        return graph;
    }
    
    /**
     * Build graph using grid cells (more efficient)
     */
    private void buildGridGraph(Graph graph) {
        int cellSize = Constants.GRID_CELL_SIZE;
        int gridWidth = (int) (originalImage.getWidth() / cellSize) + 1;
        int gridHeight = (int) (originalImage.getHeight() / cellSize) + 1;
        
        Node[][] nodes = new Node[gridWidth][gridHeight];
        
        // Create nodes for each grid cell
        for (int gx = 0; gx < gridWidth; gx++) {
            for (int gy = 0; gy < gridHeight; gy++) {
                int x = gx * cellSize + cellSize/2;
                int y = gy * cellSize + cellSize/2;
                
                // Ensure coordinates are within image bounds
                x = Math.min(x, (int) originalImage.getWidth() - 1);
                y = Math.min(y, (int) originalImage.getHeight() - 1);
                
                NodeType type = classifier.getClassification(x, y);
                
                // Only create nodes for PATH, START, END (skip walls)
                if (type != NodeType.WALL) {
                    Node node = new Node(x, y, type);
                    graph.addNode(node);
                    nodes[gx][gy] = node;
                }
            }
        }
        
        // Add edges between adjacent nodes (4-directional)
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        
        for (int gx = 0; gx < gridWidth; gx++) {
            for (int gy = 0; gy < gridHeight; gy++) {
                Node currentNode = nodes[gx][gy];
                if (currentNode == null) continue;
                
                // Check all 4 directions
                for (int d = 0; d < 4; d++) {
                    int nx = gx + dx[d];
                    int ny = gy + dy[d];
                    
                    if (nx >= 0 && nx < gridWidth && ny >= 0 && ny < gridHeight) {
                        Node neighbor = nodes[nx][ny];
                        if (neighbor != null) {
                            // Add edge between adjacent path nodes
                            graph.addEdge(currentNode, neighbor, Constants.DEFAULT_EDGE_WEIGHT);
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Build graph using individual pixels (accurate but memory intensive)
     */
    private void buildPixelGraph(Graph graph) {
        int width = (int) originalImage.getWidth();
        int height = (int) originalImage.getHeight();
        
        Node[][] nodes = new Node[width][height];
        
        // Create nodes for each non-wall pixel
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                NodeType type = classifier.getClassification(x, y);
                
                if (type != NodeType.WALL) {
                    Node node = new Node(x, y, type);
                    graph.addNode(node);
                    nodes[x][y] = node;
                }
            }
        }
        
        // Add edges between adjacent pixels
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Node currentNode = nodes[x][y];
                if (currentNode == null) continue;
                
                for (int d = 0; d < 4; d++) {
                    int nx = x + dx[d];
                    int ny = y + dy[d];
                    
                    if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                        Node neighbor = nodes[nx][ny];
                        if (neighbor != null) {
                            graph.addEdge(currentNode, neighbor, Constants.DEFAULT_EDGE_WEIGHT);
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Get the original image
     */
    public Image getOriginalImage() {
        return originalImage;
    }
    
    /**
     * Get the classifier
     */
    public MazeClassifier getClassifier() {
        return classifier;
    }
    
    /**
     * Get the constructed graph
     */
    public Graph getGraph() {
        return graph;
    }
}