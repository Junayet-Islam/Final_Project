package com.example.finalproject;

import Junayet.SystemAdministration.SystemAdministrator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Random;

public class DummyData {
    public static void createDummyAdmin(){
        try{
        File userFile = new File("Users.bin");

        // Create the dummy account only if the file does not exist
        // or is empty.
        if (!userFile.exists() || userFile.length() == 0) {

            Random random = new Random();

            int userID = random.nextInt(900000) + 100000;
            int adminID = random.nextInt(900000) + 100000;

            SystemAdministrator admin = new SystemAdministrator(
                    userID,
                    "System Administrator",
                    "admin@nodiflow.com",
                    "Admin@123",
                    "Active",
                    "System Administrator",
                    adminID,
                    new ArrayList<>()
            );

            try {
                FileOutputStream fos = new FileOutputStream(userFile);
                ObjectOutputStream oos = new ObjectOutputStream(fos);

                oos.writeObject(admin);

                oos.close();

                System.out.println("Dummy System Administrator created!");
                System.out.println("User ID: " + userID);
                System.out.println("Admin ID: " + adminID);

            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }catch (Exception e) {
            e.printStackTrace();
        }
    }
}
