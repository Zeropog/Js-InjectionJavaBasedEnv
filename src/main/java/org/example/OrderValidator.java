package org.example;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderValidator {

    /** One validation file loaded from the rules table. */
    private record Rule(String ruleCode, String script) {}

    // Only the COMMON route (all-NULL row) for now; same joins and enabled flags as the design doc.
    private static final String LOAD_COMMON_RULES = """
            SELECT ru.rule_code, ru.script_body
            FROM route_rules rr
            JOIN routes ro ON ro.route_id = rr.route_id AND ro.enabled
            JOIN rules  ru ON ru.rule_id  = rr.rule_id  AND ru.enabled
            WHERE rr.enabled
              AND ro.order_subtype IS NULL AND ro.network_types IS NULL AND ro.billing_system IS NULL
            ORDER BY rr.run_order
            """;

    private final List<Rule> rules;   // read once from the DB, reused for every order

    public OrderValidator(String jdbcUrl, String user, String password) {
        this.rules = loadRules(jdbcUrl, user, password);
        if (rules.isEmpty()) {
            throw new IllegalStateException("No enabled rules found for the COMMON route");
        }
    }

    public ValidationResult validate(String orderJson) {
        List<String> errors = new ArrayList<>();
        // Files run in run_order; stop at the first file that reports a failure.
        for (Rule rule : rules) {
            List<String> ruleErrors = run(rule, orderJson);
            if (!ruleErrors.isEmpty()) {
                errors.addAll(ruleErrors);
                break;
            }
        }
        return new ValidationResult(errors.isEmpty(), errors);
    }

    private static List<String> run(Rule rule, String orderJson) {
        try (Context context = Context.newBuilder("js")
                .allowAllAccess(false)
                .build()) {

            context.eval("js", rule.script());
            Value function = context.getBindings("js").getMember("validateOrder");

            Value order = context.eval("js", "JSON.parse").execute(orderJson);
            Value result = function.execute(order);

            // copy into plain Java objects BEFORE the context closes
            List<String> errors = new ArrayList<>();
            Value jsErrors = result.getMember("errors");
            for (int i = 0; i < jsErrors.getArraySize(); i++) {
                errors.add(jsErrors.getArrayElement(i).asString());
            }
            return errors;
        }
    }

    private static List<Rule> loadRules(String jdbcUrl, String user, String password) {
        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             PreparedStatement ps = conn.prepareStatement(LOAD_COMMON_RULES);
             ResultSet rs = ps.executeQuery()) {
            List<Rule> loaded = new ArrayList<>();
            while (rs.next()) {
                loaded.add(new Rule(rs.getString("rule_code"), rs.getString("script_body")));
            }
            return loaded;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load rules from the database", e);
        }
    }
}
