package dev.nkaljo.spring_boot_41;

import org.junit.jupiter.api.Test;
import org.springframework.boot.grpc.test.autoconfigure.AutoConfigureTestGrpcTransport;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
@AutoConfigureTestGrpcTransport
class ApplicationTests {

	@Test
	void contextLoads() {
	}

}
