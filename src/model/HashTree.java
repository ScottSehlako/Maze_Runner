package model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Custom implementation of a Hash Tree (also known as Hash Tree or Merkle Tree).
 * Combines hashing with tree structure for efficient data organization.
 * Used for:
 * - Fast lookup of nodes by multiple criteria
 * - Organizing nodes by their hash values for quick comparison
 * - Detecting duplicate or similar image regions
 * 
 * @param <K> The key type
 * @param <V> The value type
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class HashTree<K, V> {
    
    /**
     * Represents a node in the hash tree.
     * Each node stores a key hash and multiple values that hash to this node.
     */
    private static class HashTreeNode<K, V> {
        int hash;                       // Hash of the key
        List<K> keys;                   // Keys with this hash (handle collisions)
        List<V> values;                  // Values corresponding to keys
        List<HashTreeNode<K, V>> children; // Child nodes (tree structure)
        
        /**
         * Constructs a hash tree node with a specific hash.
         * 
         * @param hash The hash value for this node
         */
        HashTreeNode(int hash) {
            this.hash = hash;
            this.keys = new ArrayList<>();
            this.values = new ArrayList<>();
            this.children = new ArrayList<>();
        }
        
        /**
         * Adds a key-value pair to this node.
         * 
         * @param key The key
         * @param value The value
         */
        void add(K key, V value) {
            keys.add(key);
            values.add(value);
        }
        
        /**
         * Gets a value by key from this node.
         * 
         * @param key The key to find
         * @return The value, or null if not found
         */
        V get(K key) {
            for (int i = 0; i < keys.size(); i++) {
                if (keys.get(i).equals(key)) {
                    return values.get(i);
                }
            }
            return null;
        }
        
        /**
         * Checks if this node contains a key.
         * 
         * @param key The key
         * @return true if contains
         */
        boolean containsKey(K key) {
            return keys.contains(key);
        }
        
        /**
         * Removes a key-value pair.
         * 
         * @param key The key to remove
         * @return true if removed
         */
        boolean remove(K key) {
            for (int i = 0; i < keys.size(); i++) {
                if (keys.get(i).equals(key)) {
                    keys.remove(i);
                    values.remove(i);
                    return true;
                }
            }
            return false;
        }
    }
    
    private static final int DEFAULT_DEPTH = 4;      // Default tree depth
    private static final int DEFAULT_BRANCHING = 16; // Number of children per node
    
    private HashTreeNode<K, V> root;
    private int depth;           // Maximum depth of the tree
    private int branchingFactor; // Number of possible children per node
    private int size;            // Number of key-value pairs
    
    /**
     * Constructs a hash tree with default parameters.
     */
    public HashTree() {
        this(DEFAULT_DEPTH, DEFAULT_BRANCHING);
    }
    
    /**
     * Constructs a hash tree with specified depth and branching factor.
     * 
     * @param depth Maximum tree depth
     * @param branchingFactor Number of children per node
     */
    public HashTree(int depth, int branchingFactor) {
        this.depth = depth;
        this.branchingFactor = branchingFactor;
        this.root = new HashTreeNode<>(0); // Root hash is 0
        this.size = 0;
    }
    
    /**
     * Inserts a key-value pair into the hash tree.
     * Uses multiple hash levels to determine placement.
     * 
     * @param key The key
     * @param value The value
     */
    public void insert(K key, V value) {
        insert(root, key, value, 0);
        size++;
    }
    
    /**
     * Recursive insert helper.
     * 
     * @param node Current node
     * @param key The key
     * @param value The value
     * @param currentDepth Current depth in tree
     */
    private void insert(HashTreeNode<K, V> node, K key, V value, int currentDepth) {
        if (currentDepth >= depth) {
            // Reached maximum depth, store here
            node.add(key, value);
            return;
        }
        
        // Calculate hash fragment for this level
        int hashCode = key.hashCode();
        // Get bits for this level (based on branching factor)
        int index = (hashCode >> (currentDepth * 4)) & (branchingFactor - 1);
        
        // Ensure children list is large enough
        while (node.children.size() <= index) {
            node.children.add(null);
        }
        
        // Create child if it doesn't exist
        if (node.children.get(index) == null) {
            // Create child with combined hash
            int childHash = (node.hash << 4) | index;
            node.children.set(index, new HashTreeNode<>(childHash));
        }
        
        // Recursively insert into appropriate child
        insert(node.children.get(index), key, value, currentDepth + 1);
    }
    
    /**
     * Searches for a value by key.
     * 
     * @param key The key
     * @return The value, or null if not found
     */
    public V search(K key) {
        return search(root, key, 0);
    }
    
    /**
     * Recursive search helper.
     * 
     * @param node Current node
     * @param key Key to find
     * @param currentDepth Current depth
     * @return The value or null
     */
    private V search(HashTreeNode<K, V> node, K key, int currentDepth) {
        if (currentDepth >= depth) {
            // At leaf level, check stored values
            return node.get(key);
        }
        
        int hashCode = key.hashCode();
        int index = (hashCode >> (currentDepth * 4)) & (branchingFactor - 1);
        
        if (index < node.children.size() && node.children.get(index) != null) {
            // Search in appropriate child
            return search(node.children.get(index), key, currentDepth + 1);
        }
        
        return null; // Not found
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
     * Removes a key-value pair.
     * 
     * @param key The key to remove
     * @return true if removed
     */
    public boolean remove(K key) {
        boolean result = remove(root, key, 0);
        if (result) {
            size--;
        }
        return result;
    }
    
    /**
     * Recursive remove helper.
     * 
     * @param node Current node
     * @param key Key to remove
     * @param currentDepth Current depth
     * @return true if removed
     */
    private boolean remove(HashTreeNode<K, V> node, K key, int currentDepth) {
        if (currentDepth >= depth) {
            return node.remove(key);
        }
        
        int hashCode = key.hashCode();
        int index = (hashCode >> (currentDepth * 4)) & (branchingFactor - 1);
        
        if (index < node.children.size() && node.children.get(index) != null) {
            return remove(node.children.get(index), key, currentDepth + 1);
        }
        
        return false;
    }
    
    /**
     * Gets all keys in the tree.
     * 
     * @return List of all keys
     */
    public List<K> getAllKeys() {
        List<K> keys = new ArrayList<>();
        collectKeys(root, keys);
        return keys;
    }
    
    /**
     * Recursive key collection helper.
     * 
     * @param node Current node
     * @param keys List to collect keys into
     */
    private void collectKeys(HashTreeNode<K, V> node, List<K> keys) {
        // Add keys from this node
        keys.addAll(node.keys);
        
        // Recursively collect from children
        for (HashTreeNode<K, V> child : node.children) {
            if (child != null) {
                collectKeys(child, keys);
            }
        }
    }
    
    /**
     * Returns the number of key-value pairs.
     * 
     * @return The size
     */
    public int size() {
        return size;
    }
    
    /**
     * Checks if the tree is empty.
     * 
     * @return true if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Gets the tree depth.
     * 
     * @return The depth
     */
    public int getDepth() {
        return depth;
    }
    
    /**
     * Gets the branching factor.
     * 
     * @return The branching factor
     */
    public int getBranchingFactor() {
        return branchingFactor;
    }
}