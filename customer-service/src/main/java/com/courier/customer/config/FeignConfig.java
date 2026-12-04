package com.courier.customer.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

// Kept in its own class (not on the main class) so @WebMvcTest slices don't try to create Feign clients.
@Configuration
@EnableFeignClients(basePackages = "com.courier.customer.client")
public class FeignConfig {
}
