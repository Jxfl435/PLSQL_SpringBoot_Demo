package com.example.PLSQL_demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class BienvenidaController {
    @GetMapping("/bienvenida")
    public String bienvenida(@RequestParam(defaultValue = "World") String name) {
      return String.format("Hello %s!", name);
    }
}
