package com.saveetha.p2p;

public class CodingNinjasUser {
    private String username;
    private String level;

    public CodingNinjasUser(String username, String level) {
        this.username = username;
        this.level = level;
    }

    public String getUsername() { return username; }
    public String getLevel() { return level; }
}