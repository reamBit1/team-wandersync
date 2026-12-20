package com.wandersync.service;

import com.wandersync.Membership;
import com.wandersync.MembershipRepository;
import com.wandersync.TripRole;
import com.wandersync.dto.MemberView;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MemberService {

    private final TripService tripService;
    private final MembershipRepository membershipRepository;

    public MemberService(TripService tripService, MembershipRepository membershipRepository) {
        this.tripService = tripService;
        this.membershipRepository = membershipRepository;
    }

    /** FR-16. Any member of the trip may see the member list. Others get 404 (FR-18). */
    @Transactional(readOnly = true)
    public List<MemberView> listMembers(Long tripId, Long userId) {
        tripService.requireMember(tripId, userId);
        return membershipRepository.findByTripIdOrderByJoinedAtAsc(tripId).stream()
                .map(m -> new MemberView(m.getId(), m.getUser().getDisplayName(), m.getRole(),
                        userId.equals(m.getUser().getId())))
                .toList();
    }

    /** FR-16. Only the Admin can remove a member. The Admin cannot be removed. */
    @Transactional
    public void removeMember(Long tripId, Long membershipId, Long actingUserId) {
        tripService.requireAdmin(tripId, actingUserId);

        Membership target = membershipRepository.findByIdAndTripId(membershipId, tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));

        if (target.getRole() == TripRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The trip admin cannot be removed");
        }

        // TODO (SRS open question): only allow removal when the member's net balance is zero.
        // There are no expenses yet, so this check comes in a later epic.

        membershipRepository.delete(target);
    }
}