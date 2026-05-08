package com.example.demo.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Coupon;
import com.example.demo.model.User;
import com.example.demo.repository.CouponRepository;
import com.example.demo.service.UserService;

@Controller
public class CouponController {

    private static final Logger logger = LoggerFactory.getLogger(CouponController.class);

    @Autowired private CouponRepository couponRepository;
    @Autowired private UserService userService;

    @GetMapping("/admin/coupons")
    public String list(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (user == null || !"ADMIN".equals(user.getUserType())) return "redirect:/login";

        List<Coupon> coupons = couponRepository.findAllByOrderByValidUntilDesc();
        model.addAttribute("user", user);
        model.addAttribute("coupons", coupons);
        return "admin-coupons";
    }

    @PostMapping("/admin/coupons/create")
    public String create(@RequestParam String code,
                         @RequestParam String discountType,
                         @RequestParam Double discountValue,
                         @RequestParam(required = false) Double minOrderAmount,
                         @RequestParam String validFrom,
                         @RequestParam String validUntil,
                         @RequestParam(required = false) Integer usageLimit,
                         @RequestParam(required = false) String description,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (user == null || !"ADMIN".equals(user.getUserType())) return "redirect:/login";

        try {
            String normalized = code.trim().toUpperCase();
            if (couponRepository.existsByCodeIgnoreCase(normalized)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Coupon code already exists.");
                return "redirect:/admin/coupons";
            }
            if (!"PERCENT".equalsIgnoreCase(discountType) && !"FLAT".equalsIgnoreCase(discountType)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Discount type must be PERCENT or FLAT.");
                return "redirect:/admin/coupons";
            }
            Coupon c = new Coupon();
            c.setCode(normalized);
            c.setDiscountType(discountType.toUpperCase());
            c.setDiscountValue(discountValue);
            c.setMinOrderAmount(minOrderAmount == null ? 0.0 : minOrderAmount);
            c.setValidFrom(LocalDate.parse(validFrom));
            c.setValidUntil(LocalDate.parse(validUntil));
            c.setUsageLimit(usageLimit == null ? 0 : usageLimit);
            c.setTimesUsed(0);
            c.setActive(true);
            c.setDescription(description);
            couponRepository.save(c);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon " + normalized + " created.");
            logger.info("Coupon created by admin: {}", normalized);
        } catch (DateTimeParseException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid date format. Use YYYY-MM-DD.");
        } catch (Exception e) {
            logger.error("Error creating coupon", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error creating coupon: " + e.getMessage());
        }
        return "redirect:/admin/coupons";
    }

    @PostMapping("/admin/coupons/toggle")
    public String toggle(@RequestParam Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (user == null || !"ADMIN".equals(user.getUserType())) return "redirect:/login";

        couponRepository.findById(id).ifPresent(c -> {
            c.setActive(!Boolean.TRUE.equals(c.getActive()));
            couponRepository.save(c);
        });
        redirectAttributes.addFlashAttribute("successMessage", "Coupon updated.");
        return "redirect:/admin/coupons";
    }

    @PostMapping("/consumer/coupon/preview")
    public String previewCoupon(@RequestParam String code,
                                @RequestParam Double orderAmount,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        Coupon c = couponRepository.findByCodeIgnoreCase(code.trim()).orElse(null);
        if (c == null || !c.isCurrentlyUsable()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid or expired coupon.");
        } else {
            double discount = c.computeDiscount(orderAmount);
            if (discount <= 0) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Order amount below the minimum required for this coupon.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        String.format("Coupon %s applies! You save ₹%.2f.", c.getCode(), discount));
            }
        }
        return "redirect:/consumer/my-kart";
    }
}
