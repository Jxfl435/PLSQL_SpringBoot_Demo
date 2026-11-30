package com.example.PLSQL_demo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.PLSQL_demo.services.GameProgressService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/api/games")
public class GameProgressController {
    private final GameProgressService gameService;

    public GameProgressController (GameProgressService gameService){
        this.gameService = gameService;
    }
    
    @GetMapping("/catalog")
    public List<Map<String, Object>> getCatalog() {
        return gameService.getCatalog();
    }
    
    @GetMapping("/user/{userId}")
    public List<Map<String, Object>> getUserGames(@PathVariable Long userId) {
        return gameService.getUserGames(userId);
    }

    // This should be a PatchMapping but for testing purposes I did it with GET to be able to test it with the browser.
    @GetMapping("/user/{userId}/add-hours")
    public Map<String, Object> addHours(
            @PathVariable Long userId,
            @RequestParam Long gameId,
            @RequestParam Double hours) {
        
        BigDecimal updatedTotal = gameService.addPlayedHours(userId, gameId, hours);
        return Map.of(
                "userId", userId,
                "gameId", gameId,
                "addedHours", hours,
                "newTotalHours", updatedTotal
        );
    }
}
