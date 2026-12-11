package dev.nkaljo.spring_boot_41.lazyconnection;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final SlowRemoteClient slowRemoteClient;
    private final CustomerRepository customerRepository;

    public RegistrationService(SlowRemoteClient slowRemoteClient, CustomerRepository customerRepository) {
        this.slowRemoteClient = slowRemoteClient;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Customer register(long userId) {
        String name = slowRemoteClient.fetchName(userId);

        return customerRepository.save(new Customer(userId, name));
    }

}
