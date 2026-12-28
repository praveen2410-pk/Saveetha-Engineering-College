package com.saveetha.p2p;

public class GeeksforGeeksUser {
    private String username;
    private int score;

    public GeeksforGeeksUser(String username, int score) {
        this.username = username;
        this.score = score;
    }

    public String getUsername() { return username; }
    public int getScore() { return score; }
}