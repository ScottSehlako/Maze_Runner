package model;

/**
 * Represents an edge connecting two nodes in the graph
 */
public class Edge {
    private Node from;
    private Node to;
    private double weight;
    
    public Edge(Node from, Node to) {
        this(from, to, 1.0); // Default weight of 1
    }
    
    public Edge(Node from, Node to, double weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }
    
    public Node getFrom() { return from; }
    
    public Node getTo() { return to; }
    
    public double getWeight() { return weight; }
    
    public void setWeight(double weight) { this.weight = weight; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Edge edge = (Edge) obj;
        return from.equals(edge.from) && to.equals(edge.to);
    }
    
    @Override
    public int hashCode() {
        return 31 * from.hashCode() + to.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Edge[%d→%d, w=%.2f]", from.getId(), to.getId(), weight);
    }
}