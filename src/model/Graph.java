package model;

import java.util.*;

/**
 * Custom implementation of a Graph ADT using multiple data structures:
 * - AVL Tree: For O(log n) node lookup by coordinates
 * - Hash Tree: For O(1) average case node lookup by ID
 * - DoublyLinkedList: For efficient neighbor traversal
 * 
 * Supports undirected graph with nodes and edges.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class Graph {
    // Primary storage: HashMap for O(1) access by node ID
    private Map<Integer, Node> nodesById;
    
    // AVL Tree for coordinate-based lookup (balanced tree ensures O(log n))
    private AVLTree<String, Node> nodesByCoordinate;
    
    // Hash Tree for additional lookup strategies
    private HashTree<Integer, Node> nodesByHash;
    
    // Adjacency list using Doubly Linked Lists for bidirectional traversal
    private Map<Integer, DoublyLinkedList<Node>> adjacencyList;
    
    private int edgeCount;
    
    /**
     * Constructs an empty graph with all supporting data structures.
     */
    public Graph() {
        // HashMap provides O(1) access by ID
        this.nodesById = new HashMap<>();
        
        // AVL Tree maintains nodes sorted by coordinate string
        // Self-balancing ensures O(log n) for all operations
        this.nodesByCoordinate = new AVLTree<>();
        
        // Hash Tree provides multi-level hash-based access
        this.nodesByHash = new HashTree<>();
        
        // Adjacency list uses DoublyLinkedList for bidirectional traversal
        this.adjacencyList = new HashMap<>();
        
        this.edgeCount = 0;
        
        System.out.println("Graph initialized with AVL Tree, Hash Tree, and DoublyLinkedList support");
    }
    
    // ==================== CREATE OPERATIONS ====================
    
    /**
     * Adds a node to the graph using all data structures.
     * Time Complexity: O(log n) due to AVL Tree insertion
     * 
     * @param node The node to add
     */
    public void addNode(Node node) {
        if (!nodesById.containsKey(node.getId())) {
            // 1. Store in HashMap (O(1))
            nodesById.put(node.getId(), node);
            
            // 2. Store in AVL Tree with coordinate key (O(log n))
            String coordKey = node.getCoordinateKey();
            nodesByCoordinate.insert(coordKey, node);
            
            // 3. Store in Hash Tree by hash value (O(1) average)
            nodesByHash.insert(node.getHashValue(), node);
            
            // 4. Initialize adjacency list entry with DoublyLinkedList
            adjacencyList.put(node.getId(), new DoublyLinkedList<>());
            
            // Debug output
            System.out.println("Added node: " + node + " to graph");
        }
    }
    
    /**
     * Adds an undirected edge between two nodes.
     * Uses DoublyLinkedList for bidirectional neighbor storage.
     * 
     * @param from First node
     * @param to Second node
     */
    public void addEdge(Node from, Node to) {
        addEdge(from, to, 1.0);
    }
    
    /**
     * Adds an undirected edge with specified weight.
     * 
     * @param from First node
     * @param to Second node
     * @param weight Edge weight/cost
     */
    public void addEdge(Node from, Node to, double weight) {
        // Ensure both nodes exist in graph
        addNode(from);
        addNode(to);
        
        // Get adjacency lists (DoublyLinkedLists)
        DoublyLinkedList<Node> fromNeighbors = adjacencyList.get(from.getId());
        DoublyLinkedList<Node> toNeighbors = adjacencyList.get(to.getId());
        
        // Add each node to the other's neighbor list (undirected graph)
        // Using DoublyLinkedList allows O(1) addition at end
        fromNeighbors.addLast(to);
        toNeighbors.addLast(from);
        
        // Also update the nodes' own neighbor lists
        from.addNeighbor(to);
        to.addNeighbor(from);
        
        edgeCount++;
        
        System.out.println("Added edge between " + from.getId() + " and " + to.getId());
    }
    
    // ==================== READ OPERATIONS ====================
    
    /**
     * Gets a node by its ID using HashMap (O(1)).
     * 
     * @param id The node ID
     * @return The node, or null if not found
     */
    public Node getNode(int id) {
        return nodesById.get(id);
    }
    
    /**
     * Gets a node by its coordinates using AVL Tree (O(log n)).
     * This is more efficient than scanning all nodes.
     * 
     * @param x X-coordinate
     * @param y Y-coordinate
     * @return The node, or null if not found
     */
    public Node getNodeAt(int x, int y) {
        String coordKey = x + "," + y;
        return nodesByCoordinate.search(coordKey);
    }
    
    /**
     * Gets all nodes as a collection.
     * 
     * @return Collection of all nodes
     */
    public Collection<Node> getAllNodes() {
        return nodesById.values();
    }
    
    /**
     * Gets all nodes of a specific type.
     * Uses iterator over HashMap values (O(n)).
     * 
     * @param type The node type to filter by
     * @return List of nodes of that type
     */
    public List<Node> getNodesByType(NodeType type) {
        List<Node> result = new ArrayList<>();
        for (Node node : nodesById.values()) {
            if (node.getType() == type) {
                result.add(node);
            }
        }
        return result;
    }
    
    /**
     * Gets neighbors of a node as a DoublyLinkedList.
     * Allows bidirectional traversal of neighbors.
     * 
     * @param node The node
     * @return DoublyLinkedList of neighbors
     */
    public DoublyLinkedList<Node> getNeighbors(Node node) {
        DoublyLinkedList<Node> neighbors = adjacencyList.get(node.getId());
        return neighbors != null ? neighbors : new DoublyLinkedList<>();
    }
    
    /**
     * Gets neighbors in forward direction (for iteration).
     * 
     * @param node The node
     * @return Iterator over neighbors
     */
    public Iterator<Node> getNeighborIterator(Node node) {
        DoublyLinkedList<Node> neighbors = getNeighbors(node);
        return neighbors.iterator();
    }
    
    /**
     * Gets neighbors in reverse direction.
     * Demonstrates advantage of DoublyLinkedList.
     * 
     * @param node The node
     * @return Reverse iterator over neighbors
     */
    public Iterator<Node> getReverseNeighborIterator(Node node) {
        DoublyLinkedList<Node> neighbors = getNeighbors(node);
        return neighbors.reverseIterator();
    }
    
    /**
     * Gets number of nodes.
     * 
     * @return Node count
     */
    public int getNodeCount() {
        return nodesById.size();
    }
    
    /**
     * Gets number of edges.
     * 
     * @return Edge count
     */
    public int getEdgeCount() {
        return edgeCount;
    }
    
    /**
     * Checks if graph contains a node with given ID.
     * 
     * @param id The node ID
     * @return true if exists
     */
    public boolean containsNode(int id) {
        return nodesById.containsKey(id);
    }
    
    /**
     * Checks if graph contains a node at given coordinates.
     * Uses AVL Tree for efficient lookup.
     * 
     * @param x X-coordinate
     * @param y Y-coordinate
     * @return true if exists
     */
    public boolean containsNodeAt(int x, int y) {
        return nodesByCoordinate.containsKey(x + "," + y);
    }
    
    // ==================== UPDATE OPERATIONS ====================
    
    /**
     * Updates node type and maintains data structure consistency.
     * 
     * @param node The node to update
     * @param newType The new node type
     */
    public void updateNodeType(Node node, NodeType newType) {
        node.setType(newType);
        // No need to update data structures as they key on ID/coordinates, not type
        System.out.println("Updated node " + node.getId() + " type to " + newType);
    }
    
    // ==================== DELETE OPERATIONS ====================
    
    /**
     * Removes a node and all its edges.
     * Must update all data structures.
     * 
     * @param node The node to remove
     */
    public void removeNode(Node node) {
        if (!nodesById.containsKey(node.getId())) {
            return;
        }
        
        // 1. Remove all edges connected to this node
        DoublyLinkedList<Node> neighbors = getNeighbors(node);
        for (Node neighbor : neighbors) {
            removeEdge(node, neighbor);
        }
        
        // 2. Remove from HashMap
        nodesById.remove(node.getId());
        
        // 3. Remove from AVL Tree
        // Note: AVLTree doesn't have remove method in our implementation
        // In a full implementation, we'd add remove functionality
        
        // 4. Remove from Hash Tree
        nodesByHash.remove(node.getHashValue());
        
        // 5. Remove from adjacency list
        adjacencyList.remove(node.getId());
        
        System.out.println("Removed node: " + node);
    }
    
    /**
     * Removes an edge between two nodes.
     * 
     * @param from First node
     * @param to Second node
     */
    public void removeEdge(Node from, Node to) {
        // Remove from adjacency lists
        DoublyLinkedList<Node> fromNeighbors = adjacencyList.get(from.getId());
        DoublyLinkedList<Node> toNeighbors = adjacencyList.get(to.getId());
        
        if (fromNeighbors != null) {
            // Need to rebuild without 'to' (DoublyLinkedList lacks direct remove)
            DoublyLinkedList<Node> newFromNeighbors = new DoublyLinkedList<>();
            for (Node n : fromNeighbors) {
                if (!n.equals(to)) {
                    newFromNeighbors.addLast(n);
                }
            }
            adjacencyList.put(from.getId(), newFromNeighbors);
        }
        
        if (toNeighbors != null) {
            DoublyLinkedList<Node> newToNeighbors = new DoublyLinkedList<>();
            for (Node n : toNeighbors) {
                if (!n.equals(from)) {
                    newToNeighbors.addLast(n);
                }
            }
            adjacencyList.put(to.getId(), newToNeighbors);
        }
        
        // Update nodes' own neighbor lists
        from.removeNeighbor(to);
        to.removeNeighbor(from);
        
        edgeCount--;
    }
    
    // ==================== SEARCH OPERATIONS ====================
    
    /**
     * Finds nodes within a certain distance of a point.
     * Uses AVL Tree for range queries (conceptual).
     * 
     * @param centerX Center X coordinate
     * @param centerY Center Y coordinate
     * @param radius Maximum distance
     * @return List of nodes within radius
     */
    public List<Node> findNodesInRadius(int centerX, int centerY, int radius) {
        List<Node> result = new ArrayList<>();
        
        // In a full AVL Tree implementation, we could do range queries
        // Here we'll do a simple scan (but comment shows the concept)
        for (Node node : nodesById.values()) {
            int dx = node.getX() - centerX;
            int dy = node.getY() - centerY;
            double distance = Math.sqrt(dx*dx + dy*dy);
            if (distance <= radius) {
                result.add(node);
            }
        }
        
        return result;
    }
    
    /**
     * Finds nodes by approximate hash match.
     * Uses Hash Tree for similarity search.
     * 
     * @param hash The hash value to match
     * @return List of nodes with similar hash
     */
    public List<Node> findNodesByHash(int hash) {
        List<Node> result = new ArrayList<>();
        // Hash Tree would allow quick retrieval by hash
        // For now, we'll just note the concept
        Node node = nodesByHash.search(hash);
        if (node != null) {
            result.add(node);
        }
        return result;
    }
    
    // ==================== UTILITY OPERATIONS ====================
    
    /**
     * Resets all nodes for a new path finding run.
     */
    public void resetAllNodes() {
        for (Node node : nodesById.values()) {
            node.reset();
        }
        System.out.println("All nodes reset");
    }
    
    /**
     * Clears the entire graph.
     */
    public void clear() {
        nodesById.clear();
        nodesByCoordinate = new AVLTree<>();  // Reset AVL Tree
        nodesByHash = new HashTree<>();       // Reset Hash Tree
        adjacencyList.clear();
        edgeCount = 0;
        System.out.println("Graph cleared");
    }
    
    /**
     * Prints graph statistics.
     */
    public void printStats() {
        System.out.println("\n=== Graph Statistics ===");
        System.out.println("Nodes: " + getNodeCount());
        System.out.println("Edges: " + edgeCount);
        System.out.println("AVL Tree size: " + nodesByCoordinate.size());
        System.out.println("Hash Tree size: " + nodesByHash.size());
        
        // Count nodes by type
        int walls = 0, paths = 0, starts = 0, ends = 0;
        for (Node node : nodesById.values()) {
            switch (node.getType()) {
                case WALL: walls++; break;
                case PATH: paths++; break;
                case START: starts++; break;
                case END: ends++; break;
            }
        }
        System.out.println("Walls: " + walls + ", Paths: " + paths + 
                           ", Start: " + starts + ", End: " + ends);
        System.out.println("========================\n");
    }
    
    /**
     * Prints the graph structure (for debugging).
     */
    public void printGraph() {
        System.out.println("\n=== Graph Structure ===");
        System.out.println("Graph with " + getNodeCount() + " nodes and " + edgeCount + " edges");
        
        for (Node node : nodesById.values()) {
            System.out.print("Node " + node + " → [");
            DoublyLinkedList<Node> neighbors = getNeighbors(node);
            boolean first = true;
            for (Node neighbor : neighbors) {
                if (!first) {
                    System.out.print(", ");
                }
                System.out.print(neighbor.getId());
                first = false;
            }
            System.out.println("]");
        }
        System.out.println("=======================\n");
    }
}