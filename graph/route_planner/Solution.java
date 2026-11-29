/*
Route Planner — Hello Interview
https://www.hellointerview.com/learn/ai-coding/problem-breakdowns/route-planner

Find the fastest transit route including a five-minute penalty for changing
lines, optionally subject to a maximum transfer count. Respect one-way edges.
*/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

class Route {
    public final List<String> stations;
    public final int totalTime;
    public final int transfers;

    public Route(List<String> stations, int totalTime, int transfers) {
        this.stations = stations;
        this.totalTime = totalTime;
        this.transfers = transfers;
    }
}

// State class to represent (station, currentLine) pairs
class State implements Comparable<State> {
    public final String station;
    public final String line; // null if at start
    public final int cost;

    public State(String station, String line, int cost) {
        this.station = station;
        this.line = line;
        this.cost = cost;
    }

    @Override
    public int compareTo(State other) {
        return Integer.compare(this.cost, other.cost);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof State)) return false;
        State other = (State) obj;
        return this.station.equals(other.station) &&
               Objects.equals(this.line, other.line);
    }

    @Override
    public int hashCode() {
        return Objects.hash(station, line);
    }
}

// State class for findRouteWithMaxTransfers: (station, currentLine, transferCount) pairs
class StateWithTransfers implements Comparable<StateWithTransfers> {
    public final String station;
    public final String line; // null if at start
    public final int transfers;
    public final int cost;

    public StateWithTransfers(String station, String line, int transfers, int cost) {
        this.station = station;
        this.line = line;
        this.transfers = transfers;
        this.cost = cost;
    }

    @Override
    public int compareTo(StateWithTransfers other) {
        return Integer.compare(this.cost, other.cost);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof StateWithTransfers)) return false;
        StateWithTransfers other = (StateWithTransfers) obj;
        return this.station.equals(other.station) &&
               Objects.equals(this.line, other.line) &&
               this.transfers == other.transfers;
    }

    @Override
    public int hashCode() {
        return Objects.hash(station, line, transfers);
    }
}

class Planner {
    public Network network;

    public Planner(Network network) {
        this.network = network;
    }

    public Route findRoute(String start, String end) {
        // Handle same station case
        if (start.equals(end)) {
            return new Route(Arrays.asList(start), 0, 0);
        }

        // Dijkstra's algorithm with (station, line) state
        PriorityQueue<State> pq = new PriorityQueue<>();
        Map<State, Integer> distance = new HashMap<>();
        Map<State, State> parent = new HashMap<>();
        Set<State> visited = new HashSet<>();

        // Initialize start state with no line (null)
        State startState = new State(start, null, 0);
        pq.offer(startState);
        distance.put(startState, 0);

        while (!pq.isEmpty()) {
            State current = pq.poll();

            // Skip if already visited
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);

            // Check if we reached the destination
            if (current.station.equals(end)) {
                return reconstructRoute(current, parent, distance);
            }

            // Explore neighbors
            List<Connection> neighbors = network.getNeighbors(current.station);
            for (Connection connection : neighbors) {
                // Calculate cost to take this connection
                int travelCost = network.getTravelCost(connection, current.line);
                int newCost = current.cost + travelCost;

                // Create new state with the line we're taking
                State nextState = new State(connection.destination, connection.line, newCost);

                // If we found a better path to this state, update it
                if (!distance.containsKey(nextState) || newCost < distance.get(nextState)) {
                    distance.put(nextState, newCost);
                    parent.put(nextState, current);
                    pq.offer(nextState);
                }
            }
        }

        // No path found
        return null;
    }

    private Route reconstructRoute(State endState, Map<State, State> parent, Map<State, Integer> distance) {
        // Reconstruct path by following parent pointers
        List<String> stations = new ArrayList<>();
        List<State> statesPath = new ArrayList<>();
        State current = endState;

        while (current != null) {
            stations.add(0, current.station); // Add to front
            statesPath.add(0, current);
            current = parent.get(current);
        }

        // Count transfers (times the line changes)
        int transfers = 0;
        String currentLine = null;
        for (State state : statesPath) {
            if (state.line != null) {
                if (currentLine != null && !currentLine.equals(state.line)) {
                    transfers++;
                }
                currentLine = state.line;
            }
        }

        int totalTime = distance.get(endState);
        return new Route(stations, totalTime, transfers);
    }

    public Route findRouteWithMaxTransfers(String start, String end, int maxTransfers) {
        // Handle same station case
        if (start.equals(end)) {
            return new Route(Arrays.asList(start), 0, 0);
        }

        // Dijkstra's algorithm with (station, line, transferCount) state
        PriorityQueue<StateWithTransfers> pq = new PriorityQueue<>();
        Map<StateWithTransfers, Integer> distance = new HashMap<>();
        Map<StateWithTransfers, StateWithTransfers> parent = new HashMap<>();
        Set<StateWithTransfers> visited = new HashSet<>();

        // Initialize start state with no line (null) and 0 transfers
        StateWithTransfers startState = new StateWithTransfers(start, null, 0, 0);
        pq.offer(startState);
        distance.put(startState, 0);

        while (!pq.isEmpty()) {
            StateWithTransfers current = pq.poll();

            // Skip if already visited
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);

            // Check if we reached the destination
            if (current.station.equals(end)) {
                return reconstructRouteWithTransfers(current, parent, distance);
            }

            // Explore neighbors
            List<Connection> neighbors = network.getNeighbors(current.station);
            for (Connection connection : neighbors) {
                // Calculate transfers for this move
                int newTransfers = current.transfers;
                if (current.line != null && !current.line.equals(connection.line)) {
                    newTransfers++;
                }

                // Prune if exceeds max transfers
                if (newTransfers > maxTransfers) {
                    continue;
                }

                // Calculate cost to take this connection
                int travelCost = network.getTravelCost(connection, current.line);
                int newCost = current.cost + travelCost;

                // Create new state with the line we're taking
                StateWithTransfers nextState = new StateWithTransfers(
                    connection.destination,
                    connection.line,
                    newTransfers,
                    newCost
                );

                // If we found a better path to this state, update it
                if (!distance.containsKey(nextState) || newCost < distance.get(nextState)) {
                    distance.put(nextState, newCost);
                    parent.put(nextState, current);
                    pq.offer(nextState);
                }
            }
        }

        // No path found
        return null;
    }

    private Route reconstructRouteWithTransfers(StateWithTransfers endState, Map<StateWithTransfers, StateWithTransfers> parent, Map<StateWithTransfers, Integer> distance) {
        // Reconstruct path by following parent pointers
        List<String> stations = new ArrayList<>();
        StateWithTransfers current = endState;

        while (current != null) {
            stations.add(0, current.station); // Add to front
            current = parent.get(current);
        }

        int totalTime = distance.get(endState);
        return new Route(stations, totalTime, endState.transfers);
    }
}
