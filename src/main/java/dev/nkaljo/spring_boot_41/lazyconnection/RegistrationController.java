package dev.nkaljo.spring_boot_41.lazyconnection;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/register/{userId}")
    public Customer register(@PathVariable long userId) {
        return registrationService.register(userId);
    }
}
