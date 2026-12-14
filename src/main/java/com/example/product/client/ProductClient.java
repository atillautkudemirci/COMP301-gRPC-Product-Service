
package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductRequest;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductServiceGrpc;
import com.google.protobuf.InvalidProtocolBufferException;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

public class ProductClient {

    public static void main(String[] args)
            throws InterruptedException, InvalidProtocolBufferException {

        boolean deadlineTest =
                Arrays.asList(args).contains("--deadline-test");

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        ProductServiceGrpc.ProductServiceBlockingStub stub =
                ProductServiceGrpc.newBlockingStub(channel);

        try {

            System.out.println("=== GET PRODUCT ===");

            int[] productIds = {101, 103, 104};

            for (int id : productIds) {
                ProductRequest request = ProductRequest.newBuilder()
                        .setProductId(id)
                        .build();

                Product product = stub.getProduct(request);
                printProduct(product);
            }

            System.out.println("\n=== AVAILABLE PRODUCTS ===");

            ProductListResponse response =
                    stub.getAvailableProducts(
                            ProductListRequest.getDefaultInstance());

            for (Product product : response.getProductsList()) {
                printProduct(product);
            }

            System.out.println("\n=== NOT_FOUND TEST ===");

            try {
                stub.getProduct(ProductRequest.newBuilder()
                        .setProductId(999)
                        .build());

                System.out.println("Test failed: expected NOT_FOUND");

            } catch (StatusRuntimeException e) {

                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("Test passed: NOT_FOUND");
                    System.out.println(e.getStatus().getDescription());
                } else {
                    throw e;
                }
            }

            System.out.println("\n=== DEADLINE TEST ===");

            try {
                Product product = stub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder()
                                .setProductId(107)
                                .build());

                if (deadlineTest) {
                    System.out.println(
                            "Test failed: expected DEADLINE_EXCEEDED");
                } else {
                    System.out.println(
                            "Response received within deadline.");
                    printProduct(product);
                }

            } catch (StatusRuntimeException e) {

                if (e.getStatus().getCode()
                        == Status.Code.DEADLINE_EXCEEDED) {
                    if (deadlineTest) {
                        System.out.println(
                                "Test passed: DEADLINE_EXCEEDED");
                    } else {
                        System.out.println(
                                "Unexpected deadline expiration.");
                    }
                } else {
                    throw e;
                }
            }

            System.out.println("\n=== SERVER STREAMING ===");

            try {
                Iterator<Product> products = stub.streamProducts(
                        ProductListRequest.getDefaultInstance());

                while (products.hasNext()) {
                    Product product = products.next();
                    System.out.println("Streamed product received:");
                    printProduct(product);
                }

                System.out.println("Streaming completed successfully.");

            } catch (StatusRuntimeException e) {
                System.out.println("Streaming error: " + e.getStatus());
            }

            System.out.println(
                    "\n=== SERIALIZATION AND DESERIALIZATION ===");

            ProductRequest request = ProductRequest.newBuilder()
                    .setProductId(150)
                    .build();

            byte[] data = request.toByteArray();

            System.out.println("Original Product ID: "
                    + request.getProductId());

            System.out.print("Hexadecimal: ");

            for (byte value : data) {
                System.out.printf("%02X ", value & 0xFF);
            }

            System.out.println();

            ProductRequest decodedRequest =
                    ProductRequest.parseFrom(data);

            System.out.println("Decoded Product ID: "
                    + decodedRequest.getProductId());

            if (decodedRequest.getProductId() == 150) {
                System.out.println("Serialization test passed.");
            } else {
                System.out.println("Serialization test failed.");
            }

        } finally {
            channel.shutdown();

            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }
    }

    private static void printProduct(Product product) {

        System.out.println("ID: " + product.getProductId());
        System.out.println("Name: " + product.getName());
        System.out.println("Description: " + product.getDescription());
        System.out.println("Price: " + product.getPrice());
        System.out.println("Available: " + product.getAvailable());
        System.out.println("Category: " + product.getCategory());
        System.out.println("Rating: " + product.getRating());
        System.out.println("----------------------------");
    }
}
