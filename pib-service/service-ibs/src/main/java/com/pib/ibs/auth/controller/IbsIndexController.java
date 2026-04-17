package com.pib.ibs.auth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class IbsIndexController {
    @GetMapping("/")
    public RedirectView index() {
        return new RedirectView("/ibs/page/login.html");
    }
}
