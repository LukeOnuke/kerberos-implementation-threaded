package com.lukeonuke.kit.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tools.jackson.databind.ObjectMapper;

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

    public RequestModel(Object req, RequestType type){
        final ObjectMapper om = new ObjectMapper();
        this.requestType = type;
        this.requestBody = om.writeValueAsString(req);
    }
}