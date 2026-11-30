package com.example.bookstore.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PLACED;

    @Column(nullable = false, length = 500)
    private String shippingAddress;

    // columnDefinition adds a default so existing rows in an older database keep working.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20) default 'COD'")
    private PaymentMethod paymentMethod = PaymentMethod.COD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20) default 'PENDING'")
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(length = 60)
    private String paymentReference;

    private LocalDateTime paidAt;

    private LocalDateTime createdAt = LocalDateTime.now();

    public String getPaymentMethodLabel() {
        return paymentMethod == PaymentMethod.ONLINE ? "Online payment" : "Cash on delivery";
    }

    public String getPaymentLabel() {
        if (status == OrderStatus.CANCELLED && paymentStatus != PaymentStatus.REFUND_PENDING) {
            return "Not charged";
        }
        switch (paymentStatus) {
            case PAID:
                return paymentMethod == PaymentMethod.ONLINE ? "Paid online" : "Paid in cash";
            case FAILED:
                return "Payment failed";
            case REFUND_PENDING:
                return "Refund pending";
            default:
                return paymentMethod == PaymentMethod.ONLINE ? "Awaiting payment" : "Pay on delivery";
        }
    }

    public String getPaymentCss() {
        if (status == OrderStatus.CANCELLED && paymentStatus != PaymentStatus.REFUND_PENDING) {
            return "pay-none";
        }
        switch (paymentStatus) {
            case PAID:
                return "pay-paid";
            case FAILED:
                return "pay-failed";
            case REFUND_PENDING:
                return "pay-refund";
            default:
                return "pay-pending";
        }
    }

    /** True while the customer still has to complete an online payment. */
    public boolean isAwaitingOnlinePayment() {
        return paymentMethod == PaymentMethod.ONLINE
                && status == OrderStatus.PLACED
                && (paymentStatus == PaymentStatus.PENDING || paymentStatus == PaymentStatus.FAILED);
    }

    public void addItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }
}
