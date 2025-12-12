package uz.home.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import uz.home.database.DatabaseManager;
import uz.home.model.Customer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class CustomerController {
    @FXML
    private TableView<Customer> customerTable;
    @FXML
    private TableColumn<Customer, String> customerNameCol;
    @FXML
    private TableColumn<Customer, String> customerPhoneCol;
    @FXML
    private TableColumn<Customer, String> customerAddressCol;
    @FXML
    private TableColumn<Customer, String> customerGenderCol;
    @FXML
    private TextField searchField;
    @FXML
    private Button addCustomerBtn;
    @FXML
    private Button editCustomerBtn;
    @FXML
    private Button deleteCustomerBtn;
    @FXML
    private Button refreshBtn;
    @FXML
    private Button backButton;

    private DatabaseManager dbManager = DatabaseManager.getInstance();
    private ObservableList<Customer> customerList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupTable();
        setupButtons();
        loadCustomers();
    }

    private void setupTable() {
        customerNameCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getToliqIsmi()));
        customerPhoneCol.setCellValueFactory(new PropertyValueFactory<>("telefon"));
        customerAddressCol.setCellValueFactory(new PropertyValueFactory<>("manzil"));
        customerGenderCol.setCellValueFactory(new PropertyValueFactory<>("jinsi"));

        customerTable.setItems(customerList);

        customerTable.setRowFactory(tv -> {
            TableRow<Customer> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    editCustomer();
                }
            });
            return row;
        });
    }

    private void setupButtons() {
        if (addCustomerBtn != null) {
            addCustomerBtn.setOnAction(e -> addCustomer());
        }
        if (editCustomerBtn != null) {
            editCustomerBtn.setOnAction(e -> editCustomer());
        }
        if (deleteCustomerBtn != null) {
            deleteCustomerBtn.setOnAction(e -> deleteCustomer());
        }
        if (refreshBtn != null) {
            refreshBtn.setOnAction(e -> loadCustomers());
        }
    }

    private void loadCustomers() {
        List<Customer> customers = dbManager.getAllCustomers();
        customerList.clear();
        customerList.addAll(customers);
    }

    @FXML
    private void addCustomer() {
        showCustomerDialog(null);
    }

    @FXML
    private void editCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showCustomerDialog(selected);
        } else {
            showAlert("Ogohlantirish", "Tahrirlash uchun mijozni tanlang!");
        }
    }

    @FXML
    private void deleteCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Tasdiqlash");
            alert.setHeaderText("Mijozni o'chirish");
            alert.setContentText("'" + selected.getToliqIsmi() + "' mijozni o'chirishni xohlaysizmi?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Delete customer logic here
                loadCustomers();
                showAlert("Muvaffaqiyat", "Mijoz muvaffaqiyatli o'chirildi!");
            }
        } else {
            showAlert("Ogohlantirish", "O'chirish uchun mijozni tanlang!");
        }
    }

    private void showCustomerDialog(Customer customer) {
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle(customer == null ? "Yangi Mijoz Qo'shish" : "Mijozni Tahrirlash");
        dialog.setHeaderText("Mijoz ma'lumotlarini kiriting:");

        TextField ismiField = new TextField();
        ismiField.setPromptText("Ismi");

        TextField familiyasiField = new TextField();
        familiyasiField.setPromptText("Familiyasi");

        TextField telefonField = new TextField();
        telefonField.setPromptText("Telefon");

        TextField manzilField = new TextField();
        manzilField.setPromptText("Manzil");

        ComboBox<String> jinsiCombo = new ComboBox<>();
        jinsiCombo.getItems().addAll("Erkak", "Ayol");
        jinsiCombo.setPromptText("Jinsi");

        if (customer != null) {
            ismiField.setText(customer.getIsmi());
            familiyasiField.setText(customer.getFamiliyasi());
            telefonField.setText(customer.getTelefon());
            manzilField.setText(customer.getManzil());
            jinsiCombo.setValue(customer.getJinsi());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Ismi:"), 0, 0);
        grid.add(ismiField, 1, 0);
        grid.add(new Label("Familiyasi:"), 0, 1);
        grid.add(familiyasiField, 1, 1);
        grid.add(new Label("Telefon:"), 0, 2);
        grid.add(telefonField, 1, 2);
        grid.add(new Label("Manzil:"), 0, 3);
        grid.add(manzilField, 1, 3);
        grid.add(new Label("Jinsi:"), 0, 4);
        grid.add(jinsiCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveButtonType = new ButtonType("Saqlash", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Customer newCustomer = customer == null ? new Customer() : customer;
                newCustomer.setIsmi(ismiField.getText().trim());
                newCustomer.setFamiliyasi(familiyasiField.getText().trim());
                newCustomer.setTelefon(telefonField.getText().trim());
                newCustomer.setManzil(manzilField.getText().trim());
                newCustomer.setJinsi(jinsiCombo.getValue());
                return newCustomer;
            }
            return null;
        });

        Optional<Customer> result = dialog.showAndWait();
        result.ifPresent(cust -> {
            boolean success = dbManager.addCustomer(cust);

            if (success) {
                loadCustomers();
                showAlert("Muvaffaqiyat", customer == null ? "Mijoz muvaffaqiyatli qo'shildi!" : "Mijoz muvaffaqiyatli yangilandi!");
            } else {
                showAlert("Xatolik", "Mijozni saqlashda xatolik yuz berdi!");
            }
        });
    }

    @FXML
    private void goBack() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/uz/home/main-view.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) customerTable.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}