package com.saveetha.p2p;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Note {
    private long id;
    private String heading;
    private String details;
    private String date;
    private String subject;
    private boolean pinned;
    private long updatedAtMillis;

    public Note(long id, String heading, String details, Date date) {
        this(id, heading, details, date, "General", false, date != null ? date.getTime() : 0L);
    }

    public Note(
            long id,
            String heading,
            String details,
            Date date,
            String subject,
            boolean pinned,
            long updatedAtMillis
    ) {
        this.id = id;
        this.heading = heading != null ? heading : "";
        this.details = details != null ? details : "";
        this.date = formatDate(date != null ? date : new Date(updatedAtMillis));
        this.subject = (subject != null && !subject.trim().isEmpty()) ? subject.trim() : "General";
        this.pinned = pinned;
        this.updatedAtMillis = updatedAtMillis;
    }

    private String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return sdf.format(date);
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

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

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = (subject != null && !subject.trim().isEmpty()) ? subject.trim() : "General";
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public long getUpdatedAtMillis() {
        return updatedAtMillis;
    }

    public void setUpdatedAtMillis(long updatedAtMillis) {
        this.updatedAtMillis = updatedAtMillis;
    }
}
