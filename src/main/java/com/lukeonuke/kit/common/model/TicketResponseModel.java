package com.lukeonuke.kit.common.model;

public class TicketResponseModel extends SignedMessage{
    public byte[] serviceTicket;
    public byte[] k_ab;

    public TicketResponseModel(byte[] serviceTicket, byte[] k_ab) {
        this.serviceTicket = serviceTicket;
        this.k_ab = k_ab;
    }

    public TicketResponseModel() {

    }

    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                serviceTicket,
                k_ab
        };
    }
}
