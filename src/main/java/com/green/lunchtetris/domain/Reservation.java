package com.green.lunchtetris.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    // ✅ 예약 1건 = 결제 1건
    @OneToOne(optional=false, fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable=false, unique=true)
    private Payment payment;

    @Column(nullable=false)
    private String storeName;

    @Column(nullable=false)
    private LocalDateTime startAt;

    @Column(nullable=false)
    private LocalDateTime endAt;

    @Column(nullable=false)
    private int partySize;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private ReservationStatus status;

    protected Reservation() {}

    public Reservation(AppUser user, Payment payment, String storeName,
                       LocalDateTime startAt, LocalDateTime endAt, int partySize) {
        this.user = user;
        this.payment = payment;
        this.storeName = storeName;
        this.startAt = startAt;
        this.endAt = endAt;
        this.partySize = partySize;
        this.status = ReservationStatus.CONFIRMED;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Payment getPayment() { return payment; }
    public String getStoreName() { return storeName; }
    public LocalDateTime getStartAt() { return startAt; }
    public LocalDateTime getEndAt() { return endAt; }
    public int getPartySize() { return partySize; }
    public ReservationStatus getStatus() { return status; }

    public void cancel() { this.status = ReservationStatus.CANCELED; }
}
