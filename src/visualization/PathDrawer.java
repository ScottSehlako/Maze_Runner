package visualization;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import model.DoublyLinkedList;
import model.Graph;
import model.Node;
import model.NodeType;
import utils.Constants;

import java.util.Iterator;

/**
 * Handles drawing the solution path on the maze image.
 * Uses JavaFX Canvas for efficient rendering.
 * 
 * Features:
 * - Draws path with customizable colors
 * - Can show/hide visited nodes
 * - Supports different path styles
 * - Individual marker drawing for start/end points
 * 
 * @author Group [Your Group Name]
 * @version 2.0
 * @since 2026-03-20
 */
public class PathDrawer {
    
    private Canvas canvas;
    private GraphicsContext gc;
    private double scaleFactor;
    private Image currentImage;  // Store current image for marker drawing
    private double currentOffsetX;
    private double currentOffsetY;
    private double currentScale;
    
    /**
     * Constructs a PathDrawer with a specified canvas.
     * 
     * @param canvas The canvas to draw on
     */
    public PathDrawer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.scaleFactor = 1.0;
        this.currentImage = null;
        this.currentOffsetX = 0;
        this.currentOffsetY = 0;
        this.currentScale = 1.0;
    }
    
    /**
     * Draws the original maze image on the canvas and stores scaling information.
     * 
     * @param image The original maze image
     */
    public void drawMaze(Image image) {
        if (image == null) {
            System.out.println("Cannot draw null image");
            return;
        }
        
        this.currentImage = image;
        
        // Clear canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Calculate scale to fit image in canvas
        double imageWidth = image.getWidth();
        double imageHeight = image.getHeight();
        double canvasWidth = canvas.getWidth();
        double canvasHeight = canvas.getHeight();
        
        double scaleX = canvasWidth / imageWidth;
        double scaleY = canvasHeight / imageHeight;
        currentScale = Math.min(scaleX, scaleY);
        scaleFactor = currentScale;
        
        // Calculate centered position
        double scaledWidth = imageWidth * currentScale;
        double scaledHeight = imageHeight * currentScale;
        currentOffsetX = (canvasWidth - scaledWidth) / 2;
        currentOffsetY = (canvasHeight - scaledHeight) / 2;
        
        // Draw image
        gc.drawImage(image, currentOffsetX, currentOffsetY, scaledWidth, scaledHeight);
        
        System.out.println("Maze drawn with scale factor: " + currentScale);
    }
    
    /**
     * Draws the solution path on the maze.
     * 
     * @param path DoublyLinkedList containing the path nodes in order
     * @param image The original image (for dimensions)
     * @param color The color to draw the path
     */
    public void drawPath(DoublyLinkedList<Node> path, Image image, Color color) {
        if (path == null || path.isEmpty()) {
            System.out.println("No path to draw");
            return;
        }
        
        if (image == null) {
            System.out.println("Cannot draw path: image is null");
            return;
        }
        
        // Save current graphics state
        gc.save();
        
        // Set path drawing style
        gc.setStroke(color);
        gc.setLineWidth(3.0);
        gc.setLineDashes(0); // Solid line
        
        // Calculate scaling and offset using stored values or recalculate
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        // If image changed, recalculate
        if (image != currentImage) {
            double imageWidth = image.getWidth();
            double imageHeight = image.getHeight();
            double canvasWidth = canvas.getWidth();
            double canvasHeight = canvas.getHeight();
            
            double scaleX = canvasWidth / imageWidth;
            double scaleY = canvasHeight / imageHeight;
            scale = Math.min(scaleX, scaleY);
            
            offsetX = (canvasWidth - imageWidth * scale) / 2;
            offsetY = (canvasHeight - imageHeight * scale) / 2;
        }
        
        // Begin drawing path
        gc.beginPath();
        
        // Draw lines between consecutive nodes
        Iterator<Node> iterator = path.iterator();
        boolean first = true;
        double lastX = 0, lastY = 0;
        
        while (iterator.hasNext()) {
            Node node = iterator.next();
            double x = offsetX + node.getX() * scale;
            double y = offsetY + node.getY() * scale;
            
            if (first) {
                gc.moveTo(x, y);
                lastX = x;
                lastY = y;
                first = false;
            } else {
                gc.lineTo(x, y);
                gc.stroke();
                gc.beginPath();
                gc.moveTo(x, y);
                lastX = x;
                lastY = y;
            }
        }
        
        // Draw start and end markers
        drawMarkers(path, offsetX, offsetY, scale);
        
        // Restore graphics state
        gc.restore();
        
        System.out.println("Path drawn with " + path.size() + " nodes");
    }
    
    /**
     * Draws the path as a series of connected circles (alternative style).
     * 
     * @param path DoublyLinkedList containing the path nodes
     * @param image The original image
     * @param color The color to draw
     */
    public void drawPathAsCircles(DoublyLinkedList<Node> path, Image image, Color color) {
        if (path == null || path.isEmpty()) return;
        if (image == null) return;
        
        gc.save();
        gc.setFill(color);
        
        // Calculate scaling
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        // If image changed, recalculate
        if (image != currentImage) {
            scale = Math.min(
                canvas.getWidth() / image.getWidth(),
                canvas.getHeight() / image.getHeight()
            );
            offsetX = (canvas.getWidth() - image.getWidth() * scale) / 2;
            offsetY = (canvas.getHeight() - image.getHeight() * scale) / 2;
        }
        
        // Draw circle at each node position
        for (Node node : path) {
            double x = offsetX + node.getX() * scale;
            double y = offsetY + node.getY() * scale;
            gc.fillOval(x - 3, y - 3, 6, 6);
        }
        
        gc.restore();
    }
    
    /**
     * Draws special markers for start and end nodes from the path.
     * 
     * @param path The solution path
     * @param offsetX X offset for scaling
     * @param offsetY Y offset for scaling
     * @param scale Scale factor
     */
    private void drawMarkers(DoublyLinkedList<Node> path, double offsetX, double offsetY, double scale) {
        if (path == null || path.isEmpty()) return;
        
        // Get first (start) and last (end) nodes
        Node start = path.getFirst();
        Node end = path.getLast();
        
        gc.save();
        
        // Draw start marker (red circle with S)
        drawMarkerAt(start.getX(), start.getY(), Color.RED, "S", offsetX, offsetY, scale);
        
        // Draw end marker (green circle with E)
        drawMarkerAt(end.getX(), end.getY(), Color.GREEN, "E", offsetX, offsetY, scale);
        
        gc.restore();
    }
    
    /**
     * Draws a single marker at the specified coordinates with given scaling.
     * 
     * @param x X coordinate in image
     * @param y Y coordinate in image
     * @param color Color of the marker
     * @param text Text to display (e.g., "S" or "E")
     * @param offsetX X offset for scaling
     * @param offsetY Y offset for scaling
     * @param scale Scale factor
     */
    private void drawMarkerAt(int x, int y, Color color, String text, double offsetX, double offsetY, double scale) {
        double markerX = offsetX + x * scale;
        double markerY = offsetY + y * scale;
        double markerSize = 12 * Math.min(1.0, scale); // Cap marker size
        
        // Draw outer glow effect
        gc.setFill(color);
        gc.setGlobalAlpha(0.3);
        gc.fillOval(markerX - markerSize/1.5, markerY - markerSize/1.5, markerSize * 1.5, markerSize * 1.5);
        gc.setGlobalAlpha(1.0);
        
        // Draw main circle
        gc.setFill(color);
        gc.fillOval(markerX - markerSize/2, markerY - markerSize/2, markerSize, markerSize);
        
        // Draw white border
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeOval(markerX - markerSize/2, markerY - markerSize/2, markerSize, markerSize);
        
        // Draw text
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", markerSize * 0.8));
        double textWidth = gc.getFont().getSize() * text.length() / 2;
        gc.fillText(text, markerX - textWidth/2, markerY + markerSize/3);
    }
    
    /**
     * Draws a single marker at the specified coordinates using stored scaling.
     * 
     * @param x X coordinate in image
     * @param y Y coordinate in image
     * @param color Color of the marker
     * @param text Text to display (e.g., "S" or "E")
     */
    public void drawMarker(int x, int y, Color color, String text) {
        if (currentImage == null) {
            System.out.println("Cannot draw marker: no image loaded");
            return;
        }
        
        gc.save();
        drawMarkerAt(x, y, color, text, currentOffsetX, currentOffsetY, currentScale);
        gc.restore();
        
        System.out.println("Marker drawn at (" + x + "," + y + ") with text: " + text);
    }
    
    /**
     * Highlights visited nodes during search (for visualization).
     * 
     * @param graph The graph containing nodes
     * @param image The original image
     */
    public void drawVisitedNodes(Graph graph, Image image) {
        if (graph == null || image == null) return;
        
        gc.save();
        gc.setFill(Color.LIGHTBLUE);
        gc.setGlobalAlpha(0.4); // Semi-transparent
        
        // Calculate scaling
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        // If image changed, recalculate
        if (image != currentImage) {
            scale = Math.min(
                canvas.getWidth() / image.getWidth(),
                canvas.getHeight() / image.getHeight()
            );
            offsetX = (canvas.getWidth() - image.getWidth() * scale) / 2;
            offsetY = (canvas.getHeight() - image.getHeight() * scale) / 2;
        }
        
        // Draw all visited nodes
        for (Node node : graph.getAllNodes()) {
            if (node.isVisited() && node.getType() != NodeType.WALL && 
                node.getType() != NodeType.START && node.getType() != NodeType.END) {
                double x = offsetX + node.getX() * scale;
                double y = offsetY + node.getY() * scale;
                double size = 3 * scale;
                gc.fillRect(x - size/2, y - size/2, size, size);
            }
        }
        
        gc.restore();
    }
    
    /**
     * Highlights the open set (nodes being considered) during A* search.
     * 
     * @param openSet The set of nodes currently in the open set
     * @param image The original image
     */
    public void drawOpenSet(DoublyLinkedList<Node> openSet, Image image) {
        if (openSet == null || image == null) return;
        
        gc.save();
        gc.setFill(Color.YELLOW);
        gc.setGlobalAlpha(0.5);
        
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        for (Node node : openSet) {
            if (node.getType() != NodeType.WALL) {
                double x = offsetX + node.getX() * scale;
                double y = offsetY + node.getY() * scale;
                double size = 4 * scale;
                gc.fillRect(x - size/2, y - size/2, size, size);
            }
        }
        
        gc.restore();
    }
    
    /**
     * Draws a grid overlay on the maze (useful for debugging).
     * 
     * @param image The original image
     * @param cellSize Size of each grid cell
     */
    public void drawGrid(Image image, int cellSize) {
        if (image == null) return;
        
        gc.save();
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(0.5);
        gc.setGlobalAlpha(0.3);
        
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        double imageWidth = image.getWidth();
        double imageHeight = image.getHeight();
        
        // Draw vertical lines
        for (int x = 0; x <= imageWidth; x += cellSize) {
            double canvasX = offsetX + x * scale;
            gc.strokeLine(canvasX, offsetY, canvasX, offsetY + imageHeight * scale);
        }
        
        // Draw horizontal lines
        for (int y = 0; y <= imageHeight; y += cellSize) {
            double canvasY = offsetY + y * scale;
            gc.strokeLine(offsetX, canvasY, offsetX + imageWidth * scale, canvasY);
        }
        
        gc.restore();
    }
    
    /**
     * Draws coordinate labels on the maze (for debugging).
     * 
     * @param image The original image
     * @param step Step size for labels
     */
    public void drawCoordinates(Image image, int step) {
        if (image == null) return;
        
        gc.save();
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", 8));
        
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        for (int x = 0; x < image.getWidth(); x += step) {
            for (int y = 0; y < image.getHeight(); y += step) {
                double canvasX = offsetX + x * scale;
                double canvasY = offsetY + y * scale;
                gc.fillText(x + "," + y, canvasX, canvasY);
            }
        }
        
        gc.restore();
    }
    
    /**
     * Draws a simple line path (more efficient than node-by-node).
     * 
     * @param path DoublyLinkedList containing the path nodes
     * @param image The original image
     * @param color The color to draw
     */
    public void drawSimplePath(DoublyLinkedList<Node> path, Image image, Color color) {
        if (path == null || path.size() < 2) return;
        
        gc.save();
        gc.setStroke(color);
        gc.setLineWidth(4.0);
        
        double scale = currentScale;
        double offsetX = currentOffsetX;
        double offsetY = currentOffsetY;
        
        // Draw as single continuous line
        gc.beginPath();
        
        Iterator<Node> iterator = path.iterator();
        Node first = iterator.next();
        double startX = offsetX + first.getX() * scale;
        double startY = offsetY + first.getY() * scale;
        gc.moveTo(startX, startY);
        
        while (iterator.hasNext()) {
            Node node = iterator.next();
            double x = offsetX + node.getX() * scale;
            double y = offsetY + node.getY() * scale;
            gc.lineTo(x, y);
        }
        
        gc.stroke();
        gc.restore();
    }
    
    /**
     * Gets the current scale factor.
     * 
     * @return Current scale factor
     */
    public double getScaleFactor() {
        return scaleFactor;
    }
    
    /**
     * Gets the current offset X.
     * 
     * @return Current offset X
     */
    public double getCurrentOffsetX() {
        return currentOffsetX;
    }
    
    /**
     * Gets the current offset Y.
     * 
     * @return Current offset Y
     */
    public double getCurrentOffsetY() {
        return currentOffsetY;
    }
    
    /**
     * Converts canvas coordinates to image coordinates.
     * 
     * @param canvasX X coordinate on canvas
     * @param canvasY Y coordinate on canvas
     * @return Array of [imageX, imageY] or null if conversion fails
     */
    public double[] canvasToImage(double canvasX, double canvasY) {
        if (currentImage == null) {
            return null;
        }
        
        double imageX = (canvasX - currentOffsetX) / currentScale;
        double imageY = (canvasY - currentOffsetY) / currentScale;
        
        if (imageX >= 0 && imageX < currentImage.getWidth() && 
            imageY >= 0 && imageY < currentImage.getHeight()) {
            return new double[]{imageX, imageY};
        }
        
        return null;
    }
    
    /**
     * Clears the canvas.
     */
    public void clear() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        currentImage = null;
    }
    
    /**
     * Redraws the current maze (useful after clearing markers).
     */
    public void redraw() {
        if (currentImage != null) {
            drawMaze(currentImage);
        }
    }
}