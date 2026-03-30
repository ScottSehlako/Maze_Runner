package visualization;

import model.DoublyLinkedList;
import model.Node;
import utils.Constants;

import java.util.Iterator;

/**
 * Generates human-readable directions from a path of nodes.
 * Uses the DoublyLinkedList's bidirectional traversal capabilities
 * to analyze movement between consecutive nodes.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class DirectionGenerator {
    
    private DoublyLinkedList<String> directions;
    private int stepCount;
    private double totalDistance;
    
    /**
     * Constructs a new DirectionGenerator.
     */
    public DirectionGenerator() {
        this.directions = new DoublyLinkedList<>();
        this.stepCount = 0;
        this.totalDistance = 0.0;
    }
    
    /**
     * Generates directions from a path of nodes.
     * 
     * @param path DoublyLinkedList of nodes in order from start to end
     * @return DoublyLinkedList of direction strings
     */
    public DoublyLinkedList<String> generateDirections(DoublyLinkedList<Node> path) {
        directions.clear();
        
        if (path == null || path.size() < 2) {
            directions.addLast("No path available");
            return directions;
        }
        
        stepCount = 0;
        totalDistance = 0.0;
        
        // Use forward iterator to traverse path
        Iterator<Node> iterator = path.iterator();
        Node current = iterator.hasNext() ? iterator.next() : null;
        Node next;
        
        int consecutiveSameDirection = 0;
        String lastDirection = "";
        
        while (iterator.hasNext()) {
            next = iterator.next();
            
            // Calculate direction between current and next
            String direction = getDirection(current, next);
            
            // Calculate step distance
            double distance = calculateDistance(current, next);
            totalDistance += distance;
            
            // Handle consecutive same directions (group them)
            if (direction.equals(lastDirection)) {
                consecutiveSameDirection++;
            } else {
                if (consecutiveSameDirection > 0) {
                    // Add the grouped direction with count
                    directions.removeLast(); // Remove the individual direction
                    directions.addLast(consecutiveSameDirection + " steps " + lastDirection);
                }
                directions.addLast(direction);
                consecutiveSameDirection = 1;
                lastDirection = direction;
            }
            
            stepCount++;
            current = next;
        }
        
        // Add the last grouped direction
        if (consecutiveSameDirection > 0) {
            directions.removeLast();
            directions.addLast(consecutiveSameDirection + " steps " + lastDirection);
        }
        
        System.out.println("Generated " + directions.size() + " direction instructions");
        return directions;
    }
    
    /**
     * Determines the direction from one node to the next.
     * 
     * @param from Starting node
     * @param to Target node
     * @return Direction string (Up, Down, Left, Right)
     */
    private String getDirection(Node from, Node to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        
        if (Math.abs(dx) > Math.abs(dy)) {
            // Horizontal movement is dominant
            if (dx > 0) {
                return Constants.DIR_RIGHT;
            } else {
                return Constants.DIR_LEFT;
            }
        } else {
            // Vertical movement is dominant
            if (dy > 0) {
                return Constants.DIR_DOWN;
            } else {
                return Constants.DIR_UP;
            }
        }
    }
    
    /**
     * Calculates the Euclidean distance between two nodes.
     * 
     * @param from First node
     * @param to Second node
     * @return Distance in pixels
     */
    private double calculateDistance(Node from, Node to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        return Math.sqrt(dx*dx + dy*dy);
    }
    
    /**
     * Gets the directions as a formatted string.
     * 
     * @return String with step-by-step directions
     */
    public String getDirectionsAsString() {
        if (directions.isEmpty()) {
            return "No directions available";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Path Directions:\n");
        sb.append("================\n");
        
        int stepNumber = 1;
        for (String direction : directions) {
            sb.append(stepNumber++).append(". ").append(direction).append("\n");
        }
        
        sb.append("================\n");
        sb.append("Total steps: ").append(stepCount).append("\n");
        sb.append("Total distance: ").append(String.format("%.2f", totalDistance)).append(" pixels");
        
        return sb.toString();
    }
    
    /**
     * Gets a compact direction string (e.g., "R,R,D,L,U").
     * 
     * @return Compact direction string
     */
    public String getCompactDirections() {
        if (directions.isEmpty()) {
            return "No path";
        }
        
        StringBuilder sb = new StringBuilder();
        Iterator<String> iterator = directions.iterator();
        
        while (iterator.hasNext()) {
            String dir = iterator.next();
            
            // Convert to single letter
            if (dir.contains(Constants.DIR_RIGHT)) {
                sb.append("R");
            } else if (dir.contains(Constants.DIR_LEFT)) {
                sb.append("L");
            } else if (dir.contains(Constants.DIR_UP)) {
                sb.append("U");
            } else if (dir.contains(Constants.DIR_DOWN)) {
                sb.append("D");
            } else {
                sb.append("?");
            }
            
            // Add count if multiple steps
            if (dir.startsWith("2")) sb.append("2");
            else if (dir.startsWith("3")) sb.append("3");
            else if (dir.startsWith("4")) sb.append("4");
            else if (dir.startsWith("5")) sb.append("5");
            
            if (iterator.hasNext()) {
                sb.append(",");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Gets the raw directions list.
     * 
     * @return DoublyLinkedList of direction strings
     */
    public DoublyLinkedList<String> getDirections() {
        return directions;
    }
    
    /**
     * Gets the total number of steps.
     * 
     * @return Step count
     */
    public int getStepCount() {
        return stepCount;
    }
    
    /**
     * Gets the total distance.
     * 
     * @return Total distance in pixels
     */
    public double getTotalDistance() {
        return totalDistance;
    }
}