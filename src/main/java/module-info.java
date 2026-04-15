module org.example.passwordmanagerproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.sql;


    opens org.example.passwordmanagerproject to javafx.fxml;
    exports org.example.passwordmanagerproject;
}