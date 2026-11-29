/*
Route Planner — Hello Interview
https://www.hellointerview.com/learn/ai-coding/problem-breakdowns/route-planner

Find the fastest transit route including a five-minute penalty for changing
lines, optionally subject to a maximum transfer count. Respect one-way edges.
*/

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class Connection {
    public final String destination;
    public final int travelTime;
    public final String line;
    public final boolean oneWay;

    public Connection(String destination, int travelTime, String line, boolean oneWay) {
        this.destination = destination;
        this.travelTime = travelTime;
        this.line = line;
        this.oneWay = oneWay;
    }
}

public class Network {
    public static final int TRANSFER_PENALTY = 5;

    private Map<String, List<Connection>> stations = new HashMap<>();

    public void addStation(String name) {
        if (!stations.containsKey(name)) {
            stations.put(name, new ArrayList<>());
        }
    }

    public void addConnection(String fromStation, String toStation, int travelTime, String line) {
        addConnection(fromStation, toStation, travelTime, line, false);
    }

    public void addConnection(String fromStation, String toStation, int travelTime, String line, boolean oneWay) {
        addStation(fromStation);
        addStation(toStation);

        stations.get(fromStation).add(new Connection(toStation, travelTime, line, oneWay));
        if (!oneWay) {
            stations.get(toStation).add(new Connection(fromStation, travelTime, line, oneWay));
        }
    }

    public int getTravelCost(Connection connection, String currentLine) {
        int baseCost = connection.travelTime;
        if (currentLine != null && !connection.line.equals(currentLine)) {
            baseCost += TRANSFER_PENALTY;
        }
        return baseCost;
    }

    public List<Connection> getNeighbors(String station) {
        return stations.getOrDefault(station, new ArrayList<>());
    }

    public Set<String> getAllStations() {
        return new HashSet<>(stations.keySet());
    }

    public boolean hasStation(String name) {
        return stations.containsKey(name);
    }
}
