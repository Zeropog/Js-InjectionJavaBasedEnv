-- Sample data: the current validation.js stored as a rule, linked to the COMMON route.
INSERT INTO routes (route_code, description, created_by)
VALUES ('COMMON', 'Runs for every order', 'seed');

INSERT INTO rules (rule_code, description, script_body, created_by)
VALUES ('PREFLOW_VALIDATIONS', 'Basic order checks', $js$
function validateOrder(order) {
    const errors = [];

    if (!order.orderId) {
        errors.push("Order ID is required");
    }

    if (!order.customerId) {
        errors.push("Customer ID is required");
    }

    if (order.orderType === "MOVE" && !order.fromAddressId) {
        errors.push("From Address ID is required");
    }

    return {
        valid: errors.length === 0,
        errors: errors
    };
}
$js$, 'seed');

INSERT INTO route_rules (route_id, rule_id, run_order, created_by)
SELECT ro.route_id, ru.rule_id, 10, 'seed'
FROM routes ro, rules ru
WHERE ro.route_code = 'COMMON' AND ru.rule_code = 'PREFLOW_VALIDATIONS';
