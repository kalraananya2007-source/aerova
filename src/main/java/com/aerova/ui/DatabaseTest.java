
package com.aerova.ui;

import com.aerova.taxiway.*;

import java.util.List;

public class DatabaseTest {

    public static void main(String[] args) {

        try {

            // Load network from MySQL
            TaxiwayNetwork network = new TaxiwayNetwork();
            network.loadNetworkFromDatabase();

            // Initialize Dijkstra route finder
            RouteFinder routeFinder = new RouteFinder(network);

            // Find shortest route
            List<TaxiwayNode> route =
                    routeFinder.findShortestRoute("N001", "N002");

            System.out.println("\n--- DIJKSTRA ROUTE RESULT ---");

            if (route.isEmpty()) {
                System.out.println("No available route found.");
            } else {

                for (int i = 0; i < route.size(); i++) {
                    System.out.print(route.get(i).getNodeId());

                    if (i < route.size() - 1) {
                        System.out.print(" -> ");
                    }
                }

                double distance =
                        routeFinder.calculateRouteDistance(route);

                System.out.println("\nTotal Distance: " + distance + " metres");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
