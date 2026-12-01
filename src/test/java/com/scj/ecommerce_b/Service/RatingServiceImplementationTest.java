package com.scj.ecommerce_b.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.scj.ecommerce_b.Model.Product;
import com.scj.ecommerce_b.Model.Rating;
import com.scj.ecommerce_b.Model.user;
import com.scj.ecommerce_b.Repository.OrderItemRepo;
import com.scj.ecommerce_b.Repository.RatingRepo;
import com.scj.ecommerce_b.Request.RatingRequest;

@ExtendWith(MockitoExtension.class)
class RatingServiceImplementationTest {

    @Mock
    private RatingRepo ratingRepo;

    @Mock
    private ProductService productService;

    @Mock
    private OrderItemRepo orderItemRepo;

    @InjectMocks
    private RatingServiceImplementation ratingService;

    @Test
    void rejectsRatingWhenUserHasNotOrderedProduct() throws Exception {
        Product product = new Product();
        product.setId(12L);
        user customer = new user();
        customer.setId(34L);
        when(productService.find_product_id(12L)).thenReturn(product);
        when(orderItemRepo.hasReviewablePurchase(12L, 34L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ratingService.createRating(new RatingRequest(12L, 5), customer));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(ratingRepo, never()).save(org.mockito.ArgumentMatchers.any(Rating.class));
    }

    @Test
    void allowsRatingForProductInPaidOrder() throws Exception {
        Product product = new Product();
        product.setId(12L);
        user customer = new user();
        customer.setId(34L);
        when(productService.find_product_id(12L)).thenReturn(product);
        when(orderItemRepo.hasReviewablePurchase(12L, 34L)).thenReturn(true);
        when(ratingRepo.findByProduct_IdAndUser_Id(12L, 34L)).thenReturn(Optional.empty());

        ratingService.createRating(new RatingRequest(12L, 5), customer);

        verify(ratingRepo).save(org.mockito.ArgumentMatchers.argThat(rating ->
                rating.getProduct() == product && rating.getUser() == customer
                        && rating.getRating() == 5));
    }
}
