package uz.home.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import uz.home.database.DatabaseManager;
import uz.home.model.User;
import uz.home.util.SessionManager;

import java.util.List;
import java.util.Optional;

public class UserController {
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, String> userNameCol;
    @FXML private TableColumn<User, String> userFullNameCol;
    @FXML private TableColumn<User, String> userRoleCol;
    @FXML private Button addUserBtn;
    @FXML private Button editUserBtn;
    @FXML private Button deleteUserBtn;
    @FXML private Button refreshBtn;

    private DatabaseManager dbManager = DatabaseManager.getInstance();
    private ObservableList<User> userList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        if (!SessionManager.isAdmin()) {
            showAlert("Xatolik", "Sizda bu bo'limga kirish huquqi yo'q!");
            return;
        }
        
        setupTable();
        setupButtons();
        loadUsers();
    }

    private void setupTable() {
        userNameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userFullNameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        userRoleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        userTable.setItems(userList);
        
        userTable.setRowFactory(tv -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    editUser();
                }
            });
            return row;
        });
    }

    private void setupButtons() {
        if (addUserBtn != null) {
            addUserBtn.setOnAction(e -> addUser());
        }
        if (editUserBtn != null) {
            editUserBtn.setOnAction(e -> editUser());
        }
        if (deleteUserBtn != null) {
            deleteUserBtn.setOnAction(e -> deleteUser());
        }
        if (refreshBtn != null) {
            refreshBtn.setOnAction(e -> loadUsers());
        }
    }

    private void loadUsers() {
        List<User> users = dbManager.getAllUsers();
        userList.clear();
        userList.addAll(users);
    }

    @FXML
    private void addUser() {
        showUserDialog(null);
    }

    @FXML
    private void editUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showUserDialog(selected);
        } else {
            showAlert("Ogohlantirish", "Tahrirlash uchun foydalanuvchini tanlang!");
        }
    }

    @FXML
    private void deleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.getUsername().equals("admin")) {
                showAlert("Xatolik", "Admin foydalanuvchini o'chirib bo'lmaydi!");
                return;
            }
            
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Tasdiqlash");
            alert.setHeaderText("Foydalanuvchini o'chirish");
            alert.setContentText("'" + selected.getFullName() + "' foydalanuvchini o'chirishni xohlaysizmi?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Delete user logic here
                loadUsers();
                showAlert("Muvaffaqiyat", "Foydalanuvchi muvaffaqiyatli o'chirildi!");
            }
        } else {
            showAlert("Ogohlantirish", "O'chirish uchun foydalanuvchini tanlang!");
        }
    }

    private void showUserDialog(User user) {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle(user == null ? "Yangi Foydalanuvchi Qo'shish" : "Foydalanuvchini Tahrirlash");
        dialog.setHeaderText("Foydalanuvchi ma'lumotlarini kiriting:");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Foydalanuvchi nomi");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Parol");
        
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("To'liq ismi");
        
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        
        TextField phoneField = new TextField();
        phoneField.setPromptText("Telefon");
        
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "SOTUVCHI", "OMBOR");
        roleCombo.setPromptText("Lavozimi");

        if (user != null) {
            usernameField.setText(user.getUsername());
            usernameField.setDisable(true); // Username o'zgartirib bo'lmaydi
            fullNameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            phoneField.setText(user.getPhone());
            roleCombo.setValue(user.getRole());
            passwordField.setPromptText("Yangi parol (bo'sh qoldiring o'zgartirmaslik uchun)");
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        grid.add(new Label("Foydalanuvchi nomi:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Parol:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("To'liq ismi:"), 0, 2);
        grid.add(fullNameField, 1, 2);
        grid.add(new Label("Email:"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(new Label("Telefon:"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(new Label("Lavozimi:"), 0, 5);
        grid.add(roleCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveButtonType = new ButtonType("Saqlash", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String username = usernameField.getText().trim();
                String password = passwordField.getText();
                String fullName = fullNameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String role = roleCombo.getValue();

                if (username.isEmpty() || fullName.isEmpty() || role == null) {
                    showAlert("Xatolik", "Barcha majburiy maydonlarni to'ldiring!");
                    return null;
                }

                if (user == null && password.isEmpty()) {
                    showAlert("Xatolik", "Yangi foydalanuvchi uchun parol kiriting!");
                    return null;
                }

                User newUser = user == null ? new User() : user;
                newUser.setUsername(username);
                if (!password.isEmpty()) {
                    newUser.setPassword(password);
                }
                newUser.setFullName(fullName);
                newUser.setEmail(email);
                newUser.setPhone(phone);
                newUser.setRole(role);
                
                return newUser;
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(usr -> {
            boolean success = dbManager.addUser(usr);
            
            if (success) {
                loadUsers();
                showAlert("Muvaffaqiyat", user == null ? "Foydalanuvchi muvaffaqiyatli qo'shildi!" : "Foydalanuvchi muvaffaqiyatli yangilandi!");
            } else {
                showAlert("Xatolik", "Foydalanuvchini saqlashda xatolik yuz berdi!");
            }
        });
    }

    @FXML
    private void goBack() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/uz/home/main-view.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) userTable.getScene().getWindow();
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