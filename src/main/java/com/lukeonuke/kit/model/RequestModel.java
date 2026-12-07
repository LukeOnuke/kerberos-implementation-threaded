package com.lukeonuke.kit.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tools.jackson.databind.util.JSONWrappedObject;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class RequestModel {
    public enum RequestType{
        AS,
        TGS
    }
    RequestType requestType;
    String requestBody;
}
