package com.aerova.ui;

/** Application entry point. Authentication is required before admin modules open. */
public class AerovaApplication {
    public static void main(String[] args) {
        new AdminDashboard().start();
    }
}