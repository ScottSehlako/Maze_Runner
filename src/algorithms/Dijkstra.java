package algorithms;

import model.Graph;
import model.Node;
import model.NodeType;
import model.DoublyLinkedList;

import java.util.*;

/**
 * Implementation of Dijkstra's shortest path algorithm.
 * Dijkstra's algorithm finds the shortest path from start to all other nodes.
 * It's essentially A* with zero heuristic (h=0).
 * 
 * Key Features:
 * - Guarantees shortest path in weighted graphs
 * - Uses PriorityQueue for efficient minimum distance extraction
 * - More general than A* but may explore more nodes
 * 
 * Time Complexity: O(E log V) where E is edges, V is vertices
 * Space Complexity: O(V)
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class Dijkstra implements PathFinder {
    
    // Algorithm statistics
    private int visitedNodesCount;
    private int pathLength;
    private double pathCost;
    
    /**
     * Constructs a new Dijkstra path finder.
     */
    public Dijkstra() {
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
        
        // Reset all nodes in graph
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
        
        System.out.println("Starting Dijkstra search from " + start + " to " + end);
        
        // PriorityQueue ordered by gCost only (no heuristic)
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>(
            (a, b) -> Double.compare(a.getGCost(), b.getGCost())
        );
        
        // Track visited nodes
        Set<Node> visited = new HashSet<>();
        
        // Distance map using AVL Tree concept - but using HashMap for simplicity
        // In a full implementation, we'd use our AVLTree here
        Map<Node, Double> distances = new HashMap<>();
        
        // Initialize
        start.setGCost(0);
        distances.put(start, 0.0);
        priorityQueue.add(start);
        visitedNodesCount++;
        
        // Main Dijkstra loop
        while (!priorityQueue.isEmpty()) {
            Node current = priorityQueue.poll();
            
            // Skip if already visited via a shorter path
            if (visited.contains(current)) {
                continue;
            }
            
            visited.add(current);
            current.setVisited(true);
            
            // Check if we've reached the goal
            if (current.equals(end)) {
                System.out.println("Goal reached! Reconstructing path...");
                return reconstructPath(current);
            }
            
            // Explore neighbors using DoublyLinkedList iterator
            Iterator<Node> neighborIterator = graph.getNeighborIterator(current);
            while (neighborIterator.hasNext()) {
                Node neighbor = neighborIterator.next();
                
                // Skip walls
                if (neighbor.getType() == NodeType.WALL) {
                    continue;
                }
                
                visitedNodesCount++;
                
                // Calculate new distance
                double newDist = current.getGCost() + getMovementCost(current, neighbor);
                
                // If we found a shorter path to neighbor
                if (!distances.containsKey(neighbor) || newDist < distances.get(neighbor)) {
                    distances.put(neighbor, newDist);
                    neighbor.setGCost(newDist);
                    neighbor.setParent(current);
                    
                    // Add to priority queue
                    priorityQueue.add(neighbor);
                    
                    System.out.println("  Updated " + neighbor + " with distance=" + newDist);
                }
            }
        }
        
        // No path found
        System.out.println("No path found from " + start + " to " + end);
        return null;
    }
    
    /**
     * Calculates the movement cost between adjacent nodes.
     * 
     * @param from Starting node
     * @param to Target node
     * @return Movement cost
     */
    private double getMovementCost(Node from, Node to) {
        // Could be extended to use edge weights from graph
        return 1.0;
    }
    
    /**
     * Reconstructs the path by following parent pointers.
     * 
     * @param goal The goal node
     * @return DoublyLinkedList containing the path
     */
    private DoublyLinkedList<Node> reconstructPath(Node goal) {
        DoublyLinkedList<Node> path = new DoublyLinkedList<>();
        Node current = goal;
        pathLength = 0;
        pathCost = goal.getGCost();
        
        while (current != null) {
            path.addFirst(current);
            current = current.getParent();
            pathLength++;
        }
        
        System.out.println("Path reconstructed with " + pathLength + " nodes, total cost: " + pathCost);
        
        return path;
    }
    
    @Override
    public String getAlgorithmName() {
        return "Dijkstra's Algorithm";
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