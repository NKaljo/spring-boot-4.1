package dev.nkaljo.spring_boot_41.grpc.server;

import dev.nkaljo.greeter.GreeterGrpc;
import dev.nkaljo.greeter.HelloReply;
import dev.nkaljo.greeter.HelloRequest;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class GreeterServiceTest {

	private final GreeterService greeterService = new GreeterService();

	private Server server;

	private ManagedChannel channel;

	@AfterEach
	void tearDown() {
		if (channel != null) {
			channel.shutdownNow();
		}
		if (server != null) {
			server.shutdownNow();
		}
	}

	@Test
	@SuppressWarnings("unchecked")
	void sayHelloSendsSingleReplyThenCompletes() {
		StreamObserver<HelloReply> observer = mock(StreamObserver.class);

		greeterService.sayHello(HelloRequest.newBuilder().setName("Kaljo").build(), observer);

		ArgumentCaptor<HelloReply> reply = ArgumentCaptor.forClass(HelloReply.class);
		InOrder inOrder = inOrder(observer);
		inOrder.verify(observer).onNext(reply.capture());
		inOrder.verify(observer).onCompleted();
		verify(observer, never()).onError(any());
		assertThat(reply.getValue().getMessage()).isEqualTo("Hello Kaljo");
	}

	@Test
	void sayHelloOverInProcessTransport() throws Exception {
		String name = InProcessServerBuilder.generateName();
		server = InProcessServerBuilder.forName(name).directExecutor().addService(greeterService).build().start();
		channel = InProcessChannelBuilder.forName(name).directExecutor().build();

		HelloReply reply = GreeterGrpc.newBlockingStub(channel)
				.sayHello(HelloRequest.newBuilder().setName("Dan Vega").build());

		assertThat(reply.getMessage()).isEqualTo("Hello Dan Vega");
	}

	@Test
	void sayHelloWithEmptyName() throws Exception {
		String name = InProcessServerBuilder.generateName();
		server = InProcessServerBuilder.forName(name).directExecutor().addService(greeterService).build().start();
		channel = InProcessChannelBuilder.forName(name).directExecutor().build();

		HelloReply reply = GreeterGrpc.newBlockingStub(channel).sayHello(HelloRequest.getDefaultInstance());

		assertThat(reply.getMessage()).isEqualTo("Hello ");
	}

}
