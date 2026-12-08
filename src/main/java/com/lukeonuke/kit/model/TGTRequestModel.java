package com.lukeonuke.kit.model;

public class TGTRequestModel extends SignedMessage implements RequestInterface {
    public byte[] encryptedTimestamp;
    public String userName;

    public TGTRequestModel(String userName, byte[] passwordHash) {
        this.userName = userName;
        this.encryptedTimestamp = passwordHash;
    }

    public TGTRequestModel() {
    }

    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                encryptedTimestamp,
                utf8(userName)
        };
    }
}
