package com.lukeonuke.kit.model;

public class TicketRequestModel {
    public byte[] challengeResponse;
    public String username;
    public String targetUsername;
    public byte[] tgt;

    public TicketRequestModel(byte[] challengeResponse, String username, String targetUsername, byte[] tgt) {
        this.challengeResponse = challengeResponse;
        this.username = username;
        this.targetUsername = targetUsername;
        this.tgt = tgt;
    }

    public TicketRequestModel() {
    }
}
