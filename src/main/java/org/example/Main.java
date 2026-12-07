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

        OrderValidator validator = new OrderValidator();   // creating only onfe

        ValidationResult r1 = validator.validate(order1);
        System.out.println("Order 1 valid: " + r1.valid() + " " + r1.errors());

        ValidationResult r2 = validator.validate(order2);
        System.out.println("Order 2 valid: " + r2.valid() + " " + r2.errors());
    }
}