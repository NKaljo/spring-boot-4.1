package dev.nkaljo.spring_boot_41.grpc.client;

import dev.nkaljo.greeter.GreeterGrpc;
import dev.nkaljo.greeter.HelloReply;
import dev.nkaljo.greeter.HelloRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.stereotype.Component;

@Component
@ImportGrpcClients(target = "greeter", types = GreeterGrpc.GreeterBlockingStub.class)
public class GreeterClientRunner implements CommandLineRunner {

    private final GreeterGrpc.GreeterBlockingStub greeterBlockingStub;

    public GreeterClientRunner(GreeterGrpc.GreeterBlockingStub greeterBlockingStub) {
        this.greeterBlockingStub = greeterBlockingStub;
    }

    @Override
    public void run(String... args) {
        HelloRequest request = HelloRequest.newBuilder().setName("Kaljo").build();

        HelloReply reply = greeterBlockingStub.sayHello(request);
        System.out.println("Received from gRPC server: " + reply.getMessage());
    }
}
