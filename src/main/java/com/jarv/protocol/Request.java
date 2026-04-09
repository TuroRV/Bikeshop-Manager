package com.jarv.protocol;

import java.io.Serializable;

public class Request implements Serializable {

    private final Operation operation;
    private final Object data;

    public Request(Operation operation, Object data) {
        this.operation = operation;
        this.data = data;
    }

    public Operation getOperation() {
        return operation;
    }

    public Object getData() {
        return data;
    }
}
