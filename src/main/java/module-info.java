module com.example.finalproject {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.finalproject to javafx.fxml;
    exports com.example.finalproject;

    opens Junayet.SystemAdministration to javafx.fxml;
    exports Junayet.SystemAdministration;

    opens Junayet.OperationalManager to javafx.fxml;
    exports Junayet.OperationalManager;
}