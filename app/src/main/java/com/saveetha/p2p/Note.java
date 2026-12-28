package com.saveetha.p2p;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Note {
    private long id;
    private String heading;
    private String details;
    private String date; // Store date as a String

    // Constructor with parameters including the date
    public Note(long id, String heading, String details, Date date) {
        this.id = id;
        this.heading = heading;
        this.details = details;
        this.date = formatDate(date); // Format the Date object to String
    }

    // Method to format Date to String (yyyy-MM-dd format)
    private String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }

    // Getter and setter for date
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    // Getter and setter for other fields
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        this.heading = heading;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

}
