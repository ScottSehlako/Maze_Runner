package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a node (vertex) in the graph.
 * Each node corresponds to a cell/pixel in the maze.
 * Enhanced with hash-based identification for fast lookup.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class Node {
    private static int idCounter = 0;
    
    private int id;                 // Unique identifier
    private int x;                  // X coordinate in image
    private int y;                  // Y coordinate in image
    private NodeType type;           // Classification of this node
    private boolean visited;         // For traversal algorithms
    
    // For path finding algorithms
    private double gCost;            // Cost from start to this node
    private double hCost;            // Heuristic cost to end
    private Node parent;             // For path reconstruction
    
    // Adjacent nodes stored in a doubly linked list for efficient bidirectional traversal
    private DoublyLinkedList<Node> neighbors;
    
    // Hash value for quick lookup in HashTree
    private int hashValue;
    
    /**
     * Constructs a new node with specified coordinates and type.
     * 
     * @param x The x-coordinate in the image
     * @param y The y-coordinate in the image
     * @param type The type of node (WALL, PATH, START, END)
     */
    public Node(int x, int y, NodeType type) {
        this.id = idCounter++;
        this.x = x;
        this.y = y;
        this.type = type;
        this.visited = false;
        this.gCost = Double.MAX_VALUE;
        this.hCost = 0;
        this.parent = null;
        this.neighbors = new DoublyLinkedList<>();
        
        // Generate hash value based on coordinates for fast lookup
        // Using a simple but effective hash: x * 31 + y (31 is prime for better distribution)
        this.hashValue = x * 31 + y;
    }
    
    // ==================== BASIC GETTERS AND SETTERS ====================
    
    /**
     * Gets the unique identifier of this node.
     * 
     * @return The node ID
     */
    public int getId() { return id; }
    
    /**
     * Gets the x-coordinate.
     * 
     * @return The x-coordinate
     */
    public int getX() { return x; }
    
    /**
     * Gets the y-coordinate.
     * 
     * @return The y-coordinate
     */
    public int getY() { return y; }
    
    /**
     * Gets the node type.
     * 
     * @return The node type
     */
    public NodeType getType() { return type; }
    
    /**
     * Sets the node type.
     * 
     * @param type The new node type
     */
    public void setType(NodeType type) { this.type = type; }
    
    /**
     * Checks if node has been visited during traversal.
     * 
     * @return true if visited
     */
    public boolean isVisited() { return visited; }
    
    /**
     * Sets the visited status.
     * 
     * @param visited The visited status
     */
    public void setVisited(boolean visited) { this.visited = visited; }
    
    // ==================== PATH FINDING GETTERS/SETTERS ====================
    
    /**
     * Gets the cost from start to this node (gCost).
     * 
     * @return The gCost
     */
    public double getGCost() { return gCost; }
    
    /**
     * Sets the cost from start to this node.
     * 
     * @param gCost The new gCost
     */
    public void setGCost(double gCost) { this.gCost = gCost; }
    
    /**
     * Gets the heuristic cost to end (hCost).
     * 
     * @return The hCost
     */
    public double getHCost() { return hCost; }
    
    /**
     * Sets the heuristic cost to end.
     * 
     * @param hCost The new hCost
     */
    public void setHCost(double hCost) { this.hCost = hCost; }
    
    /**
     * Gets the total cost (fCost = gCost + hCost).
     * Used by A* algorithm for priority queue ordering.
     * 
     * @return The total cost
     */
    public double getFCost() { return gCost + hCost; }
    
    /**
     * Gets the parent node in the solution path.
     * 
     * @return The parent node
     */
    public Node getParent() { return parent; }
    
    /**
     * Sets the parent node for path reconstruction.
     * 
     * @param parent The parent node
     */
    public void setParent(Node parent) { this.parent = parent; }
    
    // ==================== NEIGHBOR MANAGEMENT ====================
    
    /**
     * Gets all neighboring nodes as a doubly linked list.
     * Using DoublyLinkedList allows bidirectional traversal.
     * 
     * @return DoublyLinkedList of neighbors
     */
    public DoublyLinkedList<Node> getNeighbors() { 
        return neighbors; 
    }
    
    /**
     * Adds a neighbor to this node.
     * Maintains the doubly linked list of neighbors.
     * 
     * @param neighbor The node to add as neighbor
     */
    public void addNeighbor(Node neighbor) {
        // Check if already exists by iterating through the list
        boolean exists = false;
        for (Node n : neighbors) {
            if (n.equals(neighbor)) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            neighbors.addLast(neighbor);
        }
    }
    
    /**
     * Removes a neighbor from this node.
     * 
     * @param neighbor The neighbor to remove
     */
    public void removeNeighbor(Node neighbor) {
        // DoublyLinkedList doesn't have direct remove by element
        // We'll need to rebuild without this neighbor
        DoublyLinkedList<Node> newNeighbors = new DoublyLinkedList<>();
        for (Node n : neighbors) {
            if (!n.equals(neighbor)) {
                newNeighbors.addLast(n);
            }
        }
        this.neighbors = newNeighbors;
    }
    
    /**
     * Checks if this node has a specific neighbor.
     * 
     * @param node The potential neighbor
     * @return true if they are neighbors
     */
    public boolean hasNeighbor(Node node) {
        for (Node n : neighbors) {
            if (n.equals(node)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Gets the number of neighbors.
     * 
     * @return The degree of this node
     */
    public int getDegree() {
        return neighbors.size();
    }
    
    // ==================== HASH TREE INTEGRATION ====================
    
    /**
     * Gets the hash value for this node.
     * Used by HashTree for fast lookup.
     * 
     * @return The hash value
     */
    public int getHashValue() {
        return hashValue;
    }
    
    /**
     * Generates a string key for AVL Tree lookup.
     * Format: "x,y" creates a unique key for coordinate-based lookup.
     * 
     * @return The string key
     */
    public String getCoordinateKey() {
        return x + "," + y;
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Resets the node state for a new path finding run.
     * Clears visited status, costs, and parent.
     */
    public void reset() {
        this.visited = false;
        this.gCost = Double.MAX_VALUE;
        this.hCost = 0;
        this.parent = null;
    }
    
    /**
     * Checks equality based on node ID.
     * 
     * @param obj The object to compare
     * @return true if equal
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Node node = (Node) obj;
        return id == node.id;
    }
    
    /**
     * Returns hash code based on ID and coordinates.
     * 
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return hashValue;
    }
    
    /**
     * Returns a string representation of the node.
     * 
     * @return String representation
     */
    @Override
    public String toString() {
        return String.format("Node[%d](%d,%d):%s", id, x, y, type);
    }
}