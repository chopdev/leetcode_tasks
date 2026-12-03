/*
1514. Path with Maximum Probability
https://leetcode.com/problems/path-with-maximum-probability/

Given an undirected graph with a success probability on each edge, return the
largest product of probabilities along any path from start to end. Return 0
if no path exists.
*/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

class Solution {
    record Edge(int node, double succProb) {}
    record State(int node, double total) {}

    /**
     * Time: O((V + E) log V)
     * Space: O(V + E)
     */
    public double maxProbability(int n, int[][] edges, double[] succProb, int start_node, int end_node) {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        for (int i = 0; i < n; i++) graph.put(i, new ArrayList<>());

        for (int i = 0; i < edges.length; i++) {
            int[] edge = edges[i];
            int a = edge[0];
            int b = edge[1];
            graph.get(a).add(new Edge(b, succProb[i]));
            graph.get(b).add(new Edge(a, succProb[i]));
        }

        double[] best = new double[n];
        Arrays.fill(best, -1.0);
        best[start_node] = 1.0;

        PriorityQueue<State> pq = new PriorityQueue<>((a, b) -> Double.compare(b.total, a.total)); // max heap
        pq.offer(new State(start_node, 1.0)); // probability of getting to the start node is 1

        while (!pq.isEmpty()) {
            State curr = pq.poll();
            int node = curr.node;

            if (best[node] > curr.total) continue; // we already found a better option

            for (Edge edge : graph.get(node)) {
                double nextProbability = edge.succProb * curr.total;
                if (best[edge.node] < nextProbability) {
                    best[edge.node] = nextProbability;
                    pq.offer(new State(edge.node, edge.succProb * curr.total));
                }
            }
        }

        return best[end_node] == -1.0 ? 0.0 : best[end_node];
    }
}
