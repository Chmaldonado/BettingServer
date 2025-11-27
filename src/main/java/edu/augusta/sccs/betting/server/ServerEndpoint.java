package edu.augusta.sccs.betting.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.net.InetSocketAddress;

public class ServerEndpoint {

    private Server server;

    private void start() throws Exception {
        int port = 50055;

        // Explicitly bind to all interfaces (0.0.0.0)
        server = ServerBuilder.forPort(port)
                .addService(new BettingServiceImpl())
                .build()
                .start();

        System.out.println("✔ Betting gRPC server started on port " + port);
        System.out.println("  Listening on: 0.0.0.0:" + port);
        System.out.println("  Server is ready to accept connections");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n⚠ Shutting down gRPC server...");
            ServerEndpoint.this.stop();
            System.out.println("✔ Server shut down successfully");
        }));
    }

    private void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    private void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws Exception {
        ServerEndpoint endpoint = new ServerEndpoint();
        endpoint.start();
        endpoint.blockUntilShutdown();
    }
}