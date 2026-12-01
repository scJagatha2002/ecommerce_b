package com.scj.ecommerce_b.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.scj.ecommerce_b.Exceptions.ProductException;
import com.scj.ecommerce_b.Model.Product;
import com.scj.ecommerce_b.Model.Rating;
import com.scj.ecommerce_b.Model.user;
import com.scj.ecommerce_b.Repository.OrderItemRepo;
import com.scj.ecommerce_b.Repository.RatingRepo;
import com.scj.ecommerce_b.Request.RatingRequest;

@Service
public class RatingServiceImplementation implements RatingService {

    private RatingRepo rating_rep;
    private ProductService product_service;
    private OrderItemRepo order_item_repo;

    public RatingServiceImplementation(RatingRepo rating_rep, ProductService product_service,
            OrderItemRepo order_item_repo) {
        this.rating_rep = rating_rep;
        this.product_service = product_service;
        this.order_item_repo = order_item_repo;
    }

    @Override
    public Rating createRating(RatingRequest req, user user) throws ProductException {
        Product product = product_service.find_product_id(req.getProductId());
        if (!order_item_repo.hasReviewablePurchase(product.getId(), user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only rate products you have ordered");
        }
        if (req.getRating() < 1 || req.getRating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }

        Rating rating = rating_rep.findByProduct_IdAndUser_Id(product.getId(), user.getId())
                .orElseGet(Rating::new);
        rating.setProduct(product);
        rating.setUser(user);
        rating.setRating(req.getRating());
        rating.setCreatedAt(LocalDateTime.now());
        return rating_rep.save(rating);
    }

    @Override
    public List<Rating> getProductRating(Long productId) {

        return rating_rep.getAllProductRating(productId);
    }
    
}