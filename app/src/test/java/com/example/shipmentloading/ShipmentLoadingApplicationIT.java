package com.example.shipmentloading;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ShipmentLoadingApplicationIT {

    @Test
    void contextLoads() {
    }
}