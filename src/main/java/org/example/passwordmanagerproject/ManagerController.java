package org.example.passwordmanagerproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ManagerController {
    @FXML private TextField websiteField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ListView<PasswordEntry> passwordList;
    @FXML private Button saveButton;
    @FXML private Button generateButton;

    private ObservableList<PasswordEntry> entries;

    @FXML
    public void initialize() {
        entries = FXCollections.observableArrayList(DatabaseService.loadPasswords());


        passwordList.setItems(entries);
        passwordList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(PasswordEntry item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });
        // Создаем условие: истинно, если хотя бы одно поле пустое
        var isAnyFieldEmpty = websiteField.textProperty().isEmpty()
                .or(usernameField.textProperty().isEmpty())
                .or(passwordField.textProperty().isEmpty());

        // Привязываем свойство disable к этому условию
        saveButton.disableProperty().bind(isAnyFieldEmpty);

        // Для кнопки Generate нам не нужен пароль (мы его создаем),
        // но нужны сайт и логин, чтобы знать, для чего генерируем
        generateButton.disableProperty().bind(
                websiteField.textProperty().isEmpty().or(usernameField.textProperty().isEmpty())
        );
    }

    @FXML
    public void onSaveClick() {
        PasswordEntry entry = new PasswordEntry(
                websiteField.getText(),
                usernameField.getText(),
                PasswordUtil.encrypt(passwordField.getText())
        );
        DatabaseService.savePassword(entry);
        entries.add(entry);

        websiteField.clear();
        usernameField.clear();
        passwordField.clear();
    }

    @FXML
    public void onGenerateClick() {
        passwordField.setText(PasswordUtil.generatePassword(12));
    }

    @FXML
    public void onDecryptClick() {
        PasswordEntry selected = passwordList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            String decrypted = PasswordUtil.decrypt(selected.getEncryptedPassword());
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Пароль: " + decrypted);
            alert.setHeaderText("Расшифрованный пароль");
            alert.showAndWait();
        }
    }
    @FXML
    public void onUpdateClick() {
        PasswordEntry selected = passwordList.getSelectionModel().getSelectedItem();
        String newPassword = passwordField.getText();

        if (selected != null && !newPassword.isEmpty()) {
            String encrypted = PasswordUtil.encrypt(newPassword);

            // 1. Обновляем в БД
            DatabaseService.updatePassword(selected.getWebsite(), selected.getUsername(), encrypted);

            // 2. Обновляем объект в памяти, чтобы не перезагружать всё из БД
            // (Для этого в PasswordEntry стоит добавить сеттер для пароля или создать новый объект)
            int index = entries.indexOf(selected);
            entries.set(index, new PasswordEntry(selected.getWebsite(), selected.getUsername(), encrypted));

            passwordField.clear();
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Пароль успешно обновлен!");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Выберите запись и введите новый пароль.");
            alert.showAndWait();
        }
    }

    @FXML
    public void onDeleteClick() {
        PasswordEntry selected = passwordList.getSelectionModel().getSelectedItem();

        if (selected != null) {
            // Создаем окно подтверждения
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удаление пароля для: " + selected.getWebsite());
            alert.setContentText("Вы уверены, что хотите безвозвратно удалить этот пароль?");

            // Ждем ответа пользователя
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    // Если нажато "OK", удаляем из базы и списка
                    DatabaseService.deletePassword(selected);
                    entries.remove(selected);
                    System.out.println("Удалено пользователем: " + selected.getWebsite());
                }
            });
        } else {
            // Если ничего не выбрано, просто предупреждаем
            Alert warn = new Alert(Alert.AlertType.WARNING, "Сначала выберите запись в списке!");
            warn.showAndWait();
        }
    }
}