package com.votingsystem.gateway.dto;

public class VoteRequest {
    private String votingCredential;
    private int candidateId;

    public VoteRequest() {}

    public VoteRequest(String votingCredential, int candidateId) {
        this.votingCredential = votingCredential;
        this.candidateId = candidateId;
    }

    public String getVotingCredential() {
        return votingCredential;
    }

    public void setVotingCredential(String votingCredential) {
        this.votingCredential = votingCredential;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }
}
