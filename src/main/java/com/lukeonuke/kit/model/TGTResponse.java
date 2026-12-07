package com.lukeonuke.kit.model;

public class TGTResponse {
    public byte[] tgt;
    public byte[] sa_ct;

    public TGTResponse(byte[] tgt, byte[] sa_ct) {
        this.tgt = tgt;
        this.sa_ct = sa_ct;
    }

    public TGTResponse() {
    }
}
