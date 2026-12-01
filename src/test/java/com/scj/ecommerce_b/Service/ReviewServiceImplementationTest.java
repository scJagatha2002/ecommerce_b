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
import com.scj.ecommerce_b.Model.Review;
import com.scj.ecommerce_b.Model.user;
import com.scj.ecommerce_b.Repository.OrderItemRepo;
import com.scj.ecommerce_b.Repository.ReviewRepo;
import com.scj.ecommerce_b.Request.ReviewRequest;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplementationTest {

    @Mock
    private ReviewRepo reviewRepo;

    @Mock
    private ProductService productService;

    @Mock
    private OrderItemRepo orderItemRepo;

    @InjectMocks
    private ReviewServiceImplementation reviewService;

    @Test
    void rejectsReviewWhenUserHasNotOrderedProduct() throws Exception {
        Product product = new Product();
        product.setId(12L);
        user customer = new user();
        customer.setId(34L);
        when(productService.find_product_id(12L)).thenReturn(product);
        when(orderItemRepo.hasReviewablePurchase(12L, 34L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reviewService.createReview(new ReviewRequest(12L, "Great product"), customer));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(reviewRepo, never()).save(org.mockito.ArgumentMatchers.any(Review.class));
    }

    @Test
    void allowsReviewForProductInPaidOrder() throws Exception {
        Product product = new Product();
        product.setId(12L);
        user customer = new user();
        customer.setId(34L);
        when(productService.find_product_id(12L)).thenReturn(product);
        when(orderItemRepo.hasReviewablePurchase(12L, 34L)).thenReturn(true);
        when(reviewRepo.findByProduct_IdAndUser_Id(12L, 34L)).thenReturn(Optional.empty());

        reviewService.createReview(new ReviewRequest(12L, "Great product"), customer);

        verify(reviewRepo).save(org.mockito.ArgumentMatchers.argThat(review ->
                review.getProduct() == product && review.getUser() == customer
                        && "Great product".equals(review.getReview())));
    }
}
