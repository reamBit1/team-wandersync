package com.wandersync;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
    List<Membership> findByUserId(Long userId);
    List<Membership> findByTripId(Long tripId);
    Optional<Membership> findByUserIdAndTripId(Long userId, Long tripId);
    boolean existsByUserIdAndTripId(Long userId, Long tripId);

    /** Loads the users together with the memberships (open-in-view is off, so no lazy loading in templates). */
    @EntityGraph(attributePaths = "user")
    List<Membership> findByTripIdOrderByJoinedAtAsc(Long tripId);

    /** Makes sure the membership really belongs to this trip. */
    Optional<Membership> findByIdAndTripId(Long id, Long tripId);
}