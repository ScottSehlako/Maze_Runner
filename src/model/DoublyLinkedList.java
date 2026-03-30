package model;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Custom implementation of a Doubly Linked List data structure.
 * Used for efficient traversal in both directions, particularly useful for:
 * - Storing the solution path with ability to traverse forward/backward
 * - Maintaining order of visited nodes during graph traversal
 * - Generating directions by moving both ways through the path
 * 
 * @param <T> The type of elements stored in the list
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public class DoublyLinkedList<T> implements Iterable<T> {
    
    /**
     * Inner class representing a node in the doubly linked list.
     * Each node contains data and references to both previous and next nodes.
     */
    private static class Node<T> {
        T data;           // The actual data stored in this node
        Node<T> prev;     // Reference to the previous node (null if first)
        Node<T> next;     // Reference to the next node (null if last)
        
        /**
         * Constructs a new node with the given data.
         * 
         * @param data The data to store in this node
         */
        Node(T data) {
            this.data = data;
            this.prev = null;
            this.next = null;
        }
    }
    
    private Node<T> head;      // First node in the list
    private Node<T> tail;      // Last node in the list
    private int size;          // Number of elements in the list
    
    /**
     * Constructs an empty doubly linked list.
     */
    public DoublyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }
    
    /**
     * Adds an element to the end of the list.
     * Time complexity: O(1) - we maintain tail reference.
     * 
     * @param element The element to add
     */
    public void addLast(T element) {
        Node<T> newNode = new Node<>(element);
        
        if (isEmpty()) {
            // List is empty, new node becomes both head and tail
            head = newNode;
            tail = newNode;
        } else {
            // Link new node after current tail
            tail.next = newNode;    // Old tail points forward to new node
            newNode.prev = tail;    // New node points backward to old tail
            tail = newNode;         // Update tail to new node
        }
        size++;
    }
    
    /**
     * Adds an element to the beginning of the list.
     * Time complexity: O(1) - we maintain head reference.
     * 
     * @param element The element to add
     */
    public void addFirst(T element) {
        Node<T> newNode = new Node<>(element);
        
        if (isEmpty()) {
            // List is empty, new node becomes both head and tail
            head = newNode;
            tail = newNode;
        } else {
            // Link new node before current head
            head.prev = newNode;    // Old head points backward to new node
            newNode.next = head;    // New node points forward to old head
            head = newNode;         // Update head to new node
        }
        size++;
    }
    
    /**
     * Removes and returns the first element.
     * Time complexity: O(1) - we have direct head access.
     * 
     * @return The removed first element
     * @throws NoSuchElementException if the list is empty
     */
    public T removeFirst() {
        if (isEmpty()) {
            throw new NoSuchElementException("Cannot remove from empty list");
        }
        
        T data = head.data;
        
        if (head == tail) {
            // Only one element
            head = null;
            tail = null;
        } else {
            // Move head to next node
            head = head.next;
            head.prev = null;    // Remove backward link from new head
        }
        
        size--;
        return data;
    }
    
    /**
     * Removes and returns the last element.
     * Time complexity: O(1) - we maintain tail reference.
     * 
     * @return The removed last element
     * @throws NoSuchElementException if the list is empty
     */
    public T removeLast() {
        if (isEmpty()) {
            throw new NoSuchElementException("Cannot remove from empty list");
        }
        
        T data = tail.data;
        
        if (head == tail) {
            // Only one element
            head = null;
            tail = null;
        } else {
            // Move tail to previous node
            tail = tail.prev;
            tail.next = null;    // Remove forward link from new tail
        }
        
        size--;
        return data;
    }
    
    /**
     * Gets the first element without removing it.
     * 
     * @return The first element
     * @throws NoSuchElementException if the list is empty
     */
    public T getFirst() {
        if (isEmpty()) {
            throw new NoSuchElementException("List is empty");
        }
        return head.data;
    }
    
    /**
     * Gets the last element without removing it.
     * 
     * @return The last element
     * @throws NoSuchElementException if the list is empty
     */
    public T getLast() {
        if (isEmpty()) {
            throw new NoSuchElementException("List is empty");
        }
        return tail.data;
    }
    
    /**
     * Returns the element at the specified index.
     * Time complexity: O(n) - requires traversal.
     * 
     * @param index The index to get
     * @return The element at that index
     * @throws IndexOutOfBoundsException if index is invalid
     */
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        // Optimize by starting from closer end
        if (index < size / 2) {
            // Start from head
            Node<T> current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current.data;
        } else {
            // Start from tail (backward traversal - unique to doubly linked)
            Node<T> current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;
            }
            return current.data;
        }
    }
    
    /**
     * Returns the size of the list.
     * 
     * @return Number of elements
     */
    public int size() {
        return size;
    }
    
    /**
     * Checks if the list is empty.
     * 
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Returns an iterator over the elements in forward direction.
     * 
     * @return Iterator<T> for forward traversal
     */
    @Override
    public Iterator<T> iterator() {
        return new ForwardIterator();
    }
    
    /**
     * Returns an iterator for backward traversal.
     * This is a unique feature of doubly linked lists.
     * 
     * @return Iterator<T> for backward traversal
     */
    public Iterator<T> reverseIterator() {
        return new ReverseIterator();
    }
    
    /**
     * Forward iterator implementation.
     */
    private class ForwardIterator implements Iterator<T> {
        private Node<T> current = head;
        
        @Override
        public boolean hasNext() {
            return current != null;
        }
        
        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            T data = current.data;
            current = current.next;
            return data;
        }
    }
    
    /**
     * Reverse iterator implementation.
     * Demonstrates the advantage of doubly linked lists.
     */
    private class ReverseIterator implements Iterator<T> {
        private Node<T> current = tail;
        
        @Override
        public boolean hasNext() {
            return current != null;
        }
        
        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            T data = current.data;
            current = current.prev;
            return data;
        }
    }
    
    /**
     * Clears all elements from the list.
     */
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<T> current = head;
        while (current != null) {
            sb.append(current.data);
            if (current.next != null) {
                sb.append(" <-> ");  // Bidirectional arrows show doubly linked nature
            }
            current = current.next;
        }
        sb.append("]");
        return sb.toString();
    }
}