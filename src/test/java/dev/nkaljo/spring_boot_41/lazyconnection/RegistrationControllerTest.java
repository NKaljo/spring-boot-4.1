package dev.nkaljo.spring_boot_41.lazyconnection;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

@WebMvcTest(RegistrationController.class)
class RegistrationControllerTest {

	@Autowired
	MockMvcTester mvc;

	@MockitoBean
	RegistrationService registrationService;

	@Test
	void registerReturnsCustomerAsJson() {
		given(registrationService.register(1L)).willReturn(new Customer(1L, "Leanne Graham"));

		assertThat(mvc.get().uri("/register/{userId}", 1))
				.hasStatusOk()
				.bodyJson()
				.isLenientlyEqualTo("""
						{"id": 1, "name": "Leanne Graham"}
						""");
	}

	@Test
	void registerRejectsNonNumericUserId() {
		assertThat(mvc.get().uri("/register/abc")).hasStatus(HttpStatus.BAD_REQUEST);
		verifyNoInteractions(registrationService);
	}

	@Test
	void registerPropagatesServiceFailureAsServerError() {
		given(registrationService.register(anyLong())).willThrow(new IllegalStateException("boom"));

		assertThat(mvc.get().uri("/register/{userId}", 5))
				.hasFailed()
				.failure()
				.rootCause()
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("boom");
	}

}
