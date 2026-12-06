package com.chibchaweb.hosting.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chibchaweb.hosting.dto.PlanHostingResponse;
import com.chibchaweb.hosting.service.PlanHostingService;

/** Planes de hosting con sus precios. Lo usan los formularios de perfil de cliente. */
@RestController
@RequestMapping("/api/planes")
public class PlanHostingController {

    private final PlanHostingService planHostingService;

    public PlanHostingController(PlanHostingService planHostingService) {
        this.planHostingService = planHostingService;
    }

    @GetMapping
    public List<PlanHostingResponse> listarPlanes() {
        return planHostingService.listarPlanes();
    }
}
