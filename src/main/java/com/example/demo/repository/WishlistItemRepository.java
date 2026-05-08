package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Consumer;
import com.example.demo.model.Product;
import com.example.demo.model.WishlistItem;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findByConsumerOrderByAddedAtDesc(Consumer consumer);

    Optional<WishlistItem> findByConsumerAndProduct(Consumer consumer, Product product);

    boolean existsByConsumerAndProduct(Consumer consumer, Product product);

    long countByConsumer(Consumer consumer);

    void deleteByConsumerAndProduct(Consumer consumer, Product product);
}
