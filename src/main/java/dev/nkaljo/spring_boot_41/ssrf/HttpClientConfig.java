package dev.nkaljo.spring_boot_41.ssrf;

import org.springframework.boot.http.client.InetAddressFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class HttpClientConfig {

    @Bean
    InetAddressFilter ssrfProtectionFilter() {
        return InetAddressFilter.externalAddresses();
    }
}
