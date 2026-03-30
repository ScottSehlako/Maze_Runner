package model;

/**
 * Custom implementation of an AVL Tree (self-balancing binary search tree).
 * Used for efficient storage and retrieval of nodes by their coordinates.
 * AVL property ensures O(log n) search, insert, and delete operations.
 * 
 * @param <K> The key type (must be Comparable)
 * @param <V> The value type
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class AVLTree<K extends Comparable<K>, V> {
    
    /**
     * Inner class representing a node in the AVL tree.
     * Each node stores a key-value pair and maintains height for balancing.
     */
    private class AVLNode {
        K key;              // The key used for ordering (e.g., "x,y" coordinates)
        V value;            // The value stored (e.g., Node object)
        AVLNode left;       // Left child (smaller keys)
        AVLNode right;      // Right child (larger keys)
        int height;         // Height of this node for balance calculation
        int size;           // Number of nodes in this subtree
        
        /**
         * Constructs a new AVL node.
         * 
         * @param key The key
         * @param value The value
         */
        AVLNode(K key, V value) {
            this.key = key;
            this.value = value;
            this.left = null;
            this.right = null;
            this.height = 1;     // New node starts with height 1
            this.size = 1;       // Subtree size starts at 1
        }
    }
    
    private AVLNode root;     // Root of the AVL tree
    
    /**
     * Constructs an empty AVL tree.
     */
    public AVLTree() {
        this.root = null;
    }
    
    /**
     * Returns the height of a node (0 if null).
     * 
     * @param node The node
     * @return The height
     */
    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }
    
    /**
     * Returns the size of a node's subtree (0 if null).
     * 
     * @param node The node
     * @return The subtree size
     */
    private int size(AVLNode node) {
        return node == null ? 0 : node.size;
    }
    
    /**
     * Updates the height and size of a node based on its children.
     * 
     * @param node The node to update
     */
    private void updateNode(AVLNode node) {
        if (node != null) {
            // Height = 1 + max of children's heights
            node.height = 1 + Math.max(height(node.left), height(node.right));
            // Size = 1 + sizes of both children
            node.size = 1 + size(node.left) + size(node.right);
        }
    }
    
    /**
     * Calculates the balance factor of a node.
     * Balance factor = height(left) - height(right)
     * AVL property requires |balance factor| ≤ 1
     * 
     * @param node The node
     * @return The balance factor
     */
    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }
    
    /**
     * Performs a right rotation (left-heavy case).
     * 
     * Before:        After:
     *     y           x
     *    / \         / \
     *   x   T3      T1  y
     *  / \             / \
     * T1 T2           T2 T3
     * 
     * @param y The node to rotate
     * @return The new root after rotation
     */
    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        
        // Perform rotation
        x.right = y;
        y.left = T2;
        
        // Update heights and sizes
        updateNode(y);
        updateNode(x);
        
        return x; // New root
    }
    
    /**
     * Performs a left rotation (right-heavy case).
     * 
     * Before:        After:
     *   x               y
     *  / \             / \
     * T1  y           x   T3
     *    / \         / \
     *   T2 T3       T1 T2
     * 
     * @param x The node to rotate
     * @return The new root after rotation
     */
    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        
        // Perform rotation
        y.left = x;
        x.right = T2;
        
        // Update heights and sizes
        updateNode(x);
        updateNode(y);
        
        return y; // New root
    }
    
    /**
     * Inserts a key-value pair into the AVL tree.
     * 
     * @param key The key
     * @param value The value
     */
    public void insert(K key, V value) {
        root = insert(root, key, value);
    }
    
    /**
     * Recursive insert helper with AVL balancing.
     * 
     * @param node Current node in recursion
     * @param key Key to insert
     * @param value Value to insert
     * @return The (possibly new) root of this subtree
     */
    private AVLNode insert(AVLNode node, K key, V value) {
        // 1. Perform standard BST insertion
        if (node == null) {
            return new AVLNode(key, value);
        }
        
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, value);
        } else {
            // Key already exists, update value
            node.value = value;
            return node;
        }
        
        // 2. Update height and size of this node
        updateNode(node);
        
        // 3. Check balance and rotate if needed (AVL property)
        int balance = getBalance(node);
        
        // Left Left Case (single right rotation)
        if (balance > 1 && key.compareTo(node.left.key) < 0) {
            return rotateRight(node);
        }
        
        // Right Right Case (single left rotation)
        if (balance < -1 && key.compareTo(node.right.key) > 0) {
            return rotateLeft(node);
        }
        
        // Left Right Case (left rotation then right rotation)
        if (balance > 1 && key.compareTo(node.left.key) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        
        // Right Left Case (right rotation then left rotation)
        if (balance < -1 && key.compareTo(node.right.key) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        
        return node; // No rotation needed
    }
    
    /**
     * Searches for a value by key.
     * 
     * @param key The key to search for
     * @return The value, or null if not found
     */
    public V search(K key) {
        return search(root, key);
    }
    
    /**
     * Recursive search helper.
     * 
     * @param node Current node
     * @param key Key to find
     * @return The value or null
     */
    private V search(AVLNode node, K key) {
        if (node == null) {
            return null;
        }
        
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            return search(node.left, key);
        } else if (cmp > 0) {
            return search(node.right, key);
        } else {
            return node.value; // Found!
        }
    }
    
    /**
     * Checks if the tree contains a key.
     * 
     * @param key The key
     * @return true if exists
     */
    public boolean containsKey(K key) {
        return search(key) != null;
    }
    
    /**
     * Gets the minimum key in the tree.
     * 
     * @return The minimum key, or null if empty
     */
    public K getMin() {
        if (root == null) return null;
        AVLNode node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.key;
    }
    
    /**
     * Gets the maximum key in the tree.
     * 
     * @return The maximum key, or null if empty
     */
    public K getMax() {
        if (root == null) return null;
        AVLNode node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.key;
    }
    
    /**
     * Returns the number of key-value pairs.
     * 
     * @return The size
     */
    public int size() {
        return size(root);
    }
    
    /**
     * Checks if the tree is empty.
     * 
     * @return true if empty
     */
    public boolean isEmpty() {
        return root == null;
    }
    
    /**
     * In-order traversal (useful for debugging).
     */
    public void inOrderTraversal() {
        inOrderTraversal(root);
    }
    
    /**
     * Recursive in-order traversal helper.
     */
    private void inOrderTraversal(AVLNode node) {
        if (node != null) {
            inOrderTraversal(node.left);
            System.out.println(node.key + " -> " + node.value);
            inOrderTraversal(node.right);
        }
    }
}