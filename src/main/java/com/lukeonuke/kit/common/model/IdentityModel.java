package com.lukeonuke.kit.common.model;

import lombok.Getter;

import java.time.Instant;

public class IdentityModel {
    @Getter
    private String userName;
    @Getter
    private Instant issueTime;
    @Getter
    private Instant validUntil;
    @Getter
    private byte[] sa;

    public IdentityModel(String userName, Instant issueTime, Instant validUntil, byte[] sa) {
        this.userName = userName;
        this.issueTime = issueTime;
        this.validUntil = validUntil;
        this.sa = sa;
    }

    public IdentityModel() {
    }
}
