package com.scj.ecommerce_b.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scj.ecommerce_b.Model.Product;
import com.scj.ecommerce_b.Request.ProductRequest;

@Component
public class ProductSeedDataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(ProductSeedDataLoader.class);

    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final boolean seedEnabled;

    public ProductSeedDataLoader(
            ProductService productService,
            ObjectMapper objectMapper,
            @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.seedEnabled = seedEnabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            logger.info("Product seeding is disabled");
            return;
        }

        try (InputStream seedFile = new ClassPathResource("seed-products.json").getInputStream()) {
            ProductRequest[] seedProducts = objectMapper.readValue(seedFile, ProductRequest[].class);
            Set<String> existingTitles = productService.Products().stream()
                    .map(Product::getTitle)
                    .collect(Collectors.toCollection(HashSet::new));

            int seededCount = 0;
            for (ProductRequest product : seedProducts) {
                if (existingTitles.add(product.getTitle())) {
                    productService.create_product(product);
                    seededCount++;
                }
            }

            logger.info("Seeded {} products; {} seed products already existed",
                    seededCount, seedProducts.length - seededCount);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read classpath resource seed-products.json", e);
        }
    }
}