package com.votingsystem.gateway.service;

import com.votingsystem.registration.grpc.VoterRegistrationServiceGrpc;
import com.votingsystem.registration.grpc.VoterRequest;
import com.votingsystem.registration.grpc.VoterResponse;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RegistrationGrpcClient {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationGrpcClient.class);

    @GrpcClient("registration-service")
    private VoterRegistrationServiceGrpc.VoterRegistrationServiceBlockingStub registrationStub;

    public VoterResponse issueVotingCredential(String citizenCardNumber) {
        logger.info("Requesting voting credential for citizen card: {}", citizenCardNumber);

        VoterRequest request = VoterRequest.newBuilder()
                .setCitizenCardNumber(citizenCardNumber)
                .build();

        try {
            VoterResponse response = registrationStub.issueVotingCredential(request);
            logger.info("Received credential: {} (eligible: {})",
                    response.getVotingCredential(), response.getIsEligible());
            return response;
        } catch (Exception e) {
            logger.error("Error calling Registration Service: {}", e.getMessage());
            throw new RuntimeException("Failed to issue voting credential", e);
        }
    }
}
