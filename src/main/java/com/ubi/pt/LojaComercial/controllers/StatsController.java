package com.ubi.pt.LojaComercial.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

import com.ubi.pt.LojaComercial.repositories.OrderRepository;
import com.ubi.pt.LojaComercial.repositories.ProductRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

@Controller
public class StatsController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public StatsController (OrderRepository orderRepository, ProductRepository productRepository){
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ADMIN')")
    public String viewStats (Authentication authentication, Model model) {

        /* 
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        System.out.println("CURRENT USER AUTHORITIES: " + authentication.getAuthorities());

        boolean isAdmin = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ADMIN") || a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin){
            return "redirect:/";
        }
        */
       
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime startOfYear = LocalDate.now().withDayOfYear(1).atStartOfDay();

        BigDecimal dailyRevenue = orderRepository.calculateTotalRevenue(startOfToday);
        BigDecimal monthlyRevenue = orderRepository.calculateTotalRevenue(startOfMonth);
        BigDecimal yearlyRevenue = orderRepository.calculateTotalRevenue(startOfYear);

        model.addAttribute("dailyRevenue", dailyRevenue != null ? dailyRevenue : BigDecimal.ZERO);
        model.addAttribute("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
        model.addAttribute("yearlyRevenue", yearlyRevenue != null ? yearlyRevenue : BigDecimal.ZERO);

        model.addAttribute("bestClient", orderRepository.findBestClientUsername());
        model.addAttribute("mostSold", productRepository.findMostSoldProduct());
        model.addAttribute("leastSold", productRepository.findLeastSoldProduct());

        return "stats";

    }
    
}
