package dk.rentaldress.ui;

import dk.rentaldress.be.Customer;
import dk.rentaldress.be.Dress;
import dk.rentaldress.be.DressType;
import dk.rentaldress.bll.BookingManager;
import dk.rentaldress.bll.CustomerManager;
import dk.rentaldress.bll.DressManager;
import dk.rentaldress.bll.RentalPeriodCalculator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * The "Book a dress" tab: a four-step wizard that mirrors the prototype.
 * <pre>
 *   1. Search available dresses (filter by type / size / colour)
 *   2. Select one of the dresses that were found
 *   3. Choose an existing customer and the rental period (Thursday -> Monday)
 *   4. Confirm the booking and record whether the deposit was paid
 * </pre>
 * The wizard keeps its own state (the chosen dress, customer, dates) in fields
 * and swaps the centre content between the four steps.
 */
public class BookingWizardView extends BorderPane {

    private static final String ALL_TYPES = "All types";
    private static final String ALL_SIZES = "All sizes";
    private static final String ALL_COLORS = "All colours";

    private final DressManager dressManager;
    private final CustomerManager customerManager;
    private final BookingManager bookingManager;

    // ----- wizard state -----
    private Dress selectedDress;
    private Customer selectedCustomer;

    // ----- step indicator -----
    private final Label[] stepLabels = {
            new Label("1. Search"), new Label("2. Select"),
            new Label("3. Customer & period"), new Label("4. Confirm")
    };

    // ----- step 1 controls -----
    private final ComboBox<String> typeFilter = new ComboBox<>();
    private final ComboBox<String> sizeFilter = new ComboBox<>();
    private final ComboBox<String> colorFilter = new ComboBox<>();

    // ----- step 2 controls -----
    private final ObservableList<Dress> foundDresses = FXCollections.observableArrayList();
    private final ListView<Dress> dressList = new ListView<>(foundDresses);
    private final Label foundCountLabel = new Label();

    // ----- step 3 controls -----
    private final TextField customerSearchField = new TextField();
    private final ObservableList<Customer> foundCustomers = FXCollections.observableArrayList();
    private final ListView<Customer> customerList = new ListView<>(foundCustomers);
    private final DatePicker startDatePicker = new DatePicker();
    private final Spinner<Integer> periodsSpinner = new Spinner<>(1, 12, 1);
    private final Label endDateLabel = new Label("-");

    // ----- step 4 controls -----
    private final VBox summaryBox = new VBox(6);
    private final ComboBox<String> depositPaidBox = new ComboBox<>();

    public BookingWizardView(DressManager dressManager,
                             CustomerManager customerManager,
                             BookingManager bookingManager) {
        this.dressManager = dressManager;
        this.customerManager = customerManager;
        this.bookingManager = bookingManager;

        setPadding(new Insets(16));
        setTop(buildStepIndicator());

        configureControls();
        showStep(1);
    }

    // ------------------------------------------------------------------
    // Step indicator
    // ------------------------------------------------------------------
    private HBox buildStepIndicator() {
        HBox box = new HBox(16);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 0, 14, 0));
        for (Label l : stepLabels) {
            box.getChildren().add(l);
        }
        return box;
    }

    private void highlightStep(int step) {
        for (int i = 0; i < stepLabels.length; i++) {
            if (i == step - 1) {
                stepLabels[i].setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3b8a;");
            } else {
                stepLabels[i].setStyle("-fx-text-fill: #999999;");
            }
        }
    }

    private void configureControls() {
        // ListView cells show a readable label for each dress / customer.
        dressList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Dress dress, boolean empty) {
                super.updateItem(dress, empty);
                if (empty || dress == null) {
                    setText(null);
                } else {
                    setText(dress.getDisplayLabel()
                            + "   [" + dress.getStatus().getDisplayName() + "]   "
                            + dress.getRentalCountText());
                }
            }
        });

        customerList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? null : customer.toString());
            }
        });

        // Start date: only Thursdays in the future can be picked.
        startDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                boolean notThursday = date != null && date.getDayOfWeek() != DayOfWeek.THURSDAY;
                boolean inPast = date != null && date.isBefore(LocalDate.now());
                setDisable(empty || notThursday || inPast);
            }
        });
        startDatePicker.setPromptText("Pick a Thursday");

        // Recompute the end date whenever the start date or period count changes.
        startDatePicker.valueProperty().addListener((o, a, b) -> recomputeEndDate());
        periodsSpinner.valueProperty().addListener((o, a, b) -> recomputeEndDate());
        periodsSpinner.setEditable(false);

        depositPaidBox.setItems(FXCollections.observableArrayList("Yes - paid", "No - not yet"));
        depositPaidBox.getSelectionModel().select("Yes - paid");
    }

    // ------------------------------------------------------------------
    // Step 1 - search filters
    // ------------------------------------------------------------------
    private VBox buildStep1() {
        Label heading = new Label("Search available dresses");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.add(new Label("Design / type"), 0, 0);
        grid.add(typeFilter, 0, 1);
        grid.add(new Label("Size"), 1, 0);
        grid.add(sizeFilter, 1, 1);
        grid.add(new Label("Colour"), 0, 2);
        grid.add(colorFilter, 0, 3);

        typeFilter.setPrefWidth(260);
        sizeFilter.setPrefWidth(160);
        colorFilter.setPrefWidth(260);

        Button searchButton = new Button("Search available dresses");
        searchButton.setDefaultButton(true);
        searchButton.setOnAction(e -> doSearchDresses());

        Label note = new Label("The system only searches the shop's own dresses with status \"Available\".");
        note.setStyle("-fx-text-fill: #666666;");

        VBox box = new VBox(14, heading, grid, searchButton, note);
        return box;
    }

    private void doSearchDresses() {
        try {
            String type = valueOrNull(typeFilter.getValue(), ALL_TYPES);
            String colorVal = valueOrNull(colorFilter.getValue(), ALL_COLORS);
            Integer sizeVal = null;
            String sizeSel = sizeFilter.getValue();
            if (sizeSel != null && !sizeSel.equals(ALL_SIZES)) {
                sizeVal = Integer.valueOf(sizeSel);
            }

            List<Dress> results = dressManager.searchAvailableDresses(type, sizeVal, colorVal);
            foundDresses.setAll(results);
            foundCountLabel.setText(results.size() + " available dress(es) found.");
            showStep(2);
        } catch (SQLException ex) {
            UiHelpers.showError("Could not search dresses. Please check db.properties / SQL Server.", ex);
        }
    }

    // ------------------------------------------------------------------
    // Step 2 - choose a dress
    // ------------------------------------------------------------------
    private VBox buildStep2() {
        Label heading = new Label("Select a dress");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        dressList.setPrefHeight(320);
        dressList.setPlaceholder(new Label("No available dresses matched your search."));

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showStep(1));

        Button selectButton = new Button("Select dress ->");
        selectButton.setOnAction(e -> doSelectDress());

        Label note = new Label("Dresses with status \"Cleaning\" or \"Scrapped\" cannot be selected.");
        note.setStyle("-fx-text-fill: #666666;");

        HBox buttons = new HBox(8, backButton, selectButton);
        VBox box = new VBox(12, heading, foundCountLabel, dressList, buttons, note);
        VBox.setVgrow(dressList, Priority.ALWAYS);
        return box;
    }

    private void doSelectDress() {
        Dress chosen = dressList.getSelectionModel().getSelectedItem();
        if (chosen == null) {
            UiHelpers.showWarning("No dress selected", "Please select a dress from the list.");
            return;
        }
        if (!chosen.isBookable()) {
            UiHelpers.showWarning("Dress not available",
                    "This dress cannot be selected because its status is "
                            + chosen.getStatus().getDisplayName() + ".");
            return;
        }
        selectedDress = chosen;
        showStep(3);
    }

    // ------------------------------------------------------------------
    // Step 3 - customer and period
    // ------------------------------------------------------------------
    private VBox buildStep3() {
        Label heading = new Label("Customer and rental period");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        customerSearchField.setPromptText("Search customer by name or phone");
        customerSearchField.setPrefWidth(280);
        customerSearchField.setOnAction(e -> doSearchCustomers());

        Button searchCustomerButton = new Button("Search");
        searchCustomerButton.setOnAction(e -> doSearchCustomers());

        HBox customerSearchBar = new HBox(8, customerSearchField, searchCustomerButton);
        customerSearchBar.setAlignment(Pos.CENTER_LEFT);

        customerList.setPrefHeight(150);
        customerList.setPlaceholder(new Label("Search to find an existing customer."));

        Label periodHeading = new Label("Rental period (Thursday -> Monday)");
        periodHeading.setStyle("-fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.add(new Label("Start date (Thursday)"), 0, 0);
        grid.add(startDatePicker, 0, 1);
        grid.add(new Label("Number of periods"), 1, 0);
        grid.add(periodsSpinner, 1, 1);
        grid.add(new Label("End date (Monday)"), 2, 0);
        grid.add(endDateLabel, 2, 1);

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showStep(2));

        Button continueButton = new Button("Continue to payment ->");
        continueButton.setOnAction(e -> doContinueToPayment());

        HBox buttons = new HBox(8, backButton, continueButton);

        Label note = new Label("The customer must already exist (create them on the \"Customers\" tab first).");
        note.setStyle("-fx-text-fill: #666666;");

        VBox box = new VBox(12,
                heading,
                new Label("Search customer (name or phone)"),
                customerSearchBar,
                customerList,
                periodHeading,
                grid,
                buttons,
                note);
        return box;
    }

    private void doSearchCustomers() {
        try {
            foundCustomers.setAll(customerManager.searchCustomers(customerSearchField.getText()));
            if (foundCustomers.isEmpty()) {
                UiHelpers.showInfo("No customer found",
                        "No customer matched. Create the customer on the \"Customers\" tab, then search again.");
            }
        } catch (SQLException ex) {
            UiHelpers.showError("Could not search customers. Please check db.properties / SQL Server.", ex);
        }
    }

    private void recomputeEndDate() {
        LocalDate start = startDatePicker.getValue();
        Integer periods = periodsSpinner.getValue();
        if (start != null && periods != null && RentalPeriodCalculator.isValidStartDate(start)) {
            LocalDate end = RentalPeriodCalculator.calculateEndDate(start, periods);
            endDateLabel.setText(end.toString() + " (Monday)");
        } else {
            endDateLabel.setText("-");
        }
    }

    private void doContinueToPayment() {
        Customer chosen = customerList.getSelectionModel().getSelectedItem();
        if (chosen == null) {
            UiHelpers.showWarning("No customer selected",
                    "Please search for and select an existing customer.");
            return;
        }
        LocalDate start = startDatePicker.getValue();
        if (start == null || !RentalPeriodCalculator.isValidStartDate(start)) {
            UiHelpers.showWarning("Invalid start date", "Please pick a Thursday as the start date.");
            return;
        }
        selectedCustomer = chosen;
        showStep(4);
    }

    // ------------------------------------------------------------------
    // Step 4 - confirm
    // ------------------------------------------------------------------
    private VBox buildStep4() {
        Label heading = new Label("Confirm booking and deposit");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Button backButton = new Button("<- Back");
        backButton.setOnAction(e -> showStep(3));

        Button confirmButton = new Button("Confirm booking");
        confirmButton.setDefaultButton(true);
        confirmButton.setOnAction(e -> doConfirmBooking());

        HBox buttons = new HBox(8, backButton, confirmButton);

        VBox box = new VBox(14,
                heading,
                summaryBox,
                new Label("Deposit paid?"),
                depositPaidBox,
                buttons);
        return box;
    }

    /** Fills the summary box from the current wizard state (called on entering step 4). */
    private void buildSummary() {
        summaryBox.getChildren().clear();

        LocalDate start = startDatePicker.getValue();
        int periods = periodsSpinner.getValue();
        LocalDate end = RentalPeriodCalculator.calculateEndDate(start, periods);

        java.math.BigDecimal rentalSubtotal = selectedDress.getRentalPrice()
                .multiply(java.math.BigDecimal.valueOf(periods));
        java.math.BigDecimal total = rentalSubtotal
                .add(selectedDress.getCleaningFee())
                .add(selectedDress.getDeposit());

        summaryBox.getChildren().addAll(
                row("Dress", selectedDress.getDisplayLabel()),
                row("Customer", selectedCustomer.getName() + " (" + selectedCustomer.getCustomerReference() + ")"),
                row("Period", start + " -> " + end + "  (" + periods + " period(s))"),
                separator(),
                row("Rental price (" + periods + " x " + UiHelpers.money(selectedDress.getRentalPrice()) + ")",
                        UiHelpers.money(rentalSubtotal)),
                row("Cleaning", UiHelpers.money(selectedDress.getCleaningFee())),
                row("Deposit", UiHelpers.money(selectedDress.getDeposit())),
                boldRow("Total incl. deposit", UiHelpers.money(total))
        );
    }

    private void doConfirmBooking() {
        try {
            boolean depositPaid = "Yes - paid".equals(depositPaidBox.getValue());
            bookingManager.createBooking(
                    selectedDress,
                    selectedCustomer.getCustomerId(),
                    startDatePicker.getValue(),
                    periodsSpinner.getValue(),
                    depositPaid);

            UiHelpers.showInfo("Booking confirmed",
                    "The dress " + selectedDress.getDisplayLabel()
                            + " is now rented to " + selectedCustomer.getName() + ".");

            resetWizard();
        } catch (IllegalArgumentException ex) {
            UiHelpers.showWarning("Cannot create booking", ex.getMessage());
        } catch (SQLException ex) {
            UiHelpers.showError("Could not create the booking. Please check db.properties / SQL Server.", ex);
        }
    }

    // ------------------------------------------------------------------
    // Navigation / helpers
    // ------------------------------------------------------------------
    private void showStep(int step) {
        highlightStep(step);
        switch (step) {
            case 1:
                setCenter(buildStep1());
                break;
            case 2:
                setCenter(buildStep2());
                break;
            case 3:
                recomputeEndDate();
                setCenter(buildStep3());
                break;
            case 4:
                buildSummary();
                setCenter(buildStep4());
                break;
            default:
                setCenter(buildStep1());
        }
    }

    private void resetWizard() {
        selectedDress = null;
        selectedCustomer = null;
        foundDresses.clear();
        foundCustomers.clear();
        customerSearchField.clear();
        startDatePicker.setValue(null);
        periodsSpinner.getValueFactory().setValue(1);
        endDateLabel.setText("-");
        showStep(1);
    }

    private HBox row(String label, String value) {
        Label l = new Label(label);
        l.setPrefWidth(360);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox r = new HBox(l, spacer, new Label(value));
        return r;
    }

    private HBox boldRow(String label, String value) {
        HBox r = row(label, value);
        r.getChildren().forEach(n -> {
            if (n instanceof Label) {
                ((Label) n).setStyle("-fx-font-weight: bold;");
            }
        });
        return r;
    }

    private Region separator() {
        Region sep = new Region();
        sep.setStyle("-fx-border-color: #dddddd; -fx-border-width: 0 0 1 0;");
        sep.setMinHeight(1);
        return sep;
    }

    private String valueOrNull(String value, String sentinel) {
        if (value == null || value.equals(sentinel) || value.isBlank()) {
            return null;
        }
        return value;
    }

    /**
     * Reloads the filter option lists from the database and resets the wizard
     * to step 1. Called whenever the tab is shown.
     */
    public void refresh() {
        try {
            // Type filter from the dress types.
            List<DressType> types = dressManager.getDressTypes();
            ObservableList<String> typeNames = FXCollections.observableArrayList();
            typeNames.add(ALL_TYPES);
            for (DressType t : types) {
                typeNames.add(t.getTypeName());
            }
            typeFilter.setItems(typeNames);
            typeFilter.getSelectionModel().select(ALL_TYPES);

            // Size and colour filters from the distinct values across all dresses.
            List<Dress> allDresses = dressManager.getAllDresses();
            Set<Integer> sizes = new TreeSet<>();
            Set<String> colors = new LinkedHashSet<>();
            for (Dress d : allDresses) {
                sizes.add(d.getSize());
                colors.add(d.getColor());
            }

            ObservableList<String> sizeItems = FXCollections.observableArrayList();
            sizeItems.add(ALL_SIZES);
            for (Integer s : sizes) {
                sizeItems.add(String.valueOf(s));
            }
            sizeFilter.setItems(sizeItems);
            sizeFilter.getSelectionModel().select(ALL_SIZES);

            ObservableList<String> colorItems = FXCollections.observableArrayList();
            colorItems.add(ALL_COLORS);
            colorItems.addAll(colors);
            colorFilter.setItems(colorItems);
            colorFilter.getSelectionModel().select(ALL_COLORS);
        } catch (SQLException ex) {
            UiHelpers.showError("Could not load dress filters. Please check db.properties / SQL Server.", ex);
        }
        resetWizard();
    }
}
