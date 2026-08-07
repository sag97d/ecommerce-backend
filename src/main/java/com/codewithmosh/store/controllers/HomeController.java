package com.codewithmosh.store.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;


// @Controller → String return = VIEW NAME (looks for a file)
// @RestController → String return = actual text response
/*
    view file should be in this folder by convention otherwise spring will fail
    resources/static/
    resources/templates/
 */
@Controller
public class HomeController {
    // see without thymeleaf we can return directly index.html but with using thymeleaf either use 1.return "redirect:/index.html" || 2.Just access → http://localhost:8080/index.html directly(don't need a controller)
    @RequestMapping("/")
    public String index(){
        return "redirect:/index.html";
    }
    @RequestMapping("/home")
    public String indexx(Model model){
        model.addAttribute("name", "sag");
        return "indexx";
    }
}
