package dev.nkaljo.spring_boot_41.lazyconnection;

import org.springframework.data.repository.ListCrudRepository;

public interface CustomerRepository extends ListCrudRepository<Customer, Long> {
}
