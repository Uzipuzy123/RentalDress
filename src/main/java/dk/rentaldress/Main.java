package dk.rentaldress;

import dk.rentaldress.ui.RentalDressApp;
import javafx.application.Application;

/**
 * Program entry point.
 */
public class Main {

    public static void main(String[] args) {
        // Hand control to JavaFX, telling it which Application class to start.
        Application.launch(RentalDressApp.class, args);
    }
}
