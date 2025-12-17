package com.votingsystem.gateway.dto;

public class RegistrationResponse {
    private boolean eligible;
    private String votingCredential;

    public RegistrationResponse() {}

    public RegistrationResponse(boolean eligible, String votingCredential) {
        this.eligible = eligible;
        this.votingCredential = votingCredential;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public String getVotingCredential() {
        return votingCredential;
    }

    public void setVotingCredential(String votingCredential) {
        this.votingCredential = votingCredential;
    }
}
