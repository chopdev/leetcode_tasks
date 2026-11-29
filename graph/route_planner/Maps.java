/*
Route Planner — Hello Interview
https://www.hellointerview.com/learn/ai-coding/problem-breakdowns/route-planner

Find the fastest transit route including a five-minute penalty for changing
lines, optionally subject to a maximum transfer count. Respect one-way edges.
*/

/**
 * Provides sample transit maps for testing and benchmarking.
 * getTestMap() is useful when developing your Planner.
 * getStandardMap() adds one-way connections for more advanced tests.
 * getLargeMap() generates a grid network for performance testing.
 */



public class Maps {
    private static final String[] LINES = {"Red", "Blue", "Green", "Yellow", "Orange", "Purple"};

    public static Network getTestMap() {
        Network net = new Network();
        net.addConnection("Central", "Park", 4, "Green");
        net.addConnection("Park", "Airport", 6, "Green");
        net.addConnection("Central", "Mall", 2, "Blue");
        net.addConnection("Mall", "Stadium", 3, "Blue");
        net.addConnection("Stadium", "Airport", 2, "Blue");
        net.addConnection("Central", "Harbor", 5, "Red");
        net.addConnection("Harbor", "Airport", 3, "Red");
        return net;
    }

    public static Network getStandardMap() {
        Network net = new Network();
        net.addConnection("Downtown", "Midtown", 3, "Express");
        net.addConnection("Midtown", "Uptown", 4, "Express");
        net.addConnection("Downtown", "Eastside", 2, "Crosstown");
        net.addConnection("Eastside", "Midtown", 5, "Crosstown");
        net.addConnection("Midtown", "Westside", 2, "Crosstown");
        net.addConnection("Westside", "Uptown", 3, "Crosstown");
        net.addConnection("Downtown", "Station", 1, "Shuttle");
        net.addConnection("Station", "Eastside", 1, "Shuttle");

        net.addConnection("Uptown", "Downtown", 6, "Loop", true);
        net.addConnection("Eastside", "Westside", 7, "Bypass", true);

        return net;
    }

    public static Network getLineCouplingMap() {
        Network net = new Network();
        net.addConnection("Start", "A", 1, "Red");
        net.addConnection("A", "B", 1, "Red");
        net.addConnection("Start", "B", 3, "Blue");
        net.addConnection("B", "End", 1, "Blue");
        return net;
    }

    public static Network getTransferTrapMap() {
        Network net = new Network();
        net.addConnection("Start", "A", 1, "Red");
        net.addConnection("A", "B", 1, "Blue");
        net.addConnection("Start", "B", 8, "Blue");
        net.addConnection("B", "End", 1, "Yellow");
        return net;
    }

    public static Network getLargeMap(int rows, int cols, int seed) {
        Network net = new Network();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                String station = "S_" + r + "_" + c;
                net.addStation(station);
            }
        }

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                String here = "S_" + r + "_" + c;
                int mix = (r * 7 + c * 13 + seed * 31) % 97;

                if (c + 1 < cols) {
                    String right = "S_" + r + "_" + (c + 1);
                    String line = LINES[(r + seed) % LINES.length];
                    int time = 1 + mix % 9;
                    net.addConnection(here, right, time, line);
                }

                if (r + 1 < rows) {
                    String down = "S_" + (r + 1) + "_" + c;
                    String line = LINES[(c + seed) % LINES.length];
                    int time = 1 + (mix * 3) % 9;
                    net.addConnection(here, down, time, line);
                }
            }
        }

        return net;
    }
}
