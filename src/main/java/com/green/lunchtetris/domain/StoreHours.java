package com.green.lunchtetris.domain;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(
    name = "store_hours",
    // ✅ 물리 컬럼명 기준으로 명시 (Hibernate 네이밍 전략 차이로 인한 DDL 에러 방지)
    uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "day_of_week"})
)
public class StoreHours {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch = FetchType.LAZY)
    @JoinColumn(name="store_id", nullable=false)
    private Store store;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable=false, length=10)
    private DayOfWeek dayOfWeek;

    @Column(nullable=false) private LocalTime openTime;
    @Column(nullable=false) private LocalTime closeTime;

    private LocalTime breakStart;
    private LocalTime breakEnd;

    @Column(nullable=false)
    private boolean closed;

    protected StoreHours() {}

    public StoreHours(Store store, DayOfWeek dayOfWeek, LocalTime openTime, LocalTime closeTime,
                      LocalTime breakStart, LocalTime breakEnd, boolean closed) {
        this.store = store;
        this.dayOfWeek = dayOfWeek;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.breakStart = breakStart;
        this.breakEnd = breakEnd;
        this.closed = closed;
    }

    public Long getId() { return id; }
    public Store getStore() { return store; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getOpenTime() { return openTime; }
    public LocalTime getCloseTime() { return closeTime; }
    public LocalTime getBreakStart() { return breakStart; }
    public LocalTime getBreakEnd() { return breakEnd; }
    public boolean isClosed() { return closed; }

    public void update(LocalTime openTime, LocalTime closeTime, LocalTime breakStart, LocalTime breakEnd, boolean closed) {
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.breakStart = breakStart;
        this.breakEnd = breakEnd;
        this.closed = closed;
    }
}
