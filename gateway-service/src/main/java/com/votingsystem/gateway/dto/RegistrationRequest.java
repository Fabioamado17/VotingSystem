package com.votingsystem.gateway.dto;

public class RegistrationRequest {
    private String citizenCardNumber;

    public RegistrationRequest() {}

    public RegistrationRequest(String citizenCardNumber) {
        this.citizenCardNumber = citizenCardNumber;
    }

    public String getCitizenCardNumber() {
        return citizenCardNumber;
    }

    public void setCitizenCardNumber(String citizenCardNumber) {
        this.citizenCardNumber = citizenCardNumber;
    }
}
