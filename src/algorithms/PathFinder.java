package algorithms;

import model.Graph;
import model.Node;
import model.DoublyLinkedList;

/**
 * Interface defining the contract for all path finding algorithms.
 * Following the Strategy pattern to allow different algorithms to be swapped.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public interface PathFinder {
    
    /**
     * Finds a path from start node to end node in the given graph.
     * 
     * @param graph The graph representing the maze
     * @param start The starting node
     * @param end The target node
     * @return A DoublyLinkedList containing the path nodes in order,
     *         or null if no path exists
     */
    DoublyLinkedList<Node> findPath(Graph graph, Node start, Node end);
    
    /**
     * Gets the name of the algorithm for display purposes.
     * 
     * @return Algorithm name
     */
    String getAlgorithmName();
    
    /**
     * Gets the number of nodes visited during the last search.
     * Useful for performance comparison.
     * 
     * @return Number of visited nodes
     */
    int getVisitedNodesCount();
    
    /**
     * Gets the path length (number of steps) from the last search.
     * 
     * @return Path length, or 0 if no path found
     */
    int getPathLength();
    
    /**
     * Gets the total cost of the path from the last search.
     * 
     * @return Total cost
     */
    double getPathCost();
}