package uz.home.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.scene.layout.ColumnConstraints;
import uz.home.database.DatabaseManager;
import uz.home.model.*;
import uz.home.util.SessionManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class SalesController {
    @FXML
    private TableView<Sale> salesTable;
    @FXML
    private TableColumn<Sale, String> saleCustomerCol;
    @FXML
    private TableColumn<Sale, String> saleMedicineCol;
    @FXML
    private TableColumn<Sale, Integer> saleQuantityCol;
    @FXML
    private TableColumn<Sale, Double> salePriceCol;
    @FXML
    private TableColumn<Sale, String> saleDateCol;
    @FXML
    private Button newSaleBtn;
    @FXML
    private Button refreshBtn;

    private DatabaseManager dbManager = DatabaseManager.getInstance();
    private ObservableList<Sale> salesList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupTable();
        setupButtons();
        loadSales();
    }

    private void setupTable() {
        saleCustomerCol.setCellValueFactory(new PropertyValueFactory<>("customerIsmi"));
        saleMedicineCol.setCellValueFactory(new PropertyValueFactory<>("medicineNomi"));
        saleQuantityCol.setCellValueFactory(new PropertyValueFactory<>("miqdori"));
        salePriceCol.setCellValueFactory(new PropertyValueFactory<>("umumiyNarx"));
        saleDateCol.setCellValueFactory(cellData -> {
            LocalDateTime dateTime = cellData.getValue().getSotuvVaqti();
            String formattedDate = dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            return new javafx.beans.property.SimpleStringProperty(formattedDate);
        });

        salesTable.setItems(salesList);
    }

    private void setupButtons() {
        if (newSaleBtn != null) {
            newSaleBtn.setOnAction(e -> createNewSale());
        }
        if (refreshBtn != null) {
            refreshBtn.setOnAction(e -> loadSales());
        }
    }

    private void loadSales() {
        List<Sale> sales = dbManager.getAllSales();
        salesList.clear();
        salesList.addAll(sales);
    }

    @FXML
    private void createNewSale() {
        Dialog<Sale> dialog = new Dialog<>();
        dialog.setTitle("Yangi Sotuv");
        dialog.setHeaderText("Sotuv ma'lumotlarini kiriting:");

        // Styles
        String comboBoxStyle =
                "-fx-background-color: #f8f9fa; " +
                        "-fx-border-color: #e0e0e0; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 8px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 8px; " +
                        "-fx-font-size: 13px;";

        String comboBoxFocusStyle =
                "-fx-background-color: white; " +
                        "-fx-border-color: #4caf50; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 8px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 8px; " +
                        "-fx-font-size: 13px;";

        String inputStyle =
                "-fx-background-color: #f8f9fa; " +
                        "-fx-border-color: #e0e0e0; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 8px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 10px; " +
                        "-fx-font-size: 13px;";

        String inputFocusStyle =
                "-fx-background-color: white; " +
                        "-fx-border-color: #4caf50; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 8px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 10px; " +
                        "-fx-font-size: 13px;";

        String labelStyle = "-fx-text-fill: #333333; -fx-font-weight: bold; -fx-font-size: 13px;";

        // Get medicines and customers
        List<Medicine> medicines = dbManager.getAllMedicines();
        List<Customer> customers = dbManager.getAllCustomers();

        // Medicine ComboBox
        ComboBox<Medicine> medicineCombo = new ComboBox<>();
        medicineCombo.getItems().addAll(medicines);
        medicineCombo.setPromptText("Dorini tanlang");
        medicineCombo.setStyle(comboBoxStyle);
        medicineCombo.setMaxWidth(Double.MAX_VALUE);

        medicineCombo.setCellFactory(param -> new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " - " + item.getQuantity() + " dona");
                }
            }
        });

        medicineCombo.setButtonCell(new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });

        medicineCombo.focusedProperty().addListener((obs, oldVal, newVal) -> {
            medicineCombo.setStyle(newVal ? comboBoxFocusStyle : comboBoxStyle);
        });

        // Customer ComboBox
        ComboBox<Customer> customerCombo = new ComboBox<>();
        customerCombo.getItems().addAll(customers);
        customerCombo.setPromptText("Mijozni tanlang (ixtiyoriy)");
        customerCombo.setStyle(comboBoxStyle);
        customerCombo.setMaxWidth(Double.MAX_VALUE);

        customerCombo.setCellFactory(param -> new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getToliqIsmi());
                }
            }
        });

        customerCombo.setButtonCell(new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getToliqIsmi());
                }
            }
        });

        customerCombo.focusedProperty().addListener((obs, oldVal, newVal) -> {
            customerCombo.setStyle(newVal ? comboBoxFocusStyle : comboBoxStyle);
        });

        // Quantity Field
        TextField quantityField = new TextField();
        quantityField.setPromptText("Miqdori (dona)");
        quantityField.setStyle(inputStyle);

        quantityField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            quantityField.setStyle(newVal ? inputFocusStyle : inputStyle);
        });

        // Price Labels
        Label priceLabel = new Label("Narxi: 0.00 so'm");
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666; -fx-padding: 5px 0;");

        Label totalLabel = new Label("Jami: 0.00 so'm");
        totalLabel.setStyle(
                "-fx-font-weight: bold; " +
                        "-fx-font-size: 18px; " +
                        "-fx-text-fill: #4caf50; " +
                        "-fx-background-color: #e8f5e9; " +
                        "-fx-padding: 10px 15px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-border-color: #4caf50; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 8px;"
        );

        // Update price when medicine or quantity changes
        medicineCombo.setOnAction(e -> updatePrice(medicineCombo, quantityField, priceLabel, totalLabel));
        quantityField.textProperty().addListener((obs, old, newVal) ->
                updatePrice(medicineCombo, quantityField, priceLabel, totalLabel));

        // Create layout
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: white;");

        // Add components
        Label medicineLabel = new Label("Dori:");
        medicineLabel.setStyle(labelStyle);
        grid.add(medicineLabel, 0, 0);
        grid.add(medicineCombo, 1, 0);

        Label customerLabel = new Label("Mijoz:");
        customerLabel.setStyle(labelStyle);
        grid.add(customerLabel, 0, 1);
        grid.add(customerCombo, 1, 1);

        Label quantityLabel = new Label("Miqdori:");
        quantityLabel.setStyle(labelStyle);
        grid.add(quantityLabel, 0, 2);
        grid.add(quantityField, 1, 2);

        grid.add(priceLabel, 0, 3, 2, 1);
        grid.add(totalLabel, 0, 4, 2, 1);

        // Set column constraints
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(120);
        col1.setPrefWidth(120);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(300);
        col2.setPrefWidth(300);
        grid.getColumnConstraints().addAll(col1, col2);

        // Style dialog pane
        dialog.getDialogPane().setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #4caf50; " +
                        "-fx-border-width: 3px; " +
                        "-fx-border-radius: 15px; " +
                        "-fx-background-radius: 15px;"
        );

        dialog.getDialogPane().setContent(grid);

        // Buttons
        ButtonType saveButtonType = new ButtonType("Sotish", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Bekor qilish", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        // Style buttons
        javafx.scene.Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setStyle(
                "-fx-background-color: #4caf50; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 12px 25px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px; " +
                        "-fx-cursor: hand;"
        );

        javafx.scene.Node cancelButton = dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.setStyle(
                "-fx-background-color: #f44336; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 12px 25px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px; " +
                        "-fx-cursor: hand;"
        );

        // Validation
        saveButton.setDisable(true);

        medicineCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isValid = newVal != null && !quantityField.getText().trim().isEmpty();
            saveButton.setDisable(!isValid);
        });

        quantityField.textProperty().addListener((obs, oldVal, newVal) -> {
            boolean isValid = medicineCombo.getValue() != null && !newVal.trim().isEmpty();
            saveButton.setDisable(!isValid);
        });

        // Result converter
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Medicine selectedMedicine = medicineCombo.getValue();
                    Customer selectedCustomer = customerCombo.getValue();
                    int quantity = Integer.parseInt(quantityField.getText().trim());

                    if (selectedMedicine == null) {
                        showAlert("Xatolik", "Dorini tanlang!");
                        return null;
                    }

                    if (quantity <= 0) {
                        showAlert("Xatolik", "Miqdor 0 dan katta bo'lishi kerak!");
                        return null;
                    }

                    if (quantity > selectedMedicine.getQuantity()) {
                        showAlert("Xatolik", "Omborda yetarli miqdor yo'q! Mavjud: " +
                                selectedMedicine.getQuantity() + " dona");
                        return null;
                    }

                    Sale sale = new Sale();
                    sale.setMedicineId(selectedMedicine.getId());
                    sale.setCustomerId(selectedCustomer != null ? selectedCustomer.getId() : 0);
                    sale.setMiqdori(quantity);
                    sale.setNarxi(selectedMedicine.getPrice());
                    sale.setUmumiyNarx(selectedMedicine.getPrice() * quantity);
                    sale.setSotuvVaqti(LocalDateTime.now());
                    sale.setUserId(SessionManager.getCurrentUser().getId());

                    return sale;
                } catch (NumberFormatException e) {
                    showAlert("Xatolik", "Miqdor butun son bo'lishi kerak!");
                    return null;
                }
            }
            return null;
        });

        Optional<Sale> result = dialog.showAndWait();
        result.ifPresent(sale -> {
            boolean success = dbManager.addSale(sale);

            if (success) {
                loadSales();
                showAlert("Muvaffaqiyat", "Sotuv muvaffaqiyatli amalga oshirildi!");
            } else {
                showAlert("Xatolik", "Sotuvni saqlashda xatolik yuz berdi!");
            }
        });
    }

    private void updatePrice(ComboBox<Medicine> medicineCombo, TextField quantityField,
                             Label priceLabel, Label totalLabel) {
        Medicine medicine = medicineCombo.getValue();
        if (medicine != null) {
            priceLabel.setText("Narxi: " + String.format("%.2f", medicine.getPrice()) + " so'm");
            priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666; -fx-padding: 5px 0;");

            try {
                int quantity = Integer.parseInt(quantityField.getText().trim());
                double total = medicine.getPrice() * quantity;
                totalLabel.setText("Jami: " + String.format("%.2f", total) + " so'm");
                totalLabel.setStyle(
                        "-fx-font-weight: bold; " +
                                "-fx-font-size: 18px; " +
                                "-fx-text-fill: #4caf50; " +
                                "-fx-background-color: #e8f5e9; " +
                                "-fx-padding: 10px 15px; " +
                                "-fx-background-radius: 8px; " +
                                "-fx-border-color: #4caf50; " +
                                "-fx-border-width: 2px; " +
                                "-fx-border-radius: 8px;"
                );
            } catch (NumberFormatException e) {
                totalLabel.setText("Jami: 0.00 so'm");
                totalLabel.setStyle(
                        "-fx-font-weight: bold; " +
                                "-fx-font-size: 18px; " +
                                "-fx-text-fill: #999999; " +
                                "-fx-background-color: #f5f5f5; " +
                                "-fx-padding: 10px 15px; " +
                                "-fx-background-radius: 8px; " +
                                "-fx-border-color: #e0e0e0; " +
                                "-fx-border-width: 2px; " +
                                "-fx-border-radius: 8px;"
                );
            }
        }
    }

    @FXML
    private void goBack() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/uz/home/main-view.fxml")
            );
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) salesTable.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Xatolik", "Asosiy sahifaga qaytishda xatolik: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Style alert
        alert.getDialogPane().setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #2196f3; " +
                        "-fx-border-width: 3px; " +
                        "-fx-border-radius: 15px; " +
                        "-fx-background-radius: 15px; " +
                        "-fx-padding: 20px;"
        );

        alert.showAndWait();
    }
}