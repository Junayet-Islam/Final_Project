package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;

public class Passenger implements Serializable {
    private int passengerID;
    private String name;
    private String phone;
    private String ticketNo;
    private int tripID;
    private String seatOrCabin;
    private String deck;
    private String ticketStatus;
    private String boardingStatus;
    private boolean verified;

    public Passenger(int passengerID, String name, String phone, String ticketNo, int tripID,
                     String seatOrCabin, String deck) {
        this.passengerID = passengerID;
        this.name = name;
        this.phone = phone;
        this.ticketNo = ticketNo;
        this.tripID = tripID;
        this.seatOrCabin = seatOrCabin;
        this.deck = deck;
        this.ticketStatus = "Active";
        this.boardingStatus = "Not Boarded";
        this.verified = false;
    }


    public boolean verifyTicket(int forTripID) {
        return this.tripID == forTripID && ticketStatus.equals("Active");
    }

    public void markBoarded() {
        this.boardingStatus = "Boarded";
    }

    public boolean isBoarded() {
        return boardingStatus.equals("Boarded");
    }


    public String getVerifiedText() {
        if (verified) return "Yes";
        return "No";
    }

    public int getPassengerID() {
        return passengerID;
    }

    public void setPassengerID(int passengerID) {
        this.passengerID = passengerID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public void setTicketNo(String ticketNo) {
        this.ticketNo = ticketNo;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public String getSeatOrCabin() {
        return seatOrCabin;
    }

    public void setSeatOrCabin(String seatOrCabin) {
        this.seatOrCabin = seatOrCabin;
    }

    public String getDeck() {
        return deck;
    }

    public void setDeck(String deck) {
        this.deck = deck;
    }

    public String getTicketStatus() {
        return ticketStatus;
    }

    public void setTicketStatus(String ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    public String getBoardingStatus() {
        return boardingStatus;
    }

    public void setBoardingStatus(String boardingStatus) {
        this.boardingStatus = boardingStatus;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    @Override
    public String toString() {
        return "Passenger{" + "name='" + name + '\'' + ", ticketNo='" + ticketNo + '\'' + ", tripID=" + tripID
                + ", seat='" + seatOrCabin + '\'' + ", boarding='" + boardingStatus + '\'' + '}';
    }
}
