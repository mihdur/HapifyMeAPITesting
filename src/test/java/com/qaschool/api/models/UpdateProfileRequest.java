package com.qaschool.api.models;

public class UpdateProfileRequest {

    private String first_name;

    public UpdateProfileRequest(String first_name) {
        this.first_name = first_name;
    }

    public String getFirst_name() {
        return first_name;
    }
}
