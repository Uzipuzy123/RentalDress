package dk.rentaldress.ui;

import dk.rentaldress.be.Booking;
import dk.rentaldress.be.Dress;
import dk.rentaldress.be.DressStatus;
import dk.rentaldress.bll.BookingManager;
import dk.rentaldress.bll.DressManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

/**
 * The "Overview" tab: a read-only look at the whole shop. It shows every dress
 * with its current status and every booking. From here a dress that is in
 * CLEANING can be marked as cleaned, which sets it back to AVAILABLE and closes
 * the lifecycle Available -&gt; Rented -&gt; Cleaning -&gt; Available.
 */
public class OverviewView extends VBox {

    private final DressManager dressManager;
    private final BookingManager bookingManager;

    private final ObservableList<Dress> dresses = FXCollections.observableArrayList();
    private final TableView<Dress> dressTable = new TableView<>(dresses);

    private final ObservableList<Booking> bookings = FXCollections.observableArrayList();
    private final TableView<Booking> bookingTable = new TableView<>(bookings);

    public OverviewView(DressManager dressManager, BookingManager bookingManager) {
        this.dressManager = dressManager;
        this.bookingManager = bookingManager;

        setSpacing(12);
        setPadding(new Insets(16));

        getChildren().add(buildDressSection());
        getChildren().add(buildBookingSection());
    }

    private VBox buildDressSection() {
        Label heading = new Label("All dresses");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TableColumn<Dress, String> barcodeCol = new TableColumn<>("Barcode");
        barcodeCol.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getBarcode()));
        barcodeCol.setPrefWidth(110);

        TableColumn<Dress, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTypeName()));
        typeCol.setPrefWidth(180);

        TableColumn<Dress, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getSize())));
        sizeCol.setPrefWidth(60);

        TableColumn<Dress, String> colorCol = new TableColumn<>("Colour");
        colorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getColor()));
        colorCol.setPrefWidth(100);

        TableColumn<Dress, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        statusCol.setPrefWidth(110);

        TableColumn<Dress, String> rentedCol = new TableColumn<>("Rentals");
        rentedCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTimesRented() + "/" + c.getValue().getMaxRentals()));
        rentedCol.setPrefWidth(90);

        dressTable.getColumns().add(barcodeCol);
        dressTable.getColumns().add(typeCol);
        dressTable.getColumns().add(sizeCol);
        dressTable.getColumns().add(colorCol);
        dressTable.getColumns().add(statusCol);
        dressTable.getColumns().add(rentedCol);
        dressTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        dressTable.setPlaceholder(new Label("No dresses to show."));
        dressTable.setPrefHeight(240);

        Button cleanButton = new Button("Mark selected dress as cleaned (Available)");
        cleanButton.setOnAction(e -> doCompleteCleaning());

        Label hint = new Label("Only a dress that is currently in \"Cleaning\" can be set back to Available.");

        HBox actions = new HBox(8, cleanButton, hint);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(8, heading, dressTable, actions);
        VBox.setVgrow(dressTable, Priority.ALWAYS);
        return box;
    }

    private VBox buildBookingSection() {
        Label heading = new Label("All bookings");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking");
        idCol.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getBookingId()));
        idCol.setPrefWidth(80);

        TableColumn<Booking, String> dressCol = new TableColumn<>("Dress");
        dressCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDressLabel()));
        dressCol.setPrefWidth(260);

        TableColumn<Booking, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        customerCol.setPrefWidth(160);

        TableColumn<Booking, String> periodCol = new TableColumn<>("Period");
        periodCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStartDate() + " -> " + c.getValue().getEndDate()));
        periodCol.setPrefWidth(190);

        TableColumn<Booking, String> totalCol = new TableColumn<>("Total incl. deposit");
        totalCol.setCellValueFactory(c -> new SimpleStringProperty(
                UiHelpers.money(c.getValue().getTotalIncludingDeposit())));
        totalCol.setPrefWidth(140);

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        statusCol.setPrefWidth(100);

        bookingTable.getColumns().add(idCol);
        bookingTable.getColumns().add(dressCol);
        bookingTable.getColumns().add(customerCol);
        bookingTable.getColumns().add(periodCol);
        bookingTable.getColumns().add(totalCol);
        bookingTable.getColumns().add(statusCol);
        bookingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        bookingTable.setPlaceholder(new Label("No bookings to show."));
        bookingTable.setPrefHeight(220);

        VBox box = new VBox(8, heading, bookingTable);
        VBox.setVgrow(bookingTable, Priority.ALWAYS);
        return box;
    }

    private void doCompleteCleaning() {
        Dress selected = dressTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelpers.showWarning("No dress selected", "Please select a dress from the list first.");
            return;
        }
        if (selected.getStatus() != DressStatus.CLEANING) {
            UiHelpers.showWarning("Cannot change status",
                    "Only a dress that is currently being cleaned can be set to Available.");
            return;
        }
        try {
            dressManager.completeCleaning(selected.getDressId());
            refresh();
            UiHelpers.showInfo("Dress available",
                    "Dress #" + selected.getBarcode() + " is now available for rent again.");
        } catch (SQLException ex) {
            UiHelpers.showError("Could not update the dress. Please check db.properties / SQL Server.", ex);
        }
    }

    /** Reloads both tables. Called when the tab is shown. */
    public void refresh() {
        try {
            dresses.setAll(dressManager.getAllDresses());
        } catch (SQLException ex) {
            dresses.clear();
            UiHelpers.showError("Could not load dresses. Please check db.properties / SQL Server.", ex);
        }
        try {
            bookings.setAll(bookingManager.getAllBookings());
        } catch (SQLException ex) {
            bookings.clear();
            UiHelpers.showError("Could not load bookings. Please check db.properties / SQL Server.", ex);
        }
    }
}
