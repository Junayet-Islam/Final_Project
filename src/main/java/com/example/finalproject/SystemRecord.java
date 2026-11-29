
package com.example.finalproject;

import java.io.Serializable;
import java.time.LocalDate;

public class SystemRecord implements Serializable {

    private int recordID;
    private String recordType;
    private String recordDescription;
    private LocalDate recordDate;

    public SystemRecord(int recordID, String recordType,
                        String recordDescription, LocalDate recordDate) {
        this.recordID = recordID;
        this.recordType = recordType;
        this.recordDescription = recordDescription;
        this.recordDate = recordDate;
    }

    public int getRecordID() {
        return recordID;
    }

    public void setRecordID(int recordID) {
        this.recordID = recordID;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public String getRecordDescription() {
        return recordDescription;
    }

    public void setRecordDescription(String recordDescription) {
        this.recordDescription = recordDescription;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    @Override
    public String toString() {
        return "SystemRecord{" +
                "recordID=" + recordID +
                ", recordType='" + recordType + '\'' +
                ", recordDescription='" + recordDescription + '\'' +
                ", recordDate=" + recordDate +
                '}';
    }
}
