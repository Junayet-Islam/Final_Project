module com.cse.oop.launchmanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;


    opens com.cse.oop.launchmanagementsystem to javafx.fxml;
    exports com.cse.oop.launchmanagementsystem;
}
