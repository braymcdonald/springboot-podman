package com.raymac.controller;

import com.raymac.service.PodmanService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/podman")
public class PodmanController {

    private final PodmanService podmanService;

    public PodmanController(PodmanService podmanService) {
        this.podmanService = podmanService;
    }

    @PostMapping("/run")
    public String runContainer(@RequestParam String image) {
        return podmanService.runContainer(image);
    }

    @GetMapping("/images")
    public String listImages() {
        try {
            return String.join("\n", podmanService.listImages());
        } catch (Exception e) {
            return "Error listing images: " + e.getMessage();
        }
    }
}