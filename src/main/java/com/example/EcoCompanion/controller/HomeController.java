package com.example.EcoCompanion.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Rotte pulite verso le pagine statiche del frontend. Prima ritornava nomi di view Thymeleaf
 * inesistenti; ora fa forward ai file statici veri.
 */
@Controller
public class HomeController {

  @GetMapping("/")
  public String home() {
    return "forward:/index.html";
  }

  @GetMapping("/login")
  public String login() {
    return "forward:/login.html";
  }

  @GetMapping("/register")
  public String register() {
    return "forward:/Register.html";
  }

  @GetMapping("/premi")
  public String premi() {
    return "forward:/premi.html";
  }

  @GetMapping("/profilo")
  public String profilo() {
    return "forward:/profilo.html";
  }

  @GetMapping("/dashboard")
  public String dashboard() {
    return "forward:/dashboard.html";
  }

  @GetMapping("/classifica")
  public String classifica() {
    return "forward:/classifica.html";
  }
}
