package com.green.lunchtetris.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
public class Payment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(nullable=false)
    private int amount;

    @Convert(converter = PaymentProviderConverter.class)
    @Column(nullable=false, length=20)
    private PaymentProvider provider;

    @Column(length=80)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private PaymentStatus status;

    @Column(nullable=false)
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;

    // ✅ 환불 처리 시각(실습용)
    private LocalDateTime refundedAt;

    protected Payment() {}

    public Payment(AppUser user, int amount, PaymentProvider provider, String transactionId) {
        this.user = user;
        this.amount = amount;
        this.provider = (provider == null ? PaymentProvider.MOCK : provider);
        this.transactionId = transactionId;
        this.status = PaymentStatus.PAID; // 실습용: "결제완료"로 바로 찍어둠
        this.createdAt = LocalDateTime.now();
        this.paidAt = this.createdAt;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public int getAmount() { return amount; }
    public PaymentProvider getProvider() { return provider; }
    public String getTransactionId() { return transactionId; }
    public PaymentStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public LocalDateTime getRefundedAt() { return refundedAt; }

    public void refund() {
        if (this.status == PaymentStatus.REFUNDED) return;
        this.status = PaymentStatus.REFUNDED;
        this.refundedAt = LocalDateTime.now();
    }
}
