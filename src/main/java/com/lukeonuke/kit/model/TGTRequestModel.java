package com.lukeonuke.kit.model;

public class TGTRequestModel implements RequestInterface{
    public byte[] passwordHash;
    public String userName;

    public TGTRequestModel(String userName, byte[] passwordHash) {
        this.userName = userName;
        this.passwordHash = passwordHash;
    }

    public TGTRequestModel() {
    }
}
