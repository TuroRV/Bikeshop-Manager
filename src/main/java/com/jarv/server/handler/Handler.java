package com.jarv.server.handler;

import com.jarv.protocol.Request;
import com.jarv.protocol.Response;

public interface Handler {
    Response handle(Request request);
}
