package dev.nkaljo.spring_boot_41.lazyconnection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

	@Mock
	SlowRemoteClient slowRemoteClient;

	@Mock
	CustomerRepository customerRepository;

	@InjectMocks
	RegistrationService registrationService;

	@Test
	void registerSavesCustomerWithNameFromRemoteClient() {
		given(slowRemoteClient.fetchName(1L)).willReturn("Leanne Graham");
		given(customerRepository.save(new Customer(1L, "Leanne Graham")))
				.willReturn(new Customer(1L, "Leanne Graham"));

		Customer result = registrationService.register(1L);

		assertThat(result).isEqualTo(new Customer(1L, "Leanne Graham"));
		verify(customerRepository).save(new Customer(1L, "Leanne Graham"));
	}

	@Test
	void registerReturnsWhatRepositorySaved() {
		given(slowRemoteClient.fetchName(7L)).willReturn("Kurtis Weissnat");
		Customer persisted = new Customer(42L, "Kurtis Weissnat");
		given(customerRepository.save(any(Customer.class))).willReturn(persisted);

		assertThat(registrationService.register(7L)).isSameAs(persisted);
	}

	@Test
	void registerDoesNotSaveWhenRemoteClientFails() {
		given(slowRemoteClient.fetchName(3L)).willThrow(new IllegalStateException("remote down"));

		assertThatThrownBy(() -> registrationService.register(3L))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("remote down");
		verify(customerRepository, never()).save(any());
	}

}
