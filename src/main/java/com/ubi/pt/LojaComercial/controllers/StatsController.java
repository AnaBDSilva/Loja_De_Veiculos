package com.ubi.pt.LojaComercial.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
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

    LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
    LocalDateTime startOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
    LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();

    BigDecimal dailyRevenue = orderRepository.calculateTotalRevenue(startOfToday);
    BigDecimal weeklyRevenue = orderRepository.calculateTotalRevenue(startOfWeek);
    BigDecimal monthlyRevenue = orderRepository.calculateTotalRevenue(startOfMonth);

    model.addAttribute("dailyRevenue", dailyRevenue != null ? dailyRevenue : BigDecimal.ZERO);
    model.addAttribute("weeklyRevenue", weeklyRevenue != null ? weeklyRevenue : BigDecimal.ZERO);
    model.addAttribute("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
    
    model.addAttribute("bestClient", orderRepository.findBestClientUsername());
    model.addAttribute("mostSold", productRepository.findMostSoldProduct());
    model.addAttribute("leastSold", productRepository.findLeastSoldProduct());

    return "stats";
    }
    
}
