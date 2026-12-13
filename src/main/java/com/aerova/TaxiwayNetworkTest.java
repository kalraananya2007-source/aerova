
package com.aerova;

import com.aerova.taxiway.*;
import java.util.List;

public class TaxiwayNetworkTest {

    public static void main(String[] args) {

        TaxiwayNetwork network = new TaxiwayNetwork();

        // Create nodes
        TaxiwayNode n1 = new TaxiwayNode("N1", "Runway Entrance");
        TaxiwayNode n2 = new TaxiwayNode("N2", "Junction A");
        TaxiwayNode n3 = new TaxiwayNode("N3", "Junction B");
        TaxiwayNode n4 = new TaxiwayNode("N4", "Gate 1");

        // Add nodes
        network.addNode(n1);
        network.addNode(n2);
        network.addNode(n3);
        network.addNode(n4);

        // Add segments
        TaxiwaySegment t1 =
                new TaxiwaySegment("T1", n1, n2, 200);

        TaxiwaySegment t2 =
                new TaxiwaySegment("T2", n2, n3, 150);

        TaxiwaySegment t3 =
                new TaxiwaySegment("T3", n3, n4, 300);

        TaxiwaySegment t4 =
                new TaxiwaySegment("T4", n1, n4, 500);

        network.addSegment(t1);
        network.addSegment(t2);
        network.addSegment(t3);
        network.addSegment(t4);

        RouteFinder finder = new RouteFinder(network);

        // Test 1: Normal shortest route
        System.out.println("TEST 1: Normal Route");

        List<TaxiwayNode> route =
                finder.findShortestRoute("N1", "N4");

        for (TaxiwayNode node : route) {
            System.out.print(node.getNodeId() + " ");
        }

        System.out.println("\nDistance: "
                + finder.calculateRouteDistance(route) + " metres");

        // Test 2: Block direct taxiway
        System.out.println("\nTEST 2: Blocked Taxiway");

        t4.setAvailable(false);

        route = finder.findShortestRoute("N1", "N4");

        for (TaxiwayNode node : route) {
            System.out.print(node.getNodeId() + " ");
        }

        System.out.println("\nDistance: "
                + finder.calculateRouteDistance(route) + " metres");
    }
}
