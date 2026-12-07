package com.lukeonuke.kit.model;

public class TicketResponseModel {
    public byte[] serviceTicket;
    public byte[] k_ab;

    public TicketResponseModel(byte[] serviceTicket, byte[] k_ab) {
        this.serviceTicket = serviceTicket;
        this.k_ab = k_ab;
    }

    public TicketResponseModel() {

    }
}
