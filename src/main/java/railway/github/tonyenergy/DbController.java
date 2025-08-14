package railway.github.tonyenergy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class DbController {

    @Value("${tonyenergy.mysql.proxy.secret}")
    private String SECRET_KEY; // 设置你的密钥

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/exec")
    public Object exec(@RequestHeader("Authorization") String token,
                       @RequestBody Map<String, String> body) {

        if (!("Bearer " + SECRET_KEY).equals(token)) {
            return "Unauthorized";
        }

        String sql = body.get("sql");
        if (sql == null || sql.trim().isEmpty()) return "No SQL provided";

        // dangerous sql
        String lower = sql.toLowerCase();
        if (lower.contains("drop") || lower.contains("alter") || lower.contains("truncate")) {
            return "Forbidden SQL";
        }

        try {
            if (lower.startsWith("select")) {
                return jdbcTemplate.queryForList(sql);
            } else {
                int rows = jdbcTemplate.update(sql);
                return "Updated rows: " + rows;
            }
        } catch (Exception e) {
            return "SQL Error: " + e.getMessage();
        }
    }
}

