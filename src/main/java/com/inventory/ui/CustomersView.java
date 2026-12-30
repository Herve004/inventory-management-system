
package com.inventory.ui;

import com.inventory.database.CustomerDAO;
import com.inventory.database.CustomerDAO.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.Locale;

public class CustomersView {

    private final CustomerDAO customerDAO = new CustomerDAO();

    private final ObservableList<Customer> customers =
            FXCollections.observableArrayList();

    private TableView<Customer> customersTable;

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        Label title = new Label("Customer Management");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Dashboard");

backButton.setOnAction(e ->
        new Dashboard().show(stage));

TextField searchField = new TextField();
searchField.setPromptText("Search customers...");

Button addButton = new Button("+ Add Customer");
addButton.setOnAction(e -> showCustomerDialog(null));

Button editButton = new Button("Edit Customer");
editButton.setDisable(true);
editButton.setOnAction(e ->
        showCustomerDialog(customersTable.getSelectionModel().getSelectedItem()));

HBox header = new HBox(15, backButton, title);
        header.setPadding(new Insets(0, 0, 20, 0));

        root.setTop(header);

        HBox actions = new HBox(10, searchField, addButton, editButton);
        customersTable = createCustomersTable();
        customersTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldSelection, newSelection) ->
                        editButton.setDisable(newSelection == null));

        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> {
                    String query = newValue.trim().toLowerCase(Locale.ROOT);
                    customersTable.setItems(customers.filtered(customer ->
                            customer.getName().toLowerCase(Locale.ROOT)
                                    .contains(query)
                            || customer.getPhone() != null
                                    && customer.getPhone()
                                            .toLowerCase(Locale.ROOT)
                                            .contains(query)
                            || customer.getEmail() != null
                                    && customer.getEmail()
                                            .toLowerCase(Locale.ROOT)
                                            .contains(query)
                    ));
                });

        VBox content = new VBox(10, actions, customersTable);
        VBox.setVgrow(customersTable, Priority.ALWAYS);
        root.setCenter(content);

        Scene scene = new Scene(root, 1200, 650);

        stage.setTitle("Customer Management");
        stage.setMinWidth(1000);
        stage.setScene(scene);
        stage.show();

        loadCustomers();
    }

    private TableView<Customer> createCustomersTable() {

        customersTable = new TableView<>();
        customersTable.setItems(customers);

        TableColumn<Customer, Number> idColumn =
                new TableColumn<>("ID");
        idColumn.setPrefWidth(80);

        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getId()));

        TableColumn<Customer, String> nameColumn =
                new TableColumn<>("Customer Name");
        nameColumn.setPrefWidth(240);

        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getName()));

        TableColumn<Customer, String> phoneColumn =
                new TableColumn<>("Phone");
        phoneColumn.setPrefWidth(190);

        phoneColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPhone()));

        TableColumn<Customer, String> emailColumn =
                new TableColumn<>("Email");
        emailColumn.setPrefWidth(340);

        emailColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getEmail()));

        TableColumn<Customer, String> joinedColumn =
                new TableColumn<>("Date Joined");
        joinedColumn.setPrefWidth(240);
        joinedColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCreatedAt()));

        customersTable.getColumns().add(idColumn);
        customersTable.getColumns().add(nameColumn);
        customersTable.getColumns().add(phoneColumn);
        customersTable.getColumns().add(emailColumn);
        customersTable.getColumns().add(joinedColumn);
        customersTable.setColumnResizePolicy(
                TableView.UNCONSTRAINED_RESIZE_POLICY);

        return customersTable;
    }

    private void loadCustomers() {

        try {
            customers.setAll(customerDAO.getAllCustomers());
            customers.sort(Comparator.comparingInt(Customer::getId));

        } catch (Exception e) {
            showAlert("Database Error",
                    "Could not load customers: " + e.getMessage());
        }
    }

private void showCustomerDialog(Customer customer) {

    Dialog<ButtonType> dialog = new Dialog<>();

    boolean editing = customer != null;
    dialog.setTitle(editing ? "Edit Customer" : "Add Customer");
    dialog.setHeaderText(editing
            ? "Update customer details"
            : "Enter customer details");

    ButtonType saveButton =
            new ButtonType(editing ? "Update Customer" : "Save Customer",
                    ButtonBar.ButtonData.OK_DONE);

    dialog.getDialogPane().getButtonTypes().addAll(
            saveButton, ButtonType.CANCEL);

    TextField nameField = new TextField();
    nameField.setPromptText("Customer name");
    if (editing) {
        nameField.setText(customer.getName());
    }

    TextField phoneField = new TextField();
    phoneField.setPromptText("Phone number");
    if (editing) {
        phoneField.setText(customer.getPhone());
    }

    TextField emailField = new TextField();
    emailField.setPromptText("Email address");
    if (editing) {
        emailField.setText(customer.getEmail());
    }

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(12);
    grid.setPadding(new Insets(20));

    grid.add(new Label("Name:"), 0, 0);
    grid.add(nameField, 1, 0);

    grid.add(new Label("Phone:"), 0, 1);
    grid.add(phoneField, 1, 1);

    grid.add(new Label("Email:"), 0, 2);
    grid.add(emailField, 1, 2);

    dialog.getDialogPane().setContent(grid);

    dialog.showAndWait().ifPresent(response -> {

        if (response == saveButton) {

            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty()) {
                showAlert("Validation Error",
                        "Customer name is required.");
                return;
            }

            try {
                if (editing) {
                    customerDAO.updateCustomer(
                            customer.getId(),
                            name,
                            phone.isEmpty() ? null : phone,
                            email.isEmpty() ? null : email);
                } else {
                    customerDAO.addCustomer(
                            name,
                            phone.isEmpty() ? null : phone,
                            email.isEmpty() ? null : email);
                }

                loadCustomers();

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION);

                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText(
                        editing
                                ? "Customer updated successfully."
                                : "Customer added successfully.");

                alert.showAndWait();

            } catch (Exception e) {
                showAlert("Database Error",
                        "Could not "
                                + (editing ? "update" : "add")
                                + " customer: "
                                + e.getMessage());
            }
        }
    });
}

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
