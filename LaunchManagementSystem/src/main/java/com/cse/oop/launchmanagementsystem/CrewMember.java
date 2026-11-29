package com.cse.oop.launchmanagementsystem;

import java.util.ArrayList;


public class CrewMember extends User {
    private String dutyRole;

    public CrewMember(int userID, String name, String phone, String password, String dutyRole) {
        super(userID, name, phone, password);
        this.dutyRole = dutyRole;
    }

    @Override
    public String getRole() {
        return "Crew Member";
    }


    public ArrayList<DutyAssignment> viewAssignedDuty() {
        ArrayList<DutyAssignment> myDuties = new ArrayList<>();
        ArrayList<DutyAssignment> duties = BinFileManager.readAll(BinFileManager.DUTIES_FILE);
        for (DutyAssignment duty : duties) {
            if (duty.getCrewID() == userID) myDuties.add(duty);
        }
        return myDuties;
    }

    public void acknowledgeDuty(DutyAssignment duty) {
        duty.acknowledge();
        BinFileManager.updateDuty(duty);
    }


    public boolean completeCrewChecklist(SafetyChecklist checklist, DutyAssignment duty) {
        boolean passed = checklist.getFailedItems().isEmpty();
        BinFileManager.saveOrUpdateChecklist(checklist);
        if (passed) {
            duty.setStatus("Ready");
            BinFileManager.updateDuty(duty);
        }
        return passed;
    }


    public String recordPassengerBoarding(Passenger passenger, int tripID) {
        if (!passenger.verifyTicket(tripID)) {
            return "Ticket " + passenger.getTicketNo() + " is not valid for Trip " + tripID + ".";
        }
        if (passenger.isBoarded()) {
            return passenger.getName() + " is already boarded.";
        }
        passenger.markBoarded();
        BinFileManager.updatePassenger(passenger);
        return "";
    }

    public String getDutyRole() {
        return dutyRole;
    }

    public void setDutyRole(String dutyRole) {
        this.dutyRole = dutyRole;
    }
}
