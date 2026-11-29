package com.cse.oop.launchmanagementsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class HelloApplication extends Application {

    public static User loggedInUser;

    @Override
    public void start(Stage stage) throws IOException {
        createSampleData();

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("login.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Launch Management System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }


    private static void createSampleData() {
        if (new File(BinFileManager.USERS_FILE).exists()) {
            return;
        }


        BinFileManager.appendObject(BinFileManager.USERS_FILE,
                new LaunchCaptain(101, "Capt. Rafiq Hasan", "01711000101", "1234", "BIWTA-CAP-0451", 12));
        BinFileManager.appendObject(BinFileManager.USERS_FILE,
                new LaunchCaptain(102, "Capt. Mizanur Rahman", "01711000102", "1234", "BIWTA-CAP-0788", 8));
        BinFileManager.appendObject(BinFileManager.USERS_FILE,
                new CrewMember(201, "Sohel Ahmed", "01811000201", "1234", "Deck Crew"));
        BinFileManager.appendObject(BinFileManager.USERS_FILE,
                new CrewMember(202, "Nasima Akter", "01811000202", "1234", "Cabin Attendant"));


        BinFileManager.appendObject(BinFileManager.LAUNCHES_FILE, new Launch(1, "MV Sundarban-10", 40));
        BinFileManager.appendObject(BinFileManager.LAUNCHES_FILE, new Launch(2, "MV Parabat-12", 30));


        ArrayList<String> route1Ghats = new ArrayList<>();
        route1Ghats.add("Chandpur");
        route1Ghats.add("Hizla");
        BinFileManager.appendObject(BinFileManager.ROUTES_FILE,
                new Route(1, "Sadarghat (Dhaka)", "Barishal", route1Ghats));

        ArrayList<String> route2Ghats = new ArrayList<>();
        route2Ghats.add("Chandpur");
        route2Ghats.add("Daulatkhan");
        BinFileManager.appendObject(BinFileManager.ROUTES_FILE,
                new Route(2, "Sadarghat (Dhaka)", "Bhola", route2Ghats));


        LocalDate today = LocalDate.now();
        BinFileManager.appendObject(BinFileManager.TRIPS_FILE,
                new Trip(1001, 1, 1, 101, today, LocalTime.of(20, 30), LocalTime.of(5, 0)));
        BinFileManager.appendObject(BinFileManager.TRIPS_FILE,
                new Trip(1002, 2, 2, 101, today.plusDays(1), LocalTime.of(19, 0), LocalTime.of(4, 30)));
        BinFileManager.appendObject(BinFileManager.TRIPS_FILE,
                new Trip(1003, 2, 1, 102, today, LocalTime.of(21, 0), LocalTime.of(6, 0)));


        BinFileManager.appendObject(BinFileManager.DUTIES_FILE,
                new DutyAssignment(1, 201, 1001, "Deck Crew", LocalTime.of(19, 30)));
        BinFileManager.appendObject(BinFileManager.DUTIES_FILE,
                new DutyAssignment(2, 202, 1001, "Cabin Attendant", LocalTime.of(19, 30)));
        BinFileManager.appendObject(BinFileManager.DUTIES_FILE,
                new DutyAssignment(3, 201, 1002, "Deck Crew", LocalTime.of(18, 0)));


        String[] names = {"Abdul Karim", "Fatema Begum", "Rahim Uddin", "Shirin Akter", "Jamal Hossain",
                "Rokeya Khatun", "Tanvir Islam", "Mitu Rani", "Habib Ullah", "Sumaiya Hoque"};
        for (int i = 0; i < names.length; i++) {
            int tripID = 1002;
            if (i < 7) tripID = 1001;

            String seat = "Seat S-" + (20 + i);
            if (i % 3 == 0) seat = "Cabin C-" + (10 + i);

            String deck = "Lower Deck";
            if (i % 3 == 0) deck = "Upper Deck";
            if (i % 3 == 1) deck = "Middle Deck";

            String phone = "0191100" + String.format("%04d", i + 1);
            BinFileManager.appendObject(BinFileManager.PASSENGERS_FILE,
                    new Passenger(i + 1, names[i], phone, "T" + (5001 + i), tripID, seat, deck));
        }
    }
}
