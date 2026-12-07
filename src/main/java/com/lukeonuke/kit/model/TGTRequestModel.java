package com.lukeonuke.kit.model;

public class TGTRequestModel implements RequestInterface{
    public byte[] encryptedTimestamp;
    public String userName;

    public TGTRequestModel(String userName, byte[] passwordHash) {
        this.userName = userName;
        this.encryptedTimestamp = passwordHash;
    }

    public TGTRequestModel() {
    }
}
