package com.lukeonuke.kit.server.model;

public class UserModel {
    private String username;
    private byte[] passwordHash;

    public UserModel(String username, byte[] passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public byte[] getPasswordHash() {
        return passwordHash;
    }
}
