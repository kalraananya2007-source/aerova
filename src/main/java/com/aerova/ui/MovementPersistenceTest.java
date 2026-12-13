
package com.aerova.ui;

import com.aerova.dao.FlightRepository;
import com.aerova.model.Flight;
import com.aerova.service.FlightManager;
import com.aerova.taxiway.*;

public class MovementPersistenceTest {

    public static void main(String[] args) throws Exception {

        // Load an existing flight from MySQL
        FlightManager flightManager = new FlightManager();
        Flight flight = flightManager.getFlightById(1);

        if (flight == null) {
            System.out.println("Flight not found!");
            return;
        }

        System.out.println("Flight loaded: " + flight.getFlightNumber());

        // Load taxiway network from MySQL
        TaxiwayNetwork network = new TaxiwayNetwork();
        network.loadNetworkFromDatabase();

        // Find shortest route
        RouteFinder routeFinder = new RouteFinder(network);

        // Create movement manager
        AircraftMovementManager manager =
                new AircraftMovementManager(routeFinder);

        // Plan and execute movement
        manager.planMovement(flight, "N001", "N002");

        System.out.println("Status: " +
                manager.getMovementStatus(flight.getFlightId()));

        manager.startMovement(flight.getFlightId());

        manager.moveToNextNode(flight.getFlightId());

        System.out.println("Current Node: " +
                manager.getCurrentNode(flight.getFlightId()));

        System.out.println("Final Status: " +
                manager.getMovementStatus(flight.getFlightId()));
    }
}
