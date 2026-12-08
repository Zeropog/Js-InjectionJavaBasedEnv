package org.example;

public class Main {

    public static void main(String[] args) {

        String order1 = """
        {
            "orderId": "ORD123",
            "customerId": "CUST456",
            "orderType": "MOVE",
            "fromAddressId": ""
        }
        """;

        String order2 = """
        {
            "orderId": "ORD124",
            "customerId": "CUST456",
            "orderType": "MOVE",
            "fromAddressId": "ADDR789"
        }
        """;

        // Connection settings; defaults match the local dev database.
        String url  = env("DB_URL", "jdbc:postgresql://localhost:5432/ordervalidation");
        String user = env("DB_USER", "ordapp");
        String pass = env("DB_PASSWORD", "ordapp");

        OrderValidator validator = new OrderValidator(url, user, pass);   // loads rules from the DB once

        ValidationResult r1 = validator.validate(order1);
        System.out.println("Order 1 valid: " + r1.valid() + " " + r1.errors());

        ValidationResult r2 = validator.validate(order2);
        System.out.println("Order 2 valid: " + r2.valid() + " " + r2.errors());
    }

    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return v == null || v.isBlank() ? fallback : v;
    }
}
