package dev.nkaljo.spring_boot_41.lazyconnection;

import org.springframework.data.annotation.Id;

public record Customer(@Id Long id, String name) {
}
