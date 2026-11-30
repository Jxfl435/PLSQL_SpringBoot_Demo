package com.example.PLSQL_demo.services;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class GameProgressService {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall addHoursCall;

    public GameProgressService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.addHoursCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("ADD_PLAYED_HOURS");
    }

    // 1. Consulta el catálogo usando LISTAGG para unir las plataformas
    // Use Listagg to retrieve the platforms for the game
    public List<Map<String, Object>> getCatalog() {
        String sql = """
                SELECT gc.ID,
                       gc.TITLE,
                       gc.COVER_URL,
                       gc.PVP_PRICE,
                       gc.COMPLETE_HISTORY,
                       gc.COMPLETE_ALL,
                       LISTAGG(p.NAME, ', ') WITHIN GROUP (ORDER BY p.NAME) AS PLATFORMS
                FROM GAMES_CATALOG gc
                LEFT JOIN GAME_PLATFORMS gp ON gc.ID = gp.GAME_ID
                LEFT JOIN PLATFORMS p ON gp.PLATFORM_ID = p.ID
                GROUP BY gc.ID, gc.TITLE, gc.COVER_URL, gc.PVP_PRICE, gc.COMPLETE_HISTORY, gc.COMPLETE_ALL
                ORDER BY gc.ID
                """;
        return jdbcTemplate.queryForList(sql);
    }

    // 2. Consulta la lista del usuario usando tu función PL/SQL GET_COST_PER_HOUR
    // Retrieve games with cost per hour for each game
    public List<Map<String, Object>> getUserGames(Long userId) {
        String sql = """
                SELECT gu.ID,
                       gc.TITLE,
                       gu.PLAYED_HOURS,
                       gu.AMOUNT_PAID,
                       GET_COST_PER_HOUR(gu.ID) AS COST_PER_HOUR,
                       gu.STATE,
                       gu.RATING,
                       gu.MODIFIED_DATE
                FROM GAMES_USER gu
                JOIN GAMES_CATALOG gc ON gu.GAME_ID = gc.ID
                WHERE gu.USER_ID = ?
                ORDER BY gu.ID
                """;
        return jdbcTemplate.queryForList(sql, userId);
    }

    // 3. Ejecuta el procedimiento almacenado ADD_PLAYED_HOURS
    // Add hours to a game
    public BigDecimal addPlayedHours(Long userId, Long gameId, Double sessionHours) {
        Map<String, Object> inParams = Map.of(
                "P_USER_ID", userId,
                "P_GAME_ID", gameId,
                "P_SESSION_HOURS", sessionHours
        );
        Map<String, Object> out = addHoursCall.execute(inParams);
        return (BigDecimal) out.get("P_TOTAL_HOURS");
    }
}