package com.wandersync.dto;

import com.wandersync.TripRole;

/** What the trip page needs to show one member. */
public class MemberView {

    private final Long membershipId;
    private final String displayName;
    private final TripRole role;
    private final boolean self;

    public MemberView(Long membershipId, String displayName, TripRole role, boolean self) {
        this.membershipId = membershipId;
        this.displayName = displayName;
        this.role = role;
        this.self = self;
    }

    public Long getMembershipId() { return membershipId; }
    public String getDisplayName() { return displayName; }
    public TripRole getRole() { return role; }
    public boolean isAdmin() { return role == TripRole.ADMIN; }
    public boolean isSelf() { return self; }
}