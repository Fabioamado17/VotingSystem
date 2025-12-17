package com.votingsystem.gateway.controller;

import com.votingsystem.gateway.dto.*;
import com.votingsystem.gateway.service.RegistrationGrpcClient;
import com.votingsystem.gateway.service.VotingGrpcClient;
import com.votingsystem.registration.grpc.VoterResponse;
import com.votingsystem.voting.grpc.Candidate;
import com.votingsystem.voting.grpc.CandidateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VotingController {

    private static final Logger logger = LoggerFactory.getLogger(VotingController.class);

    private final RegistrationGrpcClient registrationClient;
    private final VotingGrpcClient votingClient;

    public VotingController(RegistrationGrpcClient registrationClient,
                            VotingGrpcClient votingClient) {
        this.registrationClient = registrationClient;
        this.votingClient = votingClient;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @RequestBody RegistrationRequest request) {
        logger.info("POST /api/register - citizenCardNumber: {}",
                request.getCitizenCardNumber());

        try {
            VoterResponse grpcResponse = registrationClient.issueVotingCredential(
                    request.getCitizenCardNumber());

            RegistrationResponse response = new RegistrationResponse(
                    grpcResponse.getIsEligible(),
                    grpcResponse.getVotingCredential()
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error in registration: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/candidates")
    public ResponseEntity<List<CandidateDto>> getCandidates() {
        logger.info("GET /api/candidates");

        try {
            List<Candidate> grpcCandidates = votingClient.getCandidates();

            List<CandidateDto> candidates = grpcCandidates.stream()
                    .map(c -> new CandidateDto(c.getId(), c.getName()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(candidates);
        } catch (Exception e) {
            logger.error("Error fetching candidates: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/vote")
    public ResponseEntity<VoteResponse> vote(@RequestBody VoteRequest request) {
        logger.info("POST /api/vote - credential: {}, candidateId: {}",
                request.getVotingCredential(), request.getCandidateId());

        try {
            com.votingsystem.voting.grpc.VoteResponse grpcResponse =
                    votingClient.vote(request.getVotingCredential(), request.getCandidateId());

            VoteResponse response = new VoteResponse(
                    grpcResponse.getSuccess(),
                    grpcResponse.getMessage()
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error submitting vote: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/results")
    public ResponseEntity<List<CandidateResultDto>> getResults() {
        logger.info("GET /api/results");

        try {
            List<CandidateResult> grpcResults = votingClient.getResults();

            List<CandidateResultDto> results = grpcResults.stream()
                    .map(r -> new CandidateResultDto(r.getId(), r.getName(), r.getVotes()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Error fetching results: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
