package models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents the POST request payload used by the Beeceptor API test.
 */
public record OrderRequest(
        @JsonProperty("order_id") String orderId,
        Customer customer,
        List<Item> items,
        Payment payment,
        Shipping shipping,
        @JsonProperty("order_status") String orderStatus,
        @JsonProperty("created_at") String createdAt
) {

    /**
     * Builds the sample order payload requested by the test case.
     *
     * @return sample order request payload
     */
    public static OrderRequest sampleOrder() {
        return new OrderRequest(
                "12345",
                new Customer(
                        "Jane Smith",
                        "janesmith@example.com",
                        "1-987-654-3210",
                        new Address(
                                "456 Oak Street",
                                "Metropolis",
                                "NY",
                                "10001",
                                "USA"
                        )
                ),
                List.of(
                        new Item("A101", "Wireless Headphones", 1, new BigDecimal("79.99")),
                        new Item("B202", "Smartphone Case", 2, new BigDecimal("15.99"))
                ),
                new Payment("credit_card", "txn_67890", new BigDecimal("111.97"), "USD"),
                new Shipping("standard", new BigDecimal("5.99"), "2024-13-15"),
                "processing",
                "2024-11-07T12:00:00Z"
        );
    }

    /**
     * Customer details in the order payload.
     */
    public record Customer(
            String name,
            String email,
            String phone,
            Address address
    ) {
    }

    /**
     * Shipping address in the order payload.
     */
    public record Address(
            String street,
            String city,
            String state,
            String zipcode,
            String country
    ) {
    }

    /**
     * Individual order item in the payload.
     */
    public record Item(
            @JsonProperty("product_id") String productId,
            String name,
            int quantity,
            BigDecimal price
    ) {
    }

    /**
     * Payment details in the order payload.
     */
    public record Payment(
            String method,
            @JsonProperty("transaction_id") String transactionId,
            BigDecimal amount,
            String currency
    ) {
    }

    /**
     * Shipping details in the order payload.
     */
    public record Shipping(
            String method,
            BigDecimal cost,
            @JsonProperty("estimated_delivery") String estimatedDelivery
    ) {
    }
}
