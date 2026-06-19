package dk.rentaldress.ui;

import dk.rentaldress.be.Booking;
import dk.rentaldress.bll.BookingManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

/**
 * The "Returns" tab: lists the bookings that are still active and lets the
 * assistant register that a dress has been brought back. Registering a return
 * sets the booking to RETURNED and the dress to CLEANING (done in a single
 * transaction in the database).
 */
public class ReturnView extends BorderPane {

    private final BookingManager bookingManager;

    private final ObservableList<Booking> activeBookings = FXCollections.observableArrayList();
    private final TableView<Booking> table = new TableView<>(activeBookings);

    public ReturnView(BookingManager bookingManager) {
        this.bookingManager = bookingManager;

        setPadding(new Insets(16));
        setTop(buildHeading());
        setCenter(buildTable());
        setBottom(buildActions());
    }

    private VBox buildHeading() {
        Label heading = new Label("Active rentals");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        Label hint = new Label("Select a rental and click \"Register return\" to bring the dress back.");
        VBox box = new VBox(4, heading, hint);
        box.setPadding(new Insets(0, 0, 12, 0));
        return box;
    }

    private TableView<Booking> buildTable() {
        TableColumn<Booking, String> idCol = new TableColumn<>("Booking");
        idCol.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getBookingId()));
        idCol.setPrefWidth(80);

        TableColumn<Booking, String> dressCol = new TableColumn<>("Dress");
        dressCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDressLabel()));
        dressCol.setPrefWidth(280);

        TableColumn<Booking, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDressSize())));
        sizeCol.setPrefWidth(60);

        TableColumn<Booking, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCustomerName() + " (" + c.getValue().getCustomerPhone() + ")"));
        customerCol.setPrefWidth(220);

        TableColumn<Booking, String> periodCol = new TableColumn<>("Period");
        periodCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStartDate() + "  ->  " + c.getValue().getEndDate()));
        periodCol.setPrefWidth(200);

        table.getColumns().add(idCol);
        table.getColumns().add(dressCol);
        table.getColumns().add(sizeCol);
        table.getColumns().add(customerCol);
        table.getColumns().add(periodCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("There are no active rentals."));
        return table;
    }

    private HBox buildActions() {
        Button returnButton = new Button("Register return");
        returnButton.setOnAction(e -> doReturn());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());

        HBox box = new HBox(8, returnButton, refreshButton);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(12, 0, 0, 0));
        return box;
    }

    private void doReturn() {
        Booking selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelpers.showWarning("No rental selected", "Please select a rental from the list first.");
            return;
        }
        try {
            bookingManager.registerReturn(selected.getBookingId());
            refresh();
            UiHelpers.showInfo("Return registered",
                    "Booking #" + selected.getBookingId() + " was returned. The dress is now in cleaning.");
        } catch (IllegalArgumentException ex) {
            UiHelpers.showWarning("Cannot register return", ex.getMessage());
        } catch (SQLException ex) {
            UiHelpers.showError("Could not register the return. Please check db.properties / SQL Server.", ex);
        }
    }

    /** Reloads the active bookings. Called when the tab is shown. */
    public void refresh() {
        try {
            activeBookings.setAll(bookingManager.getActiveBookings());
        } catch (SQLException ex) {
            activeBookings.clear();
            UiHelpers.showError("Could not load active rentals. Please check db.properties / SQL Server.", ex);
        }
    }
}
