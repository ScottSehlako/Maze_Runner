package controller;

import algorithms.AStar;
import algorithms.Dijkstra;
import algorithms.PathFinder;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.DoublyLinkedList;
import model.Graph;
import model.Node;
import model.NodeType;
import processing.ImageProcessor;
import visualization.DirectionGenerator;
import visualization.PathDrawer;
import utils.Constants;

import java.io.File;
import java.util.List;

/**
 * Controller class handling the business logic of the maze solver.
 * Now supports manual start/end point selection.
 * 
 * @author Group [Your Group Name]
 * @version 2.0
 * @since 2026-03-20
 */
public class MazeController {
    
    // Core components
    private ImageProcessor imageProcessor;
    private PathDrawer pathDrawer;
    private DirectionGenerator directionGenerator;
    private PathFinder currentAlgorithm;
    
    // Current state
    private Image currentImage;
    private Graph currentGraph;
    private Node startNode;
    private Node endNode;
    private DoublyLinkedList<Node> currentPath;
    private DoublyLinkedList<String> currentDirections;
    
    // UI components
    private Canvas mazeCanvas;
    private Stage primaryStage;
    
    // User-selected points (for click-to-select)
    private int userStartX = -1;
    private int userStartY = -1;
    private int userEndX = -1;
    private int userEndY = -1;
    
    // Algorithm statistics
    private int visitedNodesCount;
    private int pathLength;
    private double pathCost;
    
    /**
     * Constructs a new MazeController.
     */
    public MazeController(Canvas mazeCanvas, Stage primaryStage) {
        this.imageProcessor = new ImageProcessor();
        this.pathDrawer = new PathDrawer(mazeCanvas);
        this.directionGenerator = new DirectionGenerator();
        this.currentAlgorithm = new AStar();
        
        this.mazeCanvas = mazeCanvas;
        this.primaryStage = primaryStage;
        
        this.visitedNodesCount = 0;
        this.pathLength = 0;
        this.pathCost = 0;
        
        System.out.println("MazeController initialized with click-to-select mode");
        System.out.println("Algorithm: " + currentAlgorithm.getAlgorithmName());
    }
    
    /**
     * Handles loading an image file.
     */
    public boolean handleLoadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Maze Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", Constants.SUPPORTED_IMAGE_FORMATS)
        );
        
        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        
        if (selectedFile != null) {
            try {
                // Load image
                currentImage = imageProcessor.loadImage(selectedFile);
                
                // Draw maze on canvas
                pathDrawer.drawMaze(currentImage);
                
                // Process image to build graph (but don't auto-detect start/end)
                currentGraph = imageProcessor.processImage(currentImage);
                
                // Reset user-selected points
                userStartX = -1;
                userStartY = -1;
                userEndX = -1;
                userEndY = -1;
                startNode = null;
                endNode = null;
                
                // Print graph statistics
                if (currentGraph != null) {
                    currentGraph.printStats();
                }
                
                System.out.println("Image loaded successfully: " + selectedFile.getName());
                System.out.println("Please click 'Set START' and 'Set END' to select points");
                return true;
                
            } catch (Exception e) {
                System.err.println("Error loading image: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        return false;
    }
    
    /**
     * Sets the start point at the specified coordinates.
     * Finds the nearest existing path node and marks it as START.
     * 
     * @param x X coordinate in image
     * @param y Y coordinate in image
     * @return true if start point was successfully set
     */
    public boolean setStartPoint(int x, int y) {
        if (currentGraph == null) {
            System.out.println("No graph loaded");
            return false;
        }
        
        // Validate coordinates
        if (x < 0 || x >= currentImage.getWidth() || y < 0 || y >= currentImage.getHeight()) {
            System.out.println("Coordinates out of bounds");
            return false;
        }
        
        // Check if the point is on a path (not a wall)
        NodeType type = getNodeTypeAt(x, y);
        
        if (type == NodeType.WALL) {
            System.out.println("Cannot set start on a wall at (" + x + "," + y + ")");
            return false;
        }
        
        // Find the nearest existing node in the graph (not create a new one)
        Node nearestNode = findNearestPathNode(x, y);
        
        if (nearestNode == null) {
            System.out.println("No nearby path nodes found at (" + x + "," + y + ")");
            return false;
        }
        
        System.out.println("Found nearest node at (" + nearestNode.getX() + "," + nearestNode.getY() + 
                           ") distance: " + distance(x, y, nearestNode.getX(), nearestNode.getY()));
        
        // If there was a previous start node, reset it to PATH
        if (startNode != null && startNode != nearestNode) {
            startNode.setType(NodeType.PATH);
        }
        
        // Set the new start node
        startNode = nearestNode;
        startNode.setType(NodeType.START);
        userStartX = startNode.getX();
        userStartY = startNode.getY();
        
        System.out.println("Start point set at (" + startNode.getX() + "," + startNode.getY() + ")");
        
        // Redraw the maze with the new start marker
        redrawMazeWithMarkers();
        
        return true;
    }

    /**
     * Sets the end point at the specified coordinates.
     * Finds the nearest existing path node and marks it as END.
     * 
     * @param x X coordinate in image
     * @param y Y coordinate in image
     * @return true if end point was successfully set
     */
    public boolean setEndPoint(int x, int y) {
        if (currentGraph == null) {
            System.out.println("No graph loaded");
            return false;
        }
        
        // Validate coordinates
        if (x < 0 || x >= currentImage.getWidth() || y < 0 || y >= currentImage.getHeight()) {
            System.out.println("Coordinates out of bounds");
            return false;
        }
        
        // Check if the point is on a path (not a wall)
        NodeType type = getNodeTypeAt(x, y);
        
        if (type == NodeType.WALL) {
            System.out.println("Cannot set end on a wall at (" + x + "," + y + ")");
            return false;
        }
        
        // Find the nearest existing node in the graph (not create a new one)
        Node nearestNode = findNearestPathNode(x, y);
        
        if (nearestNode == null) {
            System.out.println("No nearby path nodes found at (" + x + "," + y + ")");
            return false;
        }
        
        System.out.println("Found nearest node at (" + nearestNode.getX() + "," + nearestNode.getY() + 
                           ") distance: " + distance(x, y, nearestNode.getX(), nearestNode.getY()));
        
        // If there was a previous end node, reset it to PATH
        if (endNode != null && endNode != nearestNode) {
            endNode.setType(NodeType.PATH);
        }
        
        // Set the new end node
        endNode = nearestNode;
        endNode.setType(NodeType.END);
        userEndX = endNode.getX();
        userEndY = endNode.getY();
        
        System.out.println("End point set at (" + endNode.getX() + "," + endNode.getY() + ")");
        
        // Redraw the maze with the new end marker
        redrawMazeWithMarkers();
        
        return true;
    }

    /**
     * Finds the nearest path node to the given coordinates.
     * Searches in expanding radius until a node is found.
     * 
     * @param x Target X coordinate
     * @param y Target Y coordinate
     * @return The nearest Node, or null if none found
     */
    private Node findNearestPathNode(int x, int y) {
        if (currentGraph == null) return null;
        
        // First try exact match
        Node exactNode = currentGraph.getNodeAt(x, y);
        if (exactNode != null && exactNode.getType() != NodeType.WALL) {
            return exactNode;
        }
        
        // Search in expanding radius
        int radius = 1;
        int maxRadius = 50; // Limit search radius
        
        while (radius <= maxRadius) {
            // Check all points in a square around (x,y)
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    // Only check points on the boundary of the square
                    if (Math.abs(dx) == radius || Math.abs(dy) == radius) {
                        int checkX = x + dx;
                        int checkY = y + dy;
                        
                        if (checkX >= 0 && checkX < currentImage.getWidth() &&
                            checkY >= 0 && checkY < currentImage.getHeight()) {
                            
                            Node node = currentGraph.getNodeAt(checkX, checkY);
                            if (node != null && node.getType() != NodeType.WALL) {
                                System.out.println("Found node at distance " + radius);
                                return node;
                            }
                        }
                    }
                }
            }
            radius++;
        }
        
        return null;
    }

    /**
     * Calculates Euclidean distance between two points.
     */
    private double distance(int x1, int y1, int x2, int y2) {
        int dx = x1 - x2;
        int dy = y1 - y2;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    /**
     * Connects a newly created node to its neighbors in the graph.
     */
    private void connectNodeToNeighbors(Node node) {
        int x = node.getX();
        int y = node.getY();
        
        // Check all 4 directions
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            
            if (nx >= 0 && nx < currentImage.getWidth() && 
                ny >= 0 && ny < currentImage.getHeight()) {
                
                Node neighbor = currentGraph.getNodeAt(nx, ny);
                if (neighbor != null && neighbor.getType() != NodeType.WALL) {
                    currentGraph.addEdge(node, neighbor);
                }
            }
        }
    }
    
    /**
     * Gets the node type at the specified coordinates.
     */
    private NodeType getNodeTypeAt(int x, int y) {
        // First try to get from graph
        Node node = currentGraph.getNodeAt(x, y);
        if (node != null) {
            return node.getType();
        }
        
        // If not in graph, classify from image
        PixelReader pixelReader = currentImage.getPixelReader();
        if (pixelReader != null && x < currentImage.getWidth() && y < currentImage.getHeight()) {
            Color color = pixelReader.getColor(x, y);
            if (isBlack(color)) {
                return NodeType.WALL;
            }
        }
        
        return NodeType.PATH;
    }
    
    /**
     * Checks if a color is black (wall).
     */
    private boolean isBlack(Color color) {
        return color.getRed() < 0.3 && color.getGreen() < 0.3 && color.getBlue() < 0.3;
    }
    
    /**
     * Redraws the maze with start and end markers.
     */
    private void redrawMazeWithMarkers() {
        pathDrawer.drawMaze(currentImage);
        
        // Draw start marker
        if (startNode != null) {
            pathDrawer.drawMarker(startNode.getX(), startNode.getY(), Color.RED, "S");
        }
        
        // Draw end marker
        if (endNode != null) {
            pathDrawer.drawMarker(endNode.getX(), endNode.getY(), Color.GREEN, "E");
        }
    }
    
    /**
     * Checks if both start and end points have been set.
     */
    public boolean hasStartAndEnd() {
        return startNode != null && endNode != null;
    }
    
    /**
     * Handles solving the maze.
     */
    public boolean handleSolveMaze() {
        if (currentGraph == null) {
            System.out.println("No graph loaded");
            return false;
        }
        
        if (startNode == null || endNode == null) {
            System.out.println("Start or end node not set");
            return false;
        }
        
        System.out.println("Solving maze from " + startNode + " to " + endNode);
        System.out.println("Using " + currentAlgorithm.getAlgorithmName());
        
        // Find path
        currentPath = currentAlgorithm.findPath(currentGraph, startNode, endNode);
        
        if (currentPath != null && !currentPath.isEmpty()) {
            // Generate directions
            currentDirections = directionGenerator.generateDirections(currentPath);
            
            // Update statistics
            visitedNodesCount = currentAlgorithm.getVisitedNodesCount();
            pathLength = currentAlgorithm.getPathLength();
            pathCost = currentAlgorithm.getPathCost();
            
            // Draw solution
            redrawMazeWithMarkers();
            pathDrawer.drawPath(currentPath, currentImage, Constants.COLOR_SOLUTION);
            
            System.out.println("Path found! Length: " + pathLength + 
                             ", Cost: " + pathCost + 
                             ", Nodes visited: " + visitedNodesCount);
            
            return true;
        } else {
            System.out.println("No path found between start and end!");
            return false;
        }
    }
    
    /**
     * Handles resetting the maze.
     */
    public void handleReset() {
        if (currentImage != null) {
            // Reset start and end nodes
            if (startNode != null) {
                startNode.setType(NodeType.PATH);
                startNode = null;
            }
            if (endNode != null) {
                endNode.setType(NodeType.PATH);
                endNode = null;
            }
            
            userStartX = -1;
            userStartY = -1;
            userEndX = -1;
            userEndY = -1;
            
            // Redraw the maze without markers
            pathDrawer.drawMaze(currentImage);
            
            currentPath = null;
            currentDirections = null;
            visitedNodesCount = 0;
            pathLength = 0;
            pathCost = 0;
            
            if (currentGraph != null) {
                currentGraph.resetAllNodes();
            }
            
            System.out.println("Maze reset");
        }
    }
    
    /**
     * Handles saving the solved maze.
     */
    public void handleSaveResult() {
        // Implementation for saving image with path
        System.out.println("Save result requested");
    }
    
    /**
     * Sets the algorithm to use.
     */
    public void setAlgorithm(String algorithmType) {
        if ("A*".equals(algorithmType)) {
            currentAlgorithm = new AStar();
        } else if ("Dijkstra".equals(algorithmType)) {
            currentAlgorithm = new Dijkstra();
        }
        System.out.println("Algorithm set to: " + currentAlgorithm.getAlgorithmName());
    }
    
    // ==================== GETTERS ====================
    
    public Image getCurrentImage() { return currentImage; }
    public Graph getCurrentGraph() { return currentGraph; }
    public Node getStartNode() { return startNode; }
    public Node getEndNode() { return endNode; }
    public DoublyLinkedList<Node> getCurrentPath() { return currentPath; }
    public DoublyLinkedList<String> getCurrentDirections() { return currentDirections; }
    public int getVisitedNodesCount() { return visitedNodesCount; }
    public int getPathLength() { return pathLength; }
    public double getPathCost() { return pathCost; }
    public String getDirectionsString() { return directionGenerator.getDirectionsAsString(); }
    public String getStatisticsString1() { return getStatisticsString1(); }
    
    public String getStatisticsString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Algorithm: ").append(currentAlgorithm.getAlgorithmName()).append("\n");
        sb.append("Nodes visited: ").append(visitedNodesCount).append("\n");
        sb.append("Path length: ").append(pathLength).append(" steps\n");
        sb.append("Path cost: ").append(String.format("%.2f", pathCost)).append("\n");
        sb.append("Graph nodes: ").append(currentGraph != null ? currentGraph.getNodeCount() : 0).append("\n");
        sb.append("Graph edges: ").append(currentGraph != null ? currentGraph.getEdgeCount() : 0);
        return sb.toString();
    }
}