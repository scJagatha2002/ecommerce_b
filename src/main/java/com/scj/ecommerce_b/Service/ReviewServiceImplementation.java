package com.scj.ecommerce_b.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.scj.ecommerce_b.Exceptions.ProductException;
import com.scj.ecommerce_b.Model.Product;

import com.scj.ecommerce_b.Model.Review;
import com.scj.ecommerce_b.Model.user;

import com.scj.ecommerce_b.Repository.OrderItemRepo;
import com.scj.ecommerce_b.Repository.ReviewRepo;

import com.scj.ecommerce_b.Request.ReviewRequest;

@Service
public class ReviewServiceImplementation implements ReviewService {

    private ReviewRepo review_rep;
    private ProductService product_service;
    private OrderItemRepo order_item_repo;

    public ReviewServiceImplementation(ReviewRepo review_rep, ProductService product_service,
            OrderItemRepo order_item_repo) {
        this.review_rep = review_rep;
        this.product_service = product_service;
        this.order_item_repo = order_item_repo;
    }

    

    @Override
    public List<Review> getAllReviews(Long productId) {
        return review_rep.getAllProductReview(productId);
    }

    @Override
    public Review createReview(ReviewRequest req, user user) throws ProductException {
        Product product = product_service.find_product_id(req.getProductId());
        if (!order_item_repo.hasReviewablePurchase(product.getId(), user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only review products you have ordered");
        }
        if (req.getReview() == null || req.getReview().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review text cannot be empty");
        }

        Review review = review_rep.findByProduct_IdAndUser_Id(product.getId(), user.getId())
                .orElseGet(Review::new);
        review.setProduct(product);
        review.setUser(user);
        review.setReview(req.getReview());
        review.setCreatedAt(LocalDateTime.now());
        return review_rep.save(review);
    }

    
}