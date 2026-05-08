package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Consumer;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.model.WishlistItem;
import com.example.demo.repository.WishlistItemRepository;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;

@Controller
public class WishlistController {

    private static final Logger logger = LoggerFactory.getLogger(WishlistController.class);

    @Autowired private WishlistItemRepository wishlistRepository;
    @Autowired private UserService userService;
    @Autowired private ProductService productService;

    @GetMapping("/consumer/wishlist")
    public String viewWishlist(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Consumer consumer)) return "redirect:/login";

        List<WishlistItem> items = wishlistRepository.findByConsumerOrderByAddedAtDesc(consumer);
        model.addAttribute("user", consumer);
        model.addAttribute("items", items);
        return "consumer-wishlist";
    }

    @PostMapping("/consumer/wishlist/add")
    public String addToWishlist(@RequestParam String productId,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Consumer consumer)) return "redirect:/login";

        Product product = productService.getProductById(productId);
        if (product == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Product not found.");
            return "redirect:/consumer-products";
        }
        if (wishlistRepository.existsByConsumerAndProduct(consumer, product)) {
            redirectAttributes.addFlashAttribute("infoMessage", "Already in your wishlist.");
        } else {
            wishlistRepository.save(new WishlistItem(consumer, product));
            redirectAttributes.addFlashAttribute("successMessage", "Added to your wishlist.");
            logger.info("Wishlist add: consumer={} product={}", consumer.getUniqueId(), productId);
        }
        return "redirect:/consumer/product/" + productId;
    }

    @PostMapping("/consumer/wishlist/remove")
    @Transactional
    public String removeFromWishlist(@RequestParam String productId,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Consumer consumer)) return "redirect:/login";

        Product product = productService.getProductById(productId);
        if (product == null) return "redirect:/consumer/wishlist";

        wishlistRepository.deleteByConsumerAndProduct(consumer, product);
        redirectAttributes.addFlashAttribute("successMessage", "Removed from wishlist.");
        return "redirect:/consumer/wishlist";
    }
}
