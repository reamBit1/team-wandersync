package com.wandersync.service;

import com.wandersync.Membership;
import com.wandersync.MembershipRepository;
import com.wandersync.Trip;
import com.wandersync.TripRepository;
import com.wandersync.TripRole;
import com.wandersync.User;
import com.wandersync.UserRepository;
import com.wandersync.dto.TripForm;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public TripService(TripRepository tripRepository,
                       MembershipRepository membershipRepository,
                       UserRepository userRepository) {
        this.tripRepository = tripRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    /** FR-02. The creator becomes the ADMIN. Trip and membership are saved together or not at all. */
    @Transactional
    public Trip createTrip(TripForm form, Long userId) {
        if (form.getEndDate().isBefore(form.getStartDate())) {
            throw new IllegalArgumentException("End date must be on or after the start date.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Trip trip = new Trip(form.getName().trim(), form.getDestination().trim(),
                form.getStartDate(), form.getEndDate(), userId);
        trip.setCurrency(form.getCurrency().trim().toUpperCase(Locale.ROOT));
        trip.setInviteCode(UUID.randomUUID().toString());
        tripRepository.save(trip);

        membershipRepository.save(new Membership(user, trip, TripRole.ADMIN));
        return trip;
    }

    /** FR-18. Only members may see a trip. Others get a 404 (we do not reveal that the trip exists). */
    @Transactional(readOnly = true)
    public Membership requireMember(Long tripId, Long userId) {
        return membershipRepository.findByUserIdAndTripId(userId, tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    }

    @Transactional(readOnly = true)
    public Trip getTripForMember(Long tripId, Long userId) {
        requireMember(tripId, userId);
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    }
        /** Only the Admin may manage the invite link (business rule 4). */
    @Transactional(readOnly = true)
    public Membership requireAdmin(Long tripId, Long userId) {
        Membership membership = requireMember(tripId, userId);
        if (membership.getRole() != TripRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the trip admin can do this");
        }
        return membership;
    }

    /** FR-03 / FR-17. Makes a new link. The old link stops working. */
    @Transactional
    public String regenerateInviteCode(Long tripId, Long userId) {
        requireAdmin(tripId, userId);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
        trip.setInviteCode(UUID.randomUUID().toString());
        return trip.getInviteCode();
    }

    /** FR-17. Turns the link off. */
    @Transactional
    public void revokeInviteCode(Long tripId, Long userId) {
        requireAdmin(tripId, userId);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
        trip.setInviteCode(null);
    }
        /** FR-15 / FR-17. Joins the trip as MEMBER. If the user is already in, nothing changes. Returns the trip id. */
    @Transactional
    public Long joinByInviteCode(String code, Long userId) {
        if (code == null || code.isBlank()) {
            throw new InvalidInviteException();
        }
        Trip trip = tripRepository.findByInviteCode(code)
                .orElseThrow(InvalidInviteException::new);

        boolean alreadyMember = membershipRepository
                .findByUserIdAndTripId(userId, trip.getId()).isPresent();
        if (!alreadyMember) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            membershipRepository.save(new Membership(user, trip, TripRole.MEMBER));
        }
        return trip.getId();
    }
}