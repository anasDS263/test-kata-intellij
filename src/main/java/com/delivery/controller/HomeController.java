package com.delivery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
public class HomeController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bienvenue sur l'API Delivery System");
        response.put("version", "1.0.0");
        response.put("documentation", "http://localhost:8080/swagger-ui/index.html");
        response.put("health", "OK");
        response.put("endpoints", new String[]{
                "GET /api/delivery-modes - Tous les modes de livraison",
                "GET /api/time-slots - Tous les créneaux",
                "POST /api/bookings - Créer une réservation",
                "GET /api/bookings/{id} - Détails d'une réservation"
        });
        return ResponseEntity.ok(response);
    }

    @GetMapping("/swagger-ui.html")
    public RedirectView redirectSwagger() {
        return new RedirectView("/swagger-ui/index.html");
    }
}


