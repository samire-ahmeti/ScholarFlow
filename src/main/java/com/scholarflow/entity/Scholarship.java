package com.scholarflow.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "scholarships")
public class Scholarship {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "created_by")
    private Long createdBy;
    private String title;
    @Column(columnDefinition = "text")
    private String description;
    private String category;
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;
    private int quota;
    @Column(name = "start_date")
    private Instant startDate;
    private Instant deadline;
    private String status;
    @Column(name = "published_at")
    private Instant publishedAt;

    protected Scholarship() {}
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getAmount() { return amount; }
    public int getQuota() { return quota; }
    public Instant getDeadline() { return deadline; }
}
