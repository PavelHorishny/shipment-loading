package com.example.shipmentloading.fleet.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PageQueryTest {

    @Test
    void shouldCalculateOffset() {
        assertEquals(40, new PageQuery(2, 20).offset());
    }

    @Test
    void shouldRejectNegativePage() {
        assertThrows(IllegalArgumentException.class, () -> new PageQuery(-1, 20));
    }

    @Test
    void shouldRejectTooBigSize() {
        assertThrows(IllegalArgumentException.class, () -> new PageQuery(0, PageQuery.MAX_SIZE + 1));
    }
}
