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
import uz.home.model.Medicine;

import java.util.List;
import java.util.Optional;

public class MedicineController {
    @FXML
    private TableView<Medicine> medicineTable;
    @FXML
    private TableColumn<Medicine, String> medicineNameCol;
    @FXML
    private TableColumn<Medicine, String> medicineCategoryCol;
    @FXML
    private TableColumn<Medicine, String> medicineManufacturerCol;
    @FXML
    private TableColumn<Medicine, Double> medicinePriceCol;
    @FXML
    private TableColumn<Medicine, Integer> medicineQuantityCol;
    @FXML
    private TextField medicineSearchField;
    @FXML
    private Button addMedicineBtn;
    @FXML
    private Button editMedicineBtn;
    @FXML
    private Button deleteMedicineBtn;
    @FXML
    private Button refreshBtn;

    private DatabaseManager dbManager = DatabaseManager.getInstance();
    private ObservableList<Medicine> medicineList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupTable();
        setupButtons();
        loadMedicines();
        setupSearch();
    }

    private void setupTable() {
        medicineNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        medicineCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        medicineManufacturerCol.setCellValueFactory(new PropertyValueFactory<>("manufacturer"));
        medicinePriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        medicineQuantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        medicineTable.setItems(medicineList);

        // Double click to edit
        medicineTable.setRowFactory(tv -> {
            TableRow<Medicine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    editMedicine();
                }
            });
            return row;
        });
    }

    private void setupButtons() {
        if (addMedicineBtn != null) {
            addMedicineBtn.setOnAction(e -> addMedicine());
        }
        if (editMedicineBtn != null) {
            editMedicineBtn.setOnAction(e -> editMedicine());
        }
        if (deleteMedicineBtn != null) {
            deleteMedicineBtn.setOnAction(e -> deleteMedicine());
        }
        if (refreshBtn != null) {
            refreshBtn.setOnAction(e -> loadMedicines());
        }
    }

    private void setupSearch() {
        if (medicineSearchField != null) {
            medicineSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue == null || newValue.trim().isEmpty()) {
                    loadMedicines();
                } else {
                    searchMedicines(newValue.trim());
                }
            });
        }
    }

    private void loadMedicines() {
        List<Medicine> medicines = dbManager.getAllMedicines();
        medicineList.clear();
        medicineList.addAll(medicines);
    }

    private void searchMedicines(String searchText) {
        List<Medicine> medicines = dbManager.searchMedicines(searchText);
        medicineList.clear();
        medicineList.addAll(medicines);
    }

    @FXML
    private void addMedicine() {
        showMedicineDialog(null);
    }

    @FXML
    private void editMedicine() {
        Medicine selected = medicineTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showMedicineDialog(selected);
        } else {
            showAlert("Ogohlantirish", "Tahrirlash uchun dorini tanlang!");
        }
    }

    @FXML
    private void deleteMedicine() {
        Medicine selected = medicineTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Tasdiqlash");
            alert.setHeaderText("Dorini o'chirish");
            alert.setContentText("'" + selected.getName() + "' dorini o'chirishni xohlaysizmi?");

            // Style confirmation dialog
            alert.getDialogPane().setStyle(
                    "-fx-background-color: white; " +
                            "-fx-border-color: #f44336; " +
                            "-fx-border-width: 3px; " +
                            "-fx-border-radius: 15px; " +
                            "-fx-background-radius: 15px;"
            );

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (dbManager.deleteMedicine(selected.getId())) {
                    loadMedicines();
                    showAlert("Muvaffaqiyat", "Dori muvaffaqiyatli o'chirildi!");
                } else {
                    showAlert("Xatolik", "Dorini o'chirishda xatolik yuz berdi!");
                }
            }
        } else {
            showAlert("Ogohlantirish", "O'chirish uchun dorini tanlang!");
        }
    }

    private void showMedicineDialog(Medicine medicine) {
        Dialog<Medicine> dialog = new Dialog<>();
        dialog.setTitle(medicine == null ? "Yangi Dori Qo'shish" : "Dorini Tahrirlash");
        dialog.setHeaderText("Dori ma'lumotlarini kiriting:");

        // Input field base style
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
                        "-fx-border-color: #2196f3; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 8px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 10px; " +
                        "-fx-font-size: 13px;";

        // Create form fields
        TextField nameField = new TextField();
        nameField.setPromptText("Dori nomi");
        nameField.setStyle(inputStyle);

        TextField categoryField = new TextField();
        categoryField.setPromptText("Kategoriya");
        categoryField.setStyle(inputStyle);

        TextField manufacturerField = new TextField();
        manufacturerField.setPromptText("Ishlab chiqaruvchi");
        manufacturerField.setStyle(inputStyle);

        TextField priceField = new TextField();
        priceField.setPromptText("Narxi (so'm)");
        priceField.setStyle(inputStyle);

        TextField quantityField = new TextField();
        quantityField.setPromptText("Miqdori (dona)");
        quantityField.setStyle(inputStyle);

        DatePicker expiryDatePicker = new DatePicker();
        expiryDatePicker.setPromptText("Yaroqlilik muddati");
        expiryDatePicker.setStyle(inputStyle);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Tavsif");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setStyle(inputStyle);

        TextField barcodeField = new TextField();
        barcodeField.setPromptText("Shtrix kod");
        barcodeField.setStyle(inputStyle);

        CheckBox prescriptionCheckBox = new CheckBox("Retsept talab qilinadi");
        prescriptionCheckBox.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        // Add focus effects
        TextField[] textFields = {nameField, categoryField, manufacturerField,
                priceField, quantityField, barcodeField};

        for (TextField field : textFields) {
            field.focusedProperty().addListener((obs, oldVal, newVal) -> {
                field.setStyle(newVal ? inputFocusStyle : inputStyle);
            });
        }

        descriptionArea.focusedProperty().addListener((obs, oldVal, newVal) -> {
            descriptionArea.setStyle(newVal ? inputFocusStyle : inputStyle);
        });

        expiryDatePicker.focusedProperty().addListener((obs, oldVal, newVal) -> {
            expiryDatePicker.setStyle(newVal ? inputFocusStyle : inputStyle);
        });

        // Fill fields if editing
        if (medicine != null) {
            nameField.setText(medicine.getName());
            categoryField.setText(medicine.getCategory());
            manufacturerField.setText(medicine.getManufacturer());
            priceField.setText(String.valueOf(medicine.getPrice()));
            quantityField.setText(String.valueOf(medicine.getQuantity()));
            expiryDatePicker.setValue(medicine.getExpiryDate());
            descriptionArea.setText(medicine.getDescription());
            barcodeField.setText(medicine.getBarcode());
            prescriptionCheckBox.setSelected(medicine.isRequiresPrescription());
        }

        // Create layout
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: white;");

        String labelStyle = "-fx-text-fill: #333333; -fx-font-weight: bold; -fx-font-size: 13px;";

        // Add fields to grid
        Label nameLabel = new Label("Dori nomi:");
        nameLabel.setStyle(labelStyle);
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);

        Label categoryLabel = new Label("Kategoriya:");
        categoryLabel.setStyle(labelStyle);
        grid.add(categoryLabel, 0, 1);
        grid.add(categoryField, 1, 1);

        Label manufacturerLabel = new Label("Ishlab chiqaruvchi:");
        manufacturerLabel.setStyle(labelStyle);
        grid.add(manufacturerLabel, 0, 2);
        grid.add(manufacturerField, 1, 2);

        Label priceLabel = new Label("Narxi:");
        priceLabel.setStyle(labelStyle);
        grid.add(priceLabel, 0, 3);
        grid.add(priceField, 1, 3);

        Label quantityLabel = new Label("Miqdori:");
        quantityLabel.setStyle(labelStyle);
        grid.add(quantityLabel, 0, 4);
        grid.add(quantityField, 1, 4);

        Label expiryLabel = new Label("Yaroqlilik muddati:");
        expiryLabel.setStyle(labelStyle);
        grid.add(expiryLabel, 0, 5);
        grid.add(expiryDatePicker, 1, 5);

        Label descLabel = new Label("Tavsif:");
        descLabel.setStyle(labelStyle);
        grid.add(descLabel, 0, 6);
        grid.add(descriptionArea, 1, 6);

        Label barcodeLabel = new Label("Shtrix kod:");
        barcodeLabel.setStyle(labelStyle);
        grid.add(barcodeLabel, 0, 7);
        grid.add(barcodeField, 1, 7);

        grid.add(prescriptionCheckBox, 1, 8);

        // Set column constraints
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(160);
        col1.setPrefWidth(160);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(320);
        col2.setPrefWidth(320);
        grid.getColumnConstraints().addAll(col1, col2);

        // Style dialog pane
        dialog.getDialogPane().setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #e91e63; " +
                        "-fx-border-width: 3px; " +
                        "-fx-border-radius: 15px; " +
                        "-fx-background-radius: 15px;"
        );

        dialog.getDialogPane().setContent(grid);

        // Add buttons
        ButtonType saveButtonType = new ButtonType("Saqlash", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Bekor qilish", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        // Style buttons
        javafx.scene.Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setStyle(
                "-fx-background-color: #4caf50; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 10px 20px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 13px; " +
                        "-fx-cursor: hand;"
        );

        javafx.scene.Node cancelButton = dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.setStyle(
                "-fx-background-color: #f44336; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-padding: 10px 20px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 13px; " +
                        "-fx-cursor: hand;"
        );

        // Validation - disable save button initially
        saveButton.setDisable(true);
        nameField.textProperty().addListener((obs, oldVal, newVal) -> {
            saveButton.setDisable(newVal.trim().isEmpty());
        });

        // Result converter with validation
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                // Validate name
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Xatolik", "Dori nomi bo'sh bo'lmasligi kerak!");
                    return null;
                }

                // Validate price
                try {
                    double price = Double.parseDouble(priceField.getText().trim());
                    if (price < 0) {
                        showAlert("Xatolik", "Narx manfiy bo'lishi mumkin emas!");
                        return null;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Xatolik", "Narx raqam bo'lishi kerak!");
                    return null;
                }

                // Validate quantity
                try {
                    int quantity = Integer.parseInt(quantityField.getText().trim());
                    if (quantity < 0) {
                        showAlert("Xatolik", "Miqdor manfiy bo'lishi mumkin emas!");
                        return null;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Xatolik", "Miqdor butun son bo'lishi kerak!");
                    return null;
                }

                // Validate expiry date
                if (expiryDatePicker.getValue() == null) {
                    showAlert("Xatolik", "Yaroqlilik muddatini tanlang!");
                    return null;
                }

                try {
                    Medicine newMedicine = medicine == null ? new Medicine() : medicine;
                    newMedicine.setName(nameField.getText().trim());
                    newMedicine.setCategory(categoryField.getText().trim());
                    newMedicine.setManufacturer(manufacturerField.getText().trim());
                    newMedicine.setPrice(Double.parseDouble(priceField.getText().trim()));
                    newMedicine.setQuantity(Integer.parseInt(quantityField.getText().trim()));
                    newMedicine.setExpiryDate(expiryDatePicker.getValue());
                    newMedicine.setDescription(descriptionArea.getText().trim());
                    newMedicine.setBarcode(barcodeField.getText().trim());
                    newMedicine.setRequiresPrescription(prescriptionCheckBox.isSelected());
                    return newMedicine;
                } catch (Exception e) {
                    showAlert("Xatolik", "Ma'lumotlarni saqlashda xatolik: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Medicine> result = dialog.showAndWait();
        result.ifPresent(med -> {
            boolean success;
            if (medicine == null) {
                success = dbManager.addMedicine(med);
            } else {
                success = dbManager.updateMedicine(med);
            }

            if (success) {
                loadMedicines();
                showAlert("Muvaffaqiyat",
                        medicine == null ? "Dori muvaffaqiyatli qo'shildi!" : "Dori muvaffaqiyatli yangilandi!");
            } else {
                showAlert("Xatolik", "Dorini saqlashda xatolik yuz berdi!");
            }
        });
    }

    @FXML
    private void goBack() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/uz/home/main-view.fxml")
            );
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) medicineTable.getScene().getWindow();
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

        // Style alert dialog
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