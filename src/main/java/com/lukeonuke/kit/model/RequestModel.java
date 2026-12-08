package com.lukeonuke.kit.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Getter
@AllArgsConstructor
public class RequestModel {
    public enum RequestType{
        KERBEROS_AS, // Authentification service
        KERBEROS_TGS, // Ticket granting service
        MAILBOX_ADD,
        MAILBOX_READ
    }
    RequestType requestType;
    String requestBody;
}