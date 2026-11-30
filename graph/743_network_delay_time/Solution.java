/**
 743. Network Delay Time
 https://leetcode.com/problems/network-delay-time/description/

 There are N network nodes, labelled 1 to N.

 Given times, a list of travel times as directed edges times[i] = (u, v, w), where u is the source node, v is the target node, and w is the time it takes for a signal to travel from source to target.

 Now, we send a signal from a certain node K. How long will it take for all nodes to receive the signal? If it is impossible, return -1.

 Note:
 N will be in the range [1, 100].
 K will be in the range [1, N].
 The length of times will be in the range [1, 6000].
 All edges times[i] = (u, v, w) will have 1 <= u, v <= N and 1 <= w <= 100.


 SOLUTIONS
 https://leetcode.com/problems/network-delay-time/solution/
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

class Solution {

    // Named WeightedEdge to avoid shadowing the older implementation's Edge class.
    record WeightedEdge(int dest, int time) {}
    record State(int node, int distance) {} // distance to the current node state

    /**
     * Dijkstra
     *
     * Use:
     * - Weighted graph
     * - Shortest path
     * - All edge weights >= 0
     *
     * State:
     * dist[node] = best distance found
     *
     * Min-heap: (node, distance)
     *
     * Process:
     * 1. Pop smallest distance.
     * 2. Skip stale heap entries.
     * 3. Relax outgoing edges:
     *    newDist = dist[curr] + weight
     * 4. If newDist < dist[next] (or next is undiscovered):
     *    update + push into heap.
     *
     * Important:
     * PriorityQueue has no decrease-key: push a new state,
     * then skip old/stale states later.
     *
     * Time: O((V + E) log V)
     * Space: O(V + E)
     */
    public int networkDelayTime(int[][] times, int n, int k) {
        List<List<WeightedEdge>> graph = new ArrayList<>();
        for (int i = 0; i < n + 1; i++) graph.add(new ArrayList<>());
        for (int[] tuple : times) graph.get(tuple[0]).add(new WeightedEdge(tuple[1], tuple[2]));

        PriorityQueue<State> pq = new PriorityQueue<>((a, b) -> Integer.compare(a.distance, b.distance));
        int[] dist = new int[n + 1]; // shortest distance discovered so far from k to v
        Arrays.fill(dist, -1);

        dist[k] = 0;
        pq.offer(new State(k, 0));

        while (!pq.isEmpty()) {
            State curr = pq.poll();

            // Skip outdated entries.
            if (curr.distance > dist[curr.node]) continue;

            for (WeightedEdge edge : graph.get(curr.node)) {
                int next = edge.dest;

                if (dist[next] == -1 || dist[next] > edge.time + curr.distance) {
                    dist[next] = edge.time + curr.distance; // found a shorter path
                    pq.offer(new State(next, dist[next]));
                }
            }
        }

        int maxTime = 0;
        for (int i = 1; i <= n; i++) {
            if (dist[i] == -1) return -1;
            maxTime = Math.max(maxTime, dist[i]);
        }

        return maxTime;
    }

    // NOT mine - Almost working solution
    // https://leetcode.com/problems/network-delay-time/solution/
    // approach 1 from here
    // intetesting how they implement a graph
    // Map<Integer, List<int[]>> graph = new HashMap();
    // key is source node, list - edges, int[] - int[0] weight, int[1] target node

    // Time complexity O(N^N), for each node we create N dfs branches
    public int networkDelayTimePreviousDfs(int[][] times, int N, int K) {
        if(times == null || times.length == 0) return -1;
        HashMap<Integer, Node> graph = new HashMap<>();
        for (int i = 0; i < times.length; i++) {
            int sourceNode = times[i][0];
            int targetNode = times[i][1];
            int weight = times[i][2];

            Node source = graph.getOrDefault(sourceNode, new Node(sourceNode));
            Node target = graph.getOrDefault(targetNode, new Node(targetNode));

            if(!graph.containsKey(sourceNode)) graph.put(sourceNode, source);
            if(!graph.containsKey(targetNode)) graph.put(targetNode, target);

            source.adjacent.add(new Edge(weight, target));
        }

        if(N > graph.size()) return -1;
        HashMap<Integer, Integer> nodeToTime = new HashMap<>();
        for (Integer key : graph.keySet())
            nodeToTime.put(key, Integer.MAX_VALUE);

        dfs(graph, K, 0, nodeToTime);

        int maxTime = Integer.MIN_VALUE;
        for (int time : nodeToTime.values()) {
            maxTime = Integer.max(time, maxTime);
        }

        return maxTime == Integer.MAX_VALUE ? -1 : maxTime;
    }

    public void dfs(HashMap<Integer, Node> graph, int K, int time, HashMap<Integer, Integer> nodeToTime) {
        if(time > nodeToTime.get(K)) return;

        Node curr = graph.get(K);
        nodeToTime.put(K, time);

        for(Edge edge : curr.adjacent) {
            int weight = edge.weight;
            dfs(graph, edge.target.val, time + weight, nodeToTime);
        }
    }


    // Good solution! Not mine
    // https://leetcode.com/problems/network-delay-time/solution/
    public int networkDelayTime2222(int[][] times, int N, int K) {
        HashMap<Integer, List<int[]>> graph = new HashMap<>();

        for(int[] arr : times) {
            if(!graph.containsKey(arr[0])) graph.put(arr[0], new ArrayList<>());
            if(!graph.containsKey(arr[1])) graph.put(arr[1], new ArrayList<>());
            List<int[]> edges = graph.get(arr[0]);
            edges.add(new int[] {arr[1], arr[2]}); // target node; dist from source to target
        }

        HashMap<Integer, Integer> nodeToDist = new HashMap<>();
        PriorityQueue<int[]> heap = new PriorityQueue<>((o1, o2) -> Integer.compare(o1[1], o2[1]));
        heap.add(new int[] {K, 0});

        while (!heap.isEmpty()) {
            int[] nodeWeight = heap.poll();
            int currNode = nodeWeight[0];
            int distToCurr = nodeWeight[1];
            if(nodeToDist.containsKey(currNode)) continue;  // in heap could be processed nodes, because we didn' remove them
            nodeToDist.put(currNode, distToCurr);

            for(int[] targetAndWeight : graph.get(currNode)) {
                int target = targetAndWeight[0];
                int dist = targetAndWeight[1];

                // here we could add more then one records with the same target,
                // thats why we need to check of target is processed
                if(!nodeToDist.containsKey(target))
                    heap.add(new int[] {target, dist + distToCurr});
            }
        }

        if(nodeToDist.size() != N) return -1;

        int maxTime = Integer.MIN_VALUE;
        for (int time : nodeToDist.values()) {
            maxTime = Integer.max(time, maxTime);
        }
        return maxTime;
    }
}
