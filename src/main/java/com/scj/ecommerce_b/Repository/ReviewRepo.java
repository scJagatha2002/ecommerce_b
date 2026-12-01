package com.scj.ecommerce_b.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import com.scj.ecommerce_b.Model.Review;

public interface ReviewRepo  extends JpaRepository<Review,Long>{

    @Query("SELECT r FROM Review r WHERE r.product.id=:productId")
    public List<Review> getAllProductReview(@Param("productId")Long productId);

    Optional<Review> findByProduct_IdAndUser_Id(Long productId, Long userId);
    
}
