package com.lukeonuke.kit.common.model;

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
        MAILBOX
    }
    RequestType requestType;
    String requestBody;
}