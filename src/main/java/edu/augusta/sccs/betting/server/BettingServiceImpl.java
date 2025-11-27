package edu.augusta.sccs.betting.server;

import edu.augusta.sccs.betting.BettingServiceGrpc;
import edu.augusta.sccs.betting.BetSelection;
import edu.augusta.sccs.betting.GetBetStatusRequest;
import edu.augusta.sccs.betting.GetBetStatusResponse;
import edu.augusta.sccs.betting.OddsRequest;
import edu.augusta.sccs.betting.OddsUpdate;
import edu.augusta.sccs.betting.PlaceBetRequest;
import edu.augusta.sccs.betting.PlaceBetResponse;
import io.grpc.stub.StreamObserver;

public class BettingServiceImpl extends BettingServiceGrpc.BettingServiceImplBase {

    @Override
    public void streamOdds(OddsRequest request, StreamObserver<OddsUpdate> responseObserver) {
        System.out.println("streamOdds called for event: " + request.getEventId());

        // Return mock odds - send one update then complete
        OddsUpdate response = OddsUpdate.newBuilder()
                .setEventId(request.getEventId())
                .setHomeOdds(2.5)
                .setAwayOdds(3.0)
                .setDrawOdds(3.2)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void placeBet(PlaceBetRequest request, StreamObserver<PlaceBetResponse> responseObserver) {
        System.out.println("placeBet called:");
        System.out.println("  User: " + request.getUserId());
        System.out.println("  Event: " + request.getEventId());
        System.out.println("  Amount: $" + (request.getAmountCents() / 100.0));
        System.out.println("  Selection: " + request.getSelection());
        System.out.println("  Idempotency Key: " + request.getIdempotencyKey());

        // Return mock response
        PlaceBetResponse response = PlaceBetResponse.newBuilder()
                .setBetId("bet_" + System.currentTimeMillis())
                .setStatus("ACCEPTED")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getBetStatus(GetBetStatusRequest request, StreamObserver<GetBetStatusResponse> responseObserver) {
        System.out.println("getBetStatus called for bet: " + request.getBetId());

        // Return mock status
        GetBetStatusResponse response = GetBetStatusResponse.newBuilder()
                .setBetId(request.getBetId())
                .setStatus("PENDING")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}