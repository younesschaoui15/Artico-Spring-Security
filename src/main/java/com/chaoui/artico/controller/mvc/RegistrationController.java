package com.chaoui.artico.controller.mvc;

import com.chaoui.artico.model.mvc.RegistrationModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registration")
public class RegistrationController {

    @GetMapping("/form")
    public String form(Model model) {
        model.addAttribute("registrationModel", new RegistrationModel());

        return "registration/register-user";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegistrationModel registrationModel,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        System.out.println("# Registration model: " + registrationModel);

        if (bindingResult.hasErrors())
            return "registration/register-user";

        redirectAttributes.addFlashAttribute(registrationModel);

        return "redirect:/home/welcome";
    }
}
