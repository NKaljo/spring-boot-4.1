package dev.nkaljo.spring_boot_41.ssrf;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class InternalSecretsController {


    @GetMapping("/internal/secrets")
    public Map<String, String> getInternalSecrets() {
        return Map.of(
                "secret1", "value1",
                "secret2", "value2");
    }
}
