package btvn.it211_ss15_ex2.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    @PostMapping("/auth/register")
    public String register() {
        return "Register API - Public";
    }

    @PostMapping("/auth/login")
    public String login() {
        return "Login API - Public";
    }

    @GetMapping("/customers")
    public String getCustomers() {
        return "Customer list - Authenticated only";
    }

    @PostMapping("/customers")
    public String createCustomer() {
        return "Create customer - Authenticated only";
    }
}