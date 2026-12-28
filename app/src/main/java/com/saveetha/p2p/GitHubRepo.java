package com.saveetha.p2p;


public class GitHubRepo {
    private String name;
    private String description;

    public GitHubRepo(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
