package model;

/**
 * Enum representing the type of each node in the maze graph.
 * Used throughout the application to classify different regions of the maze.
 * 
 * @author Group [Your Group Name]
 * @version 1.0
 * @since 2026-03-15
 */
public enum NodeType {
    /** Impassable black pixels that form the maze walls */
    WALL,      
    /** Walkable white pixels that form the maze paths */
    PATH,      
    /** Starting point (red) where path finding begins */
    START,     
    /** Ending point (green) where path finding ends */
    END;       
    
    /**
     * Returns a visual representation of the node type for debugging.
     * 
     * @return String character representing this node type
     */
    @Override
    public String toString() {
        switch(this) {
            case WALL: return "█";      // Solid block for wall
            case PATH: return "·";      // Dot for path
            case START: return "S";     // S for start
            case END: return "E";       // E for end
            default: return "?";
        }
    }
}