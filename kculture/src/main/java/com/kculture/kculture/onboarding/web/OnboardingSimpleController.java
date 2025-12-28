// src/main/java/com/kculture/kculture/onboarding/web/OnboardingSimpleController.java
package com.kculture.kculture.onboarding.web;

import com.kculture.kculture.user.User;
import com.kculture.kculture.user.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/onboarding")
public class OnboardingSimpleController {

    private final JdbcTemplate jdbc;
    private final UserRepository users;

    private long uid(Authentication auth) {
        String email = auth.getName();
        return users.findByEmail(email).map(User::getId)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }

    @GetMapping("/status-by-cat")
    public ResponseEntity<?> statusByCat(Authentication auth){
        long userId = uid(auth);
        String sql = "SELECT namespace, COUNT(*) AS cnt FROM user_pref WHERE user_id=? GROUP BY namespace";
        Map<String, Boolean> m = new HashMap<>(Map.of("travel", false, "food", false, "beauty", false));
        jdbc.query(sql, rs -> {
            String ns = rs.getString("namespace");
            long cnt = rs.getLong("cnt");
            if (m.containsKey(ns)) m.put(ns, cnt > 0);
        }, userId);
        return ResponseEntity.ok(m);
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(Authentication auth, @RequestBody SaveBody body) {
        long userId = uid(auth);
        List<Row> rows = (body == null || body.getRows() == null) ? List.of() : body.getRows();
        if (rows.isEmpty()) return ResponseEntity.ok(Map.of("saved", 0));

        final String sql = """
            INSERT INTO user_pref (user_id, namespace, pref_key, value_text, value_float, updated_at)
            VALUES (?, ?, ?, ?, ?, NOW())
            ON DUPLICATE KEY UPDATE
              value_text  = VALUES(value_text),
              value_float = VALUES(value_float),
              updated_at  = NOW()
        """;

        int[] res = jdbc.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override public void setValues(PreparedStatement ps, int i) throws SQLException {
                Row r = rows.get(i);
                ps.setLong(1, userId);
                ps.setString(2, r.namespace);
                ps.setString(3, r.pref_key);
                ps.setString(4, r.value_text);
                if (r.value_float == null) ps.setObject(5, null);
                else ps.setDouble(5, r.value_float);
            }
            @Override public int getBatchSize() { return rows.size(); }
        });

        int saved = 0;
        for (int v : res) saved += (v >= 0 ? 1 : 0);
        return ResponseEntity.ok(Map.of("saved", saved));
    }

    @Data public static class SaveBody { private List<Row> rows; }
    @Data public static class Row {
        private String namespace;   // "travel"|"food"|"beauty"
        private String pref_key;    // e.g. "spicy","nature","skin_type"
        private String value_text;  // nullable
        private Double value_float; // nullable
    }
}
