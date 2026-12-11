package com.swifttrack.controller;

import com.swifttrack.model.Parcel;
import com.swifttrack.repository.ParcelRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
public class ParcelController {

    private final ParcelRepository repository;

    public ParcelController(ParcelRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/book")
    public String bookingPage() {
        return "book";
    }

    @PostMapping("/book")
    public String bookParcel(@ModelAttribute Parcel parcel, Model model) {
        String trackingId = "ST" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        parcel.setTrackingNumber(trackingId);
        parcel.setStatus("BOOKED");

        Parcel saved = repository.save(parcel);
        model.addAttribute("trackingNumber", saved.getTrackingNumber());
        return "booking-success";
    }

    @GetMapping("/track")
    public String trackParcel(@RequestParam(required = false) String trackingNumber, Model model) {
        if (trackingNumber == null || trackingNumber.isBlank()) {
            return "index";
        }
        Parcel parcel = repository.findByTrackingNumber(trackingNumber.trim()).orElse(null);
        model.addAttribute("parcel", parcel);
        return "tracking";
    }

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {
        if (!Boolean.TRUE.equals(session.getAttribute(AdminAuthController.ADMIN_SESSION_KEY))) {
            return "redirect:/admin/login";
        }
        model.addAttribute("parcels", repository.findAll());
        return "admin";
    }

    @PostMapping("/admin/update")
    public String updateStatus(@RequestParam Long id, @RequestParam String status, HttpSession session) {
        if (!Boolean.TRUE.equals(session.getAttribute(AdminAuthController.ADMIN_SESSION_KEY))) {
            return "redirect:/admin/login";
        }
        Parcel parcel = repository.findById(id).orElseThrow();
        parcel.setStatus(status);
        repository.save(parcel);
        return "redirect:/admin";
    }
}