
package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductRequest;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;

import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.Optional;

public class ProductServiceImpl
        extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;
    private final boolean deadlineTest;

    public ProductServiceImpl(ProductRepository repository,
                              boolean deadlineTest) {
        this.repository = repository;
        this.deadlineTest = deadlineTest;
    }

    @Override
    public void getProduct(ProductRequest request,
                           StreamObserver<Product> responseObserver) {

        if (deadlineTest && request.getProductId() == 107) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                responseObserver.onError(
                        Status.CANCELLED.asRuntimeException());
                return;
            }

            if (Context.current().isCancelled()) {
                return;
            }
        }

        Optional<Product> product =
                repository.findById(request.getProductId());

        if (product.isPresent()) {
            responseObserver.onNext(product.get());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription("Product not found: "
                                    + request.getProductId())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void getAvailableProducts(
            ProductListRequest request,
            StreamObserver<ProductListResponse> responseObserver) {

        ProductListResponse response =
                ProductListResponse.newBuilder()
                        .addAllProducts(repository.findAvailable())
                        .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void streamProducts(
            ProductListRequest request,
            StreamObserver<Product> responseObserver) {

        try {
            for (Product product : repository.findAvailable()) {
                responseObserver.onNext(product);
            }

            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Streaming failed")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}
