package com.nevta.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;

/**
 * Controller to serve HTML pages
 */
@Controller
public class PageController {

    @org.springframework.beans.factory.annotation.Autowired
    private com.nevta.repository.LoginRepository loginRepository;

    /**
     * Serve the main payment form page
     */
    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        String loggedInName = (String) session.getAttribute("loggedInName");
        String loggedInEmail = (String) session.getAttribute("loggedInEmail");
        
        if (loggedInName == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("loggedInName", loggedInName);
        
        if (loggedInEmail != null) {
            java.util.Optional<com.nevta.entity.Login> userOpt = loginRepository.findByEmailIgnoreCase(loggedInEmail);
            if (userOpt.isPresent() && userOpt.get().getQrCode() != null) {
                model.addAttribute("qrCodeUrl", userOpt.get().getQrCode());
            }
        }
        
        return "index";
    }

    /**
     * Serve the login page
     */
    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("loggedInName") != null) {
            return "redirect:/";
        }
        return "login";
    }

    /**
     * Serve the dashboard page
     */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        String loggedInName = (String) session.getAttribute("loggedInName");
        if (loggedInName == null) {
            return "redirect:/login";
        }
        model.addAttribute("loggedInName", loggedInName);
        return "dashboard";
    }
}

