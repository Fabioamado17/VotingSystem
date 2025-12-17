package com.votingsystem.registration.service;

import com.votingsystem.registration.grpc.VoterRegistrationServiceGrpc;
import com.votingsystem.registration.grpc.VoterRequest;
import com.votingsystem.registration.grpc.VoterResponse;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;

@GrpcService
public class VoterRegistrationServiceImpl extends VoterRegistrationServiceGrpc.VoterRegistrationServiceImplBase {

    private static final Logger logger = LoggerFactory.getLogger(VoterRegistrationServiceImpl.class);
    private static final SecureRandom random = new SecureRandom();

    // As 3 credenciais válidas usadas pelo Serviço de Votação
    private static final String[] VALID_CREDENTIALS = {
            "CRED-ABC-123",
            "CRED-DEF-456",
            "CRED-GHI-789"
    };

    @Override
    public void issueVotingCredential(VoterRequest request, StreamObserver<VoterResponse> responseObserver) {
        String credential;

        // Gerar número aleatório entre 0 e 1
        double p = random.nextDouble();

        if (p < 0.30) {
            // 30% das vezes → enviar credencial inválida
            credential = generateInvalidCredential();
            logger.info(">> Enviada credencial **inválida** para teste.");
        } else {
            // 70% das vezes → credencial válida
            credential = pickValidCredential();
            logger.info(">> Enviada credencial válida.");
        }

        VoterResponse response = VoterResponse.newBuilder()
                .setIsEligible(true)
                .setVotingCredential(credential)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private String pickValidCredential() {
        int idx = random.nextInt(VALID_CREDENTIALS.length);
        return VALID_CREDENTIALS[idx];
    }

    private String generateInvalidCredential() {
        // Gera uma credencial aleatória que não coincide com a lista válida
        byte[] bytes = new byte[6];
        random.nextBytes(bytes);
        StringBuilder sb = new StringBuilder("INVALID-");
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
