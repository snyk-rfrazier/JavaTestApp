package com.equifax.sast.TestApp.model;

public class CreatedUserResp {

    private String message;

    public CreatedUserResp(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
