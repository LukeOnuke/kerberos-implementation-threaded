package com.lukeonuke.kit.common.model;

public class TGTRequestModel extends SignedMessage {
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
