import java.util.ArrayList;
import java.util.List;

public class Node {
    List<LegacyEdge> adjacent;
    int val;
    boolean visited;

    public Node(int value) {
        adjacent = new ArrayList<>();
        val = value;
    }
}
