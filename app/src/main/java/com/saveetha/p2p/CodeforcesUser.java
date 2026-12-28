package com.saveetha.p2p;

public class CodeforcesUser {
    private String handle;
    private int rating;
    private String rank;

    public CodeforcesUser(String handle, int rating, String rank) {
        this.handle = handle;
        this.rating = rating;
        this.rank = rank;
    }

    public String getHandle() { return handle; }
    public int getRating() { return rating; }
    public String getRank() { return rank; }
}