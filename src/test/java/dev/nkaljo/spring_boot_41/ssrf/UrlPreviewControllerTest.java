package dev.nkaljo.spring_boot_41.ssrf;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jdbc.autoconfigure.DataJdbcRepositoriesAutoConfiguration;
import org.springframework.boot.grpc.client.autoconfigure.GrpcClientAutoConfiguration;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the preview endpoint on a real port and points it back at the application's own
 * {@code /internal/secrets}, equivalent to:
 * <pre>
 * curl -i "http://localhost:8080/api/preview?url=http://localhost:8080/internal/secrets"
 * </pre>
 */
class UrlPreviewControllerTest {

	@Nested
	@SpringBootTest(classes = { PreviewApp.class, HttpClientConfig.class },
			webEnvironment = WebEnvironment.RANDOM_PORT, properties = "spring.http.clients.connect-timeout=2s")
	@AutoConfigureRestTestClient
	class WithSsrfProtection {

		@Autowired
		RestTestClient client;

		@LocalServerPort
		int port;

		@Test
		void previewOfInternalSecretsIsForbidden() {
			client.get()
					.uri("/api/preview?url={url}", "http://localhost:" + port + "/internal/secrets")
					.exchange()
					.expectStatus().isForbidden()
					.expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
					.expectBody()
					.jsonPath("$.status").isEqualTo(HttpStatus.FORBIDDEN.value())
					.jsonPath("$.title").isEqualTo("Destination blocked")
					.jsonPath("$.detail").value(String.class, value -> assertThat(value).contains("localhost"))
					.jsonPath("$.bodyPreview").doesNotExist();
		}

		@ParameterizedTest(name = "{0}: {1}")
		@CsvSource({
				"IPv4 loopback, 127.0.0.1",
				"IPv6 loopback, [::1]",
				"private network, 10.0.0.1",
				"cloud metadata, 169.254.169.254"
		})
		void previewOfInternalAddressIsForbidden(String description, String host) {
			client.get()
					.uri("/api/preview?url={url}", "http://" + host + ":" + port + "/internal/secrets")
					.exchange()
					.expectStatus().isForbidden()
					.expectBody()
					.jsonPath("$.title").isEqualTo("Destination blocked");
		}

		/** Calls the real site, so it needs internet access. */
		@Test
		void previewOfExternalAddressIsAllowed() {
			String url = "https://start.spring.io/";

			client.get()
					.uri("/api/preview?url={url}", url)
					.exchange()
					.expectStatus().isOk()
					.expectBody()
					.jsonPath("$.url").isEqualTo(url)
					.jsonPath("$.status").isEqualTo(HttpStatus.OK.value())
					.jsonPath("$.bodyPreview").value(String.class, body -> assertThat(body).isNotBlank());
		}

	}

	/**
	 * Control case: the same request without {@link HttpClientConfig} leaks the secrets,
	 * proving that the filter is what blocks it above.
	 */
	@Nested
	@SpringBootTest(classes = PreviewApp.class, webEnvironment = WebEnvironment.RANDOM_PORT)
	@AutoConfigureRestTestClient
	class WithoutSsrfProtection {

		@Autowired
		RestTestClient client;

		@LocalServerPort
		int port;

		@Test
		void previewLeaksInternalSecrets() {
			String url = "http://localhost:" + port + "/internal/secrets";

			client.get()
					.uri("/api/preview?url={url}", url)
					.exchange()
					.expectStatus().isOk()
					.expectBody()
					.jsonPath("$.url").isEqualTo(url)
					.jsonPath("$.status").isEqualTo(HttpStatus.OK.value())
					.jsonPath("$.contentType").isEqualTo("application/json")
					.jsonPath("$.bodyPreview").value(String.class, value -> assertThat(value).contains("\"secret1\":\"value1\""));
		}

	}

	/** Only the SSRF demo: no database or gRPC server needed. */
	@EnableAutoConfiguration(exclude = { DataSourceAutoConfiguration.class,
			DataJdbcRepositoriesAutoConfiguration.class, GrpcServerAutoConfiguration.class,
			GrpcClientAutoConfiguration.class })
	@Import({ UrlPreviewController.class, InternalSecretsController.class, SsrfExceptionHandler.class })
	static class PreviewApp {

	}

}
