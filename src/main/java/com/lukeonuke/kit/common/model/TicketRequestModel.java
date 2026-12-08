package com.lukeonuke.kit.common.model;

public class TicketRequestModel extends SignedMessage{
    public byte[] challengeResponse;
    public String targetUsername;
    public byte[] tgt;

    public TicketRequestModel(byte[] challengeResponse, String targetUsername, byte[] tgt) {
        this.challengeResponse = challengeResponse;
        this.targetUsername = targetUsername;
        this.tgt = tgt;
    }

    public TicketRequestModel() {
    }

    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                challengeResponse,
                utf8(targetUsername),
                tgt
        };
    }
}
