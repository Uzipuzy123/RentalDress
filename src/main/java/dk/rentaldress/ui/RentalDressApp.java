package dk.rentaldress.ui;

import dk.rentaldress.bll.BookingManager;
import dk.rentaldress.bll.CustomerManager;
import dk.rentaldress.bll.DressManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * The JavaFX application: builds the single main window.
 * <p>
 * The window is one {@link TabPane} with four tabs that mirror the prototype:
 * <ul>
 *   <li><b>Book a dress</b> - the four-step booking wizard,</li>
 *   <li><b>Returns</b> - register a returned dress,</li>
 *   <li><b>Customers</b> - list and create customers,</li>
 *   <li><b>Overview</b> - all dresses and bookings.</li>
 * </ul>
 * One instance of each BLL manager is created here and shared with every view,
 * so the whole UI talks to the same business layer.
 * <p>
 * Whenever the user switches tab, the newly shown view is refreshed so it
 * always reflects the latest data (for example, a dress booked in the wizard
 * immediately shows as RENTED on the Overview tab).
 */
public class RentalDressApp extends Application {

    private final CustomerManager customerManager = new CustomerManager();
    private final DressManager dressManager = new DressManager();
    private final BookingManager bookingManager = new BookingManager();

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setTop(buildHeader());

        // Build the four views (each knows how to refresh itself).
        BookingWizardView bookingView = new BookingWizardView(dressManager, customerManager, bookingManager);
        ReturnView returnView = new ReturnView(bookingManager);
        CustomerView customerView = new CustomerView(customerManager);
        OverviewView overviewView = new OverviewView(dressManager, bookingManager);

        Tab bookTab = new Tab("Book a dress", bookingView);
        Tab returnTab = new Tab("Returns", returnView);
        Tab customerTab = new Tab("Customers", customerView);
        Tab overviewTab = new Tab("Overview", overviewView);

        TabPane tabPane = new TabPane(bookTab, returnTab, customerTab, overviewTab);
        // Tabs cannot be closed by the user.
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Refresh whichever view becomes visible so its data is always current.
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == bookTab) {
                bookingView.refresh();
            } else if (newTab == returnTab) {
                returnView.refresh();
            } else if (newTab == customerTab) {
                customerView.refresh();
            } else if (newTab == overviewTab) {
                overviewView.refresh();
            }
        });

        root.setCenter(tabPane);

        Scene scene = new Scene(root, 980, 660);

        // Optional stylesheet. Loaded defensively so a missing file is harmless.
        var cssUrl = getClass().getResource("/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("RentalDress - dress rental system");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Load the first tab's data once the window is up.
        bookingView.refresh();
    }

    /** The blue title bar at the top, matching the "RentalDress" header in the prototype. */
    private Region buildHeader() {
        Label title = new Label("RentalDress");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label role = new Label("Shop assistant");
        role.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(title, spacer, role);
        header.setStyle("-fx-background-color: #1f3b8a; -fx-padding: 12 16 12 16;");
        return header;
    }
}
