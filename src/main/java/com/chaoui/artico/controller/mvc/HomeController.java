package com.chaoui.artico.controller.mvc;

import com.chaoui.artico.model.mvc.RegistrationModel;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/home")
public class HomeController {

    @GetMapping
    public String home(Model model, @AuthenticationPrincipal OidcUser user) {
        model.addAttribute("username", user.getPreferredUsername());
        model.addAttribute("fullName", user.getName());

        return "home/index";
    }

    @GetMapping("/welcome")
    public String welcome(@ModelAttribute RegistrationModel registrationModel,
                          Model model) {
        model.addAttribute("registrationModel", registrationModel);

        return "home/welcome";
    }

    //Example with "HttpServletRequest"
//    @PostMapping("/hobbies")
//    public String form(HttpServletRequest request, Model model) {
//        var hobby = request.getParameter("hobby");
//        model.addAttribute("message", "Oh! you really love "+hobby.toUpperCase());
//
//        return "home/hobbies-list";
//    }

    //Example with "@RequestParam"
    @PostMapping("/hobbies")
    public String form(@RequestParam String hobby, Model model) {
        model.addAttribute("message", "Oh!! you really love "+hobby.toUpperCase());

        return "home/hobbies-list";
    }
}
