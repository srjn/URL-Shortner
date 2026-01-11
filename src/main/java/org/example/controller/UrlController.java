package org.example.controller;

import org.example.service.UrlService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;

@Controller
public class UrlController {
    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/shorten")
    public String shorten(@RequestParam String url, Model model, HttpServletRequest req) {
        String baseUrl = req.getRequestURL().toString().replace(req.getRequestURI(), "");
        try {
            String shortUrl = service.shorten(url, baseUrl);
            model.addAttribute("shortUrl", shortUrl);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "Invalid URL");
        }
        model.addAttribute("originalUrl", url);
        return "index";
    }

    @GetMapping("/{code}")
    public Object redirectTo(@PathVariable String code) {
        Optional<String> target = service.resolve(code);
        if (target.isPresent()) {
            RedirectView rv = new RedirectView();
            rv.setUrl(target.get());
            return rv;
        } else {
            return "redirect:/";
        }
    }
}
