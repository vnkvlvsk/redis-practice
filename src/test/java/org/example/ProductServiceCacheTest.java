package org.example;

import org.example.dto.ProductDto;
import org.example.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ProductServiceCacheTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @BeforeEach
    void clearCache() {
        redisTemplate.delete("products::1");
    }

    @Test
    void firstCallIsSlowSecondCallIsFast() {
        long start = System.currentTimeMillis();
        productService.getById(1L);
        long firstCallTime = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        productService.getById(1L);
        long secondCallTime = System.currentTimeMillis() - start;

        assertTrue(firstCallTime >= 2000, "Первый вызов должен длиться 2 секунды");
        assertTrue(secondCallTime < 500, "Второй вызов должен быть мгновенным");
    }

    @Test
    void dataAppearsInRedis() {
        productService.getById(1L);

        assertTrue(redisTemplate.hasKey("products::1"));
    }

    @Test
    void updateRemovesDataFromRedis() {
        productService.getById(1L);

        productService.update(1L, new ProductDto(1L, "New name", new BigDecimal("100.00")));

        assertFalse(redisTemplate.hasKey("products::1"));
    }

    @Test
    void afterUpdateReturnsNewData() {
        productService.getById(1L);

        productService.update(1L, new ProductDto(1L, "New name", new BigDecimal("100.00")));

        assertEquals("New name", productService.getById(1L).name());
    }
}
