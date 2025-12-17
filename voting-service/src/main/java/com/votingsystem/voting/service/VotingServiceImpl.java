package com.votingsystem.voting.service;

import com.votingsystem.voting.grpc.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@GrpcService
public class VotingServiceImpl extends VotingServiceGrpc.VotingServiceImplBase {

    private static final Logger logger = LoggerFactory.getLogger(VotingServiceImpl.class);

    // Lista fixa de candidatos
    private static final List<Candidate> CANDIDATES = Arrays.asList(
            Candidate.newBuilder().setId(1).setName("Candidato A").build(),
            Candidate.newBuilder().setId(2).setName("Candidato B").build(),
            Candidate.newBuilder().setId(3).setName("Candidato C").build()
    );

    // Três credenciais válidas (mock)
    private static final Set<String> VALID_CREDENTIALS = new HashSet<>(Arrays.asList(
            "CRED-ABC-123",
            "CRED-DEF-456",
            "CRED-GHI-789"
    ));

    // Contagem de votos em memória: candidateId -> nº de votos
    private final Map<Integer, Integer> voteCounts = new ConcurrentHashMap<>();

    @Override
    public void getCandidates(GetCandidatesRequest request, StreamObserver<GetCandidatesResponse> responseObserver) {
        GetCandidatesResponse response = GetCandidatesResponse.newBuilder()
                .addAllCandidates(CANDIDATES)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void vote(VoteRequest request, StreamObserver<VoteResponse> responseObserver) {
        String credential = request.getVotingCredential();
        int candidateId = request.getCandidateId();

        // 1. Validar credencial
        if (!VALID_CREDENTIALS.contains(credential)) {
            VoteResponse response = VoteResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Credencial de voto inválida ou não autorizada.")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            return;
        }

        // 2. Validar candidato
        Candidate candidate = CANDIDATES.stream()
                .filter(c -> c.getId() == candidateId)
                .findFirst()
                .orElse(null);

        if (candidate == null) {
            VoteResponse response = VoteResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Candidato inexistente.")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            return;
        }

        // 3. Atualizar contagem de votos em memória
        voteCounts.merge(candidateId, 1, Integer::sum);

        logger.info("Voto registado para o candidato ID {}: {}", candidateId, candidate.getName());

        VoteResponse response = VoteResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Voto registado para o " + candidate.getName() + ".")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getResults(GetResultsRequest request, StreamObserver<GetResultsResponse> responseObserver) {
        GetResultsResponse.Builder responseBuilder = GetResultsResponse.newBuilder();

        for (Candidate candidate : CANDIDATES) {
            int votes = voteCounts.getOrDefault(candidate.getId(), 0);

            CandidateResult result = CandidateResult.newBuilder()
                    .setId(candidate.getId())
                    .setName(candidate.getName())
                    .setVotes(votes)
                    .build();

            responseBuilder.addResults(result);
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
}
