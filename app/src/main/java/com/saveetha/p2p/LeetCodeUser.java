package com.saveetha.p2p;

public class LeetCodeUser {
    private String username;
    private int solvedProblems;
    private int totalProblems;

    public LeetCodeUser(String username, int solvedProblems, int totalProblems) {
        this.username = username;
        this.solvedProblems = solvedProblems;
        this.totalProblems = totalProblems;
    }

    public String getUsername() { return username; }
    public int getSolvedProblems() { return solvedProblems; }
    public int getTotalProblems() { return totalProblems; }
}