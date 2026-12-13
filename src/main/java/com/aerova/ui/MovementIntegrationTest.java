
package com.aerova.ui;

import com.aerova.model.Flight;
import com.aerova.service.FlightManager;
import com.aerova.taxiway.*;

public class MovementIntegrationTest {

    public static void main(String[] args) {

        try {
            // STEP 1: Retrieve actual flight from database
            FlightManager flightManager = new FlightManager();

            Flight flight = flightManager.getFlightById(1);

            if (flight == null) {
                System.out.println("Flight not found!");
                return;
            }

            System.out.println("Flight loaded: "
                    + flight.getFlightNumber());

            // STEP 2: Load taxiway network from database
            TaxiwayNetwork network = new TaxiwayNetwork();
            network.loadNetworkFromDatabase();

            // STEP 3: Create route finder
            RouteFinder routeFinder = new RouteFinder(network);

            // STEP 4: Create movement manager
            AircraftMovementManager movementManager =
                    new AircraftMovementManager(routeFinder);

            // STEP 5: Plan movement
            movementManager.planMovement(
                    flight,
                    "N001",
                    "N002"
            );

            System.out.println("\nMovement Status: "
                    + movementManager.getMovementStatus(
                    flight.getFlightId()));

            // STEP 6: Start movement
            movementManager.startMovement(flight.getFlightId());

            System.out.println("\nAircraft movement started!");

            // STEP 7: Move to next taxiway node
            TaxiwayNode currentNode =
                    movementManager.moveToNextNode(
                            flight.getFlightId());

            System.out.println("Current Node: " + currentNode);

            // STEP 8: Display final status
            System.out.println("Final Movement Status: "
                    + movementManager.getMovementStatus(
                    flight.getFlightId()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
