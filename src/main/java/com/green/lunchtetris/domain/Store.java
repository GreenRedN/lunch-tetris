package com.green.lunchtetris.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "store")
public class Store {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=80)
    private String name;

    @Column(nullable=false)
    private double busyRatio; // 0~100

    protected Store() {}

    public Store(String name, double busyRatio) {
        this.name = name;
        this.busyRatio = busyRatio;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getBusyRatio() { return busyRatio; }

    public void setBusyRatio(double busyRatio) { this.busyRatio = busyRatio; }
}
