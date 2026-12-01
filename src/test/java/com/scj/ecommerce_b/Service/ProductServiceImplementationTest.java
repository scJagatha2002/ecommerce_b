package com.scj.ecommerce_b.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.scj.ecommerce_b.Model.Product;
import com.scj.ecommerce_b.Model.Size;
import com.scj.ecommerce_b.Repository.CategoryRepo;
import com.scj.ecommerce_b.Repository.ProductRepo;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplementationTest {

    @Mock
    private CategoryRepo categoryRepo;

    @Mock
    private ProductRepo productRepo;

    @InjectMocks
    private ProductServiceImplementation productService;

    @Test
    void filtersProductsBySelectedSizeIgnoringCase() {
        Product small = productWithSize("S");
        Product medium = productWithSize("M");
        Product large = productWithSize("L");
        when(productRepo.filterAndSort("Womens-Tops", 0, ""))
                .thenReturn(List.of(small, medium, large));

        var result = productService.get_all_product(
                "Womens-Tops", List.of(), List.of("m"), 0, "", null, 0, 10);

        assertEquals(List.of(medium), result.getContent());
    }

    private Product productWithSize(String name) {
        Product product = new Product();
        Set<Size> sizes = new HashSet<>();
        sizes.add(new Size(name, 1));
        product.setSizes(sizes);
        return product;
    }
}
