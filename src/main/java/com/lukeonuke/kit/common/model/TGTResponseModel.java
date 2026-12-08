package com.lukeonuke.kit.common.model;

public class TGTResponseModel extends SignedMessage{
    public byte[] tgt;
    public byte[] sa_ct;

    public TGTResponseModel(byte[] tgt, byte[] sa_ct) {
        this.tgt = tgt;
        this.sa_ct = sa_ct;
    }

    public TGTResponseModel() {
    }

    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                tgt,
                sa_ct
        };
    }
}
