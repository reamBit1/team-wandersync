package com.wandersync;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "memberships")
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripRole role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    protected Membership() { } // required by JPA

    public Membership(User user, Trip trip, TripRole role) {
        this.user = user;
        this.trip = trip;
        this.role = role;
    }

    @PrePersist
    protected void onCreate() { this.joinedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Trip getTrip() { return trip; }
    public TripRole getRole() { return role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}