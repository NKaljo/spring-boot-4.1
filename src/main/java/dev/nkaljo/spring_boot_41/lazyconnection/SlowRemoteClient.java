package dev.nkaljo.spring_boot_41.lazyconnection;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SlowRemoteClient {

    private final RestClient restClient;

    public SlowRemoteClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://jsonplaceholder.typicode.com").build();
    }

    String fetchName(long userId) {
        User user = restClient.get()
                .uri("/users/{id}", userId)
                .retrieve()
                .body(User.class);

        sleep(2000);

        return user != null ? user.name() : "Unknown " + userId;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    record User(long id, String name) {
    }
}
