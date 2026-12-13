
package com.aerova;

import com.aerova.model.*;
import com.aerova.taxiway.*;

import java.time.LocalDateTime;

public class AircraftMovementTest {

    public static void main(String[] args) {

        // 1. Create taxiway network
        TaxiwayNetwork network = new TaxiwayNetwork();

        TaxiwayNode n1 = new TaxiwayNode("N1", "Runway Entrance");
        TaxiwayNode n2 = new TaxiwayNode("N2", "Junction A");
        TaxiwayNode n3 = new TaxiwayNode("N3", "Gate 1");

        network.addNode(n1);
        network.addNode(n2);
        network.addNode(n3);

        network.addSegment(
                new TaxiwaySegment("T1", n1, n2, 200));

        network.addSegment(
                new TaxiwaySegment("T2", n2, n3, 300));

        // 2. Create route finder
        RouteFinder routeFinder = new RouteFinder(network);

        // 3. Create movement manager
        AircraftMovementManager manager =
                new AircraftMovementManager(routeFinder);

        // 4. Create aircraft
        Aircraft aircraft = new Aircraft(
                "IND-101",
                "Airbus A320",
                AircraftSize.MEDIUM
        );

        // 5. Create flight
        Flight flight = new Flight(
                "AI101",
                aircraft,
                FlightType.DEPARTURE,
                LocalDateTime.now(),
                false
        );

        flight.setFlightId(101);

        // 6. Plan movement
        manager.planMovement(flight, "N1", "N3");

        System.out.println("Initial Status: "
                + manager.getMovementStatus(101));

        // 7. Start movement
        manager.startMovement(101);

        // 8. Move through taxiway nodes
        while (manager.getMovementStatus(101)
                == MovementStatus.MOVING) {

            TaxiwayNode current =
                    manager.moveToNextNode(101);

            System.out.println("Current Position: " + current);
        }

        // 9. Final status
        System.out.println("\nFinal Status: "
                + manager.getMovementStatus(101));

        System.out.println("Final Location: "
                + manager.getCurrentNode(101));
    }
}
