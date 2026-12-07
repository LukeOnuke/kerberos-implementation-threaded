package com.lukeonuke.kit.handler;

import java.security.NoSuchAlgorithmException;

public interface ServerRequestHandler<Request, Response> {
    public Response handle(Request request) throws Exception;
}
