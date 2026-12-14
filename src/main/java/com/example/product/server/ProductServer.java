
package com.example.product.server;

import com.example.product.repository.ProductRepository;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;

import java.net.InetSocketAddress;
import java.util.Arrays;

public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {

        boolean deadlineTest =
                Arrays.asList(args).contains("--deadline-test");

        ProductRepository repository = new ProductRepository();

        ProductServiceImpl service =
                new ProductServiceImpl(repository, deadlineTest);

        Server server = NettyServerBuilder
                .forAddress(new InetSocketAddress("localhost", PORT))
                .addService(service)
                .build()
                .start();

        System.out.println("Product Server started on localhost:" + PORT);
        System.out.println("Deadline test mode: " + deadlineTest);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down Product Server...");
            server.shutdown();
        }));

        server.awaitTermination();
    }
}
