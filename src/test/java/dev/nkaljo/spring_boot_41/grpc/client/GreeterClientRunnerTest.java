package dev.nkaljo.spring_boot_41.grpc.client;

import dev.nkaljo.greeter.GreeterGrpc;
import dev.nkaljo.greeter.HelloReply;
import dev.nkaljo.greeter.HelloRequest;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(OutputCaptureExtension.class)
class GreeterClientRunnerTest {

	private final List<String> receivedNames = new CopyOnWriteArrayList<>();

	private Server server;

	private ManagedChannel channel;

	@AfterEach
	void tearDown() {
		channel.shutdownNow();
		server.shutdownNow();
	}

	@Test
	void runSendsGreetingAndPrintsReply(CapturedOutput output) throws Exception {
		GreeterClientRunner runner = new GreeterClientRunner(stubFor(new GreeterGrpc.GreeterImplBase() {
			@Override
			public void sayHello(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
				receivedNames.add(request.getName());
				responseObserver.onNext(HelloReply.newBuilder().setMessage("Hi " + request.getName()).build());
				responseObserver.onCompleted();
			}
		}));

		runner.run();

		assertThat(receivedNames).containsExactly("Kaljo");
		assertThat(output).contains("Received from gRPC server: Hi Kaljo");
	}

	@Test
	void runPropagatesServerError() throws Exception {
		GreeterClientRunner runner = new GreeterClientRunner(stubFor(new GreeterGrpc.GreeterImplBase() {
			@Override
			public void sayHello(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
				responseObserver.onError(Status.UNAVAILABLE.withDescription("server down").asRuntimeException());
			}
		}));

		assertThatThrownBy(runner::run)
				.isInstanceOfSatisfying(StatusRuntimeException.class,
						ex -> assertThat(ex.getStatus().getCode()).isEqualTo(Status.Code.UNAVAILABLE));
	}

	private GreeterGrpc.GreeterBlockingStub stubFor(GreeterGrpc.GreeterImplBase service) throws Exception {
		String name = InProcessServerBuilder.generateName();
		server = InProcessServerBuilder.forName(name).directExecutor().addService(service).build().start();
		channel = InProcessChannelBuilder.forName(name).directExecutor().build();
		return GreeterGrpc.newBlockingStub(channel);
	}

}
