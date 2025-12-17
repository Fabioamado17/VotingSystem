package com.votingsystem.gateway.service;

import com.votingsystem.voting.grpc.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VotingGrpcClient {

    private static final Logger logger = LoggerFactory.getLogger(VotingGrpcClient.class);

    @GrpcClient("voting-service")
    private VotingServiceGrpc.VotingServiceBlockingStub votingStub;

    public List<Candidate> getCandidates() {
        logger.info("Fetching candidates list");

        GetCandidatesRequest request = GetCandidatesRequest.newBuilder().build();

        try {
            GetCandidatesResponse response = votingStub.getCandidates(request);
            logger.info("Retrieved {} candidates", response.getCandidatesList().size());
            return response.getCandidatesList();
        } catch (Exception e) {
            logger.error("Error fetching candidates: {}", e.getMessage());
            throw new RuntimeException("Failed to get candidates", e);
        }
    }

    public VoteResponse vote(String votingCredential, int candidateId) {
        logger.info("Submitting vote - credential: {}, candidate: {}",
                votingCredential, candidateId);

        VoteRequest request = VoteRequest.newBuilder()
                .setVotingCredential(votingCredential)
                .setCandidateId(candidateId)
                .build();

        try {
            VoteResponse response = votingStub.vote(request);
            logger.info("Vote response - success: {}, message: {}",
                    response.getSuccess(), response.getMessage());
            return response;
        } catch (Exception e) {
            logger.error("Error submitting vote: {}", e.getMessage());
            throw new RuntimeException("Failed to submit vote", e);
        }
    }

    public List<CandidateResult> getResults() {
        logger.info("Fetching voting results");

        GetResultsRequest request = GetResultsRequest.newBuilder().build();

        try {
            GetResultsResponse response = votingStub.getResults(request);
            logger.info("Retrieved results for {} candidates",
                    response.getResultsList().size());
            return response.getResultsList();
        } catch (Exception e) {
            logger.error("Error fetching results: {}", e.getMessage());
            throw new RuntimeException("Failed to get results", e);
        }
    }
}
