package com.saveetha.p2p;

public class GitHubUser {
    private String name;
    private String bio;
    private int publicRepos;

    public GitHubUser(String name, String bio, int publicRepos) {
        this.name = name;
        this.bio = bio;
        this.publicRepos = publicRepos;
    }

    public String getName() { return name; }
    public String getBio() { return bio; }
    public int getPublicRepos() { return publicRepos; }
}