package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Consumer;
import com.example.demo.model.Farmer;
import com.example.demo.model.Inquiry;
import com.example.demo.model.InquiryMessage;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.repository.InquiryRepository;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;

@Controller
public class InquiryController {

    private static final Logger logger = LoggerFactory.getLogger(InquiryController.class);

    @Autowired private InquiryRepository inquiryRepository;
    @Autowired private UserService userService;
    @Autowired private ProductService productService;

    @PostMapping("/consumer/inquiry/create")
    public String create(@RequestParam String productId,
                         @RequestParam String subject,
                         @RequestParam String body,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Consumer consumer)) return "redirect:/login";

        Product product = productService.getProductById(productId);
        if (product == null || product.getFarmer() == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Product or farmer not found.");
            return "redirect:/consumer-products";
        }
        Farmer farmer = product.getFarmer();
        Inquiry inquiry = new Inquiry(consumer, farmer, product, subject.trim());
        inquiry.addMessage(new InquiryMessage("CONSUMER", body.trim()));
        inquiryRepository.save(inquiry);
        logger.info("Inquiry created consumer={} farmer={} product={}",
                consumer.getUniqueId(), farmer.getUniqueId(), productId);
        redirectAttributes.addFlashAttribute("successMessage", "Inquiry sent to the farmer.");
        return "redirect:/consumer/inquiries";
    }

    @GetMapping("/consumer/inquiries")
    public String consumerInquiries(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Consumer consumer)) return "redirect:/login";

        List<Inquiry> inquiries = inquiryRepository.findByConsumerOrderByCreatedAtDesc(consumer);
        model.addAttribute("user", consumer);
        model.addAttribute("role", "CONSUMER");
        model.addAttribute("inquiries", inquiries);
        return "inquiries-list";
    }

    @GetMapping("/farmer/inquiries")
    public String farmerInquiries(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        if (!(user instanceof Farmer farmer)) return "redirect:/login";

        List<Inquiry> inquiries = inquiryRepository.findByFarmerOrderByCreatedAtDesc(farmer);
        model.addAttribute("user", farmer);
        model.addAttribute("role", "FARMER");
        model.addAttribute("inquiries", inquiries);
        return "inquiries-list";
    }

    @GetMapping("/inquiry/{id}")
    public String thread(@PathVariable Long id, Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        Inquiry inquiry = inquiryRepository.findById(id).orElse(null);
        if (inquiry == null) return "redirect:/";

        boolean isParticipant =
                (user instanceof Consumer c && inquiry.getConsumer().getId().equals(c.getId())) ||
                (user instanceof Farmer f && inquiry.getFarmer().getId().equals(f.getId()));
        if (!isParticipant) return "redirect:/";

        if (user instanceof Farmer && Boolean.FALSE.equals(inquiry.getReadByFarmer())) {
            inquiry.setReadByFarmer(true);
            inquiryRepository.save(inquiry);
        }
        model.addAttribute("user", user);
        model.addAttribute("inquiry", inquiry);
        model.addAttribute("role", user.getUserType());
        return "inquiry-thread";
    }

    @PostMapping("/inquiry/{id}/reply")
    public String reply(@PathVariable Long id,
                        @RequestParam String body,
                        Principal principal,
                        RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        User user = userService.findUserByLoginIdentifier(principal.getName());
        Inquiry inquiry = inquiryRepository.findById(id).orElse(null);
        if (inquiry == null) return "redirect:/";

        boolean isParticipant =
                (user instanceof Consumer c && inquiry.getConsumer().getId().equals(c.getId())) ||
                (user instanceof Farmer f && inquiry.getFarmer().getId().equals(f.getId()));
        if (!isParticipant) return "redirect:/";

        String role = user instanceof Farmer ? "FARMER" : "CONSUMER";
        inquiry.addMessage(new InquiryMessage(role, body.trim()));
        if ("CONSUMER".equals(role)) inquiry.setReadByFarmer(false);
        inquiryRepository.save(inquiry);
        redirectAttributes.addFlashAttribute("successMessage", "Reply sent.");
        return "redirect:/inquiry/" + id;
    }
}
