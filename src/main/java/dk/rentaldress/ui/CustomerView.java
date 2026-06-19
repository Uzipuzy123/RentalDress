package dk.rentaldress.ui;

import dk.rentaldress.be.Customer;
import dk.rentaldress.bll.CustomerManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/**
 * The "Customers" tab: search the customer list and create new customers.
 * This is the use case (UC3) that must be done before a booking can be made.
 */
public class CustomerView extends BorderPane {

    private final CustomerManager customerManager;

    private final ObservableList<Customer> customers = FXCollections.observableArrayList();
    private final TableView<Customer> table = new TableView<>(customers);

    private final TextField searchField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();

    public CustomerView(CustomerManager customerManager) {
        this.customerManager = customerManager;

        setPadding(new Insets(16));
        setTop(buildSearchBar());
        setCenter(buildTable());
        setBottom(buildCreateForm());
    }

    private HBox buildSearchBar() {
        searchField.setPromptText("Search by name or phone");
        searchField.setPrefWidth(280);

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> doSearch());

        Button showAllButton = new Button("Show all");
        showAllButton.setOnAction(e -> {
            searchField.clear();
            refresh();
        });

        // Pressing Enter in the search field also searches.
        searchField.setOnAction(e -> doSearch());

        HBox bar = new HBox(8, new Label("Find customer:"), searchField, searchButton, showAllButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0, 0, 12, 0));
        return bar;
    }

    private TableView<Customer> buildTable() {
        TableColumn<Customer, String> refCol = new TableColumn<>("Customer ID");
        refCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerReference()));
        refCol.setPrefWidth(110);

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(220);

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        phoneCol.setPrefWidth(140);

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(260);

        table.getColumns().add(refCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(phoneCol);
        table.getColumns().add(emailCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No customers to show."));
        return table;
    }

    private VBox buildCreateForm() {
        Label heading = new Label("Create a new customer");
        heading.setStyle("-fx-font-weight: bold;");

        nameField.setPromptText("Name");
        phoneField.setPromptText("Phone");
        emailField.setPromptText("Email (optional)");

        Button createButton = new Button("Create customer");
        createButton.setOnAction(e -> doCreate());

        HBox fields = new HBox(8, nameField, phoneField, emailField, createButton);
        fields.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(8, heading, fields);
        box.setPadding(new Insets(12, 0, 0, 0));
        return box;
    }

    private void doSearch() {
        try {
            List<Customer> result = customerManager.searchCustomers(searchField.getText());
            customers.setAll(result);
        } catch (SQLException ex) {
            UiHelpers.showError("Could not search customers. Please check db.properties / SQL Server.", ex);
        }
    }

    private void doCreate() {
        try {
            Customer created = customerManager.createCustomer(
                    nameField.getText(), phoneField.getText(), emailField.getText());
            nameField.clear();
            phoneField.clear();
            emailField.clear();
            refresh();
            UiHelpers.showInfo("Customer created",
                    created.getName() + " was created with id " + created.getCustomerReference() + ".");
        } catch (IllegalArgumentException ex) {
            UiHelpers.showWarning("Cannot create customer", ex.getMessage());
        } catch (SQLException ex) {
            UiHelpers.showError("Could not create the customer. Please check db.properties / SQL Server.", ex);
        }
    }

    /** Reloads the full customer list. Called when the tab is shown. */
    public void refresh() {
        try {
            customers.setAll(customerManager.getAllCustomers());
        } catch (SQLException ex) {
            customers.clear();
            UiHelpers.showError("Could not load customers. Please check db.properties / SQL Server.", ex);
        }
    }
}
