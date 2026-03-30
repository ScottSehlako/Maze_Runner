package algorithms;

import model.Graph;
import model.Node;
import model.NodeType;
import model.DoublyLinkedList;

import java.util.*;

/**
 * Implementation of the A* (A-Star) path finding algorithm.
 * A* uses a best-first search approach with a heuristic to find the shortest path.
 * 
 * Key Features:
 * - Uses Manhattan distance heuristic for grid-based movement
 * - Maintains open set in a PriorityQueue for efficient minimum cost extraction
 * - Tracks visited nodes in a HashSet for O(1) lookup
 * - Returns path as DoublyLinkedList for bidirectional traversal
 * 
 * Time Complexity: O(E log V) where E is edges, V is vertices
 * Space Complexity: O(V)
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class AStar implements PathFinder {
    
    // Algorithm statistics
    private int visitedNodesCount;
    private int pathLength;
    private double pathCost;
    
    /**
     * Constructs a new A* path finder.
     */
    public AStar() {
        this.visitedNodesCount = 0;
        this.pathLength = 0;
        this.pathCost = 0;
    }
    
    @Override
    public DoublyLinkedList<Node> findPath(Graph graph, Node start, Node end) {
        // Reset statistics
        visitedNodesCount = 0;
        pathLength = 0;
        pathCost = 0;
        
        // Reset all nodes in graph for fresh search
        graph.resetAllNodes();
        
        // Validate inputs
        if (start == null || end == null) {
            System.out.println("Error: Start or end node is null");
            return null;
        }
        
        if (start.getType() == NodeType.WALL || end.getType() == NodeType.WALL) {
            System.out.println("Error: Start or end node is a wall");
            return null;
        }
        
        System.out.println("Starting A* search from " + start + " to " + end);
        
        // PriorityQueue for open set, ordered by fCost (g + h)
        // Using a custom comparator to always expand the most promising node first
        PriorityQueue<Node> openSet = new PriorityQueue<>(
            (a, b) -> Double.compare(a.getFCost(), b.getFCost())
        );
        
        // HashSet for closed set (already evaluated nodes)
        // Using HashSet for O(1) contains checks
        Set<Node> closedSet = new HashSet<>();
        
        // Initialize start node
        start.setGCost(0);
        start.setHCost(calculateHeuristic(start, end));
        start.setParent(null);
        
        openSet.add(start);
        visitedNodesCount++;
        
        System.out.println("Initialized open set with start node");
        
        // Main A* loop
        while (!openSet.isEmpty()) {
            // Get node with lowest fCost from priority queue
            Node current = openSet.poll();
            
            // Check if we've reached the goal
            if (current.equals(end)) {
                System.out.println("Goal reached! Reconstructing path...");
                return reconstructPath(current);
            }
            
            // Move current from open to closed set
            closedSet.add(current);
            current.setVisited(true);
            
            // Explore all neighbors using DoublyLinkedList iterator
            Iterator<Node> neighborIterator = graph.getNeighborIterator(current);
            while (neighborIterator.hasNext()) {
                Node neighbor = neighborIterator.next();
                
                // Skip walls and already evaluated nodes
                if (neighbor.getType() == NodeType.WALL || closedSet.contains(neighbor)) {
                    continue;
                }
                
                visitedNodesCount++;
                
                // Calculate tentative gCost (cost from start to neighbor via current)
                double tentativeGCost = current.getGCost() + getMovementCost(current, neighbor);
                
                // If this path is better than any previous one
                if (!openSet.contains(neighbor) || tentativeGCost < neighbor.getGCost()) {
                    // Update neighbor's costs and parent
                    neighbor.setParent(current);
                    neighbor.setGCost(tentativeGCost);
                    neighbor.setHCost(calculateHeuristic(neighbor, end));
                    
                    // Add to open set if not already there
                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                    
                    System.out.println("  Updated " + neighbor + " with g=" + 
                                      tentativeGCost + ", h=" + neighbor.getHCost());
                }
            }
        }
        
        // No path found
        System.out.println("No path found from " + start + " to " + end);
        return null;
    }
    
    /**
     * Calculates the heuristic cost from a node to the goal.
     * Using Manhattan distance as it's admissible for grid-based movement
     * (never overestimates the actual cost).
     * 
     * @param from Current node
     * @param to Goal node
     * @return Manhattan distance
     */
    private double calculateHeuristic(Node from, Node to) {
        // Manhattan distance: |x1 - x2| + |y1 - y2|
        // This is admissible because you can't move diagonally
        return Math.abs(from.getX() - to.getX()) + Math.abs(from.getY() - to.getY());
    }
    
    /**
     * Calculates the actual movement cost between two adjacent nodes.
     * 
     * @param from Starting node
     * @param to Target node
     * @return Movement cost (always 1.0 for grid movement)
     */
    private double getMovementCost(Node from, Node to) {
        // In a basic grid, all moves cost the same
        // Could be extended for weighted terrain
        return 1.0;
    }
    
    /**
     * Reconstructs the path from start to goal by following parent pointers.
     * Uses DoublyLinkedList to allow bidirectional traversal of the solution.
     * 
     * @param goal The goal node
     * @return DoublyLinkedList containing the path from start to goal
     */
    private DoublyLinkedList<Node> reconstructPath(Node goal) {
        DoublyLinkedList<Node> path = new DoublyLinkedList<>();
        Node current = goal;
        pathLength = 0;
        pathCost = goal.getGCost();
        
        // Follow parent pointers backwards from goal to start
        // This builds the path in reverse order
        while (current != null) {
            path.addFirst(current); // Add to front to maintain start→goal order
            current = current.getParent();
            pathLength++;
        }
        
        System.out.println("Path reconstructed with " + pathLength + " nodes, total cost: " + pathCost);
        
        return path;
    }
    
    @Override
    public String getAlgorithmName() {
        return "A* (A-Star)";
    }
    
    @Override
    public int getVisitedNodesCount() {
        return visitedNodesCount;
    }
    
    @Override
    public int getPathLength() {
        return pathLength;
    }
    
    @Override
    public double getPathCost() {
        return pathCost;
    }
}