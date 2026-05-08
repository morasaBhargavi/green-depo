package com.example.demo.controller;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Consumer;
import com.example.demo.model.Product;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;

@Controller
public class ReviewController {

    private static final Logger logger = LoggerFactory.getLogger(ReviewController.class);

    @Autowired private ReviewRepository reviewRepository;
    @Autowired private UserService userService;
    @Autowired private ProductService productService;

    @PostMapping("/consumer/review")
    public String submitReview(@RequestParam String productId,
                               @RequestParam Integer rating,
                               @RequestParam(required = false) String comment,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Consumer consumer)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Only consumers can submit reviews.");
            return "redirect:/consumer-products";
        }
        Product product = productService.getProductById(productId);
        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Product not found.");
            return "redirect:/consumer-products";
        }
        if (rating == null || rating < 1 || rating > 5) {
            redirectAttributes.addFlashAttribute("errorMessage", "Rating must be between 1 and 5.");
            return "redirect:/consumer/product/" + productId;
        }
        if (reviewRepository.existsByProductAndConsumer(product, consumer)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You have already reviewed this product.");
            return "redirect:/consumer/product/" + productId;
        }

        Review review = new Review(product, consumer, rating, comment == null ? "" : comment.trim());
        reviewRepository.save(review);
        logger.info("Review saved by consumer={} for product={}", consumer.getUniqueId(), productId);
        redirectAttributes.addFlashAttribute("successMessage", "Thanks! Your review was submitted.");
        return "redirect:/consumer/product/" + productId;
    }
}
