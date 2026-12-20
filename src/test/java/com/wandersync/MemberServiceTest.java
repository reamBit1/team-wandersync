package com.wandersync;

import com.wandersync.dto.MemberView;
import com.wandersync.service.MemberService;
import com.wandersync.service.TripService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock TripService tripService;
    @Mock MembershipRepository membershipRepo;
    MemberService service;

    @BeforeEach
    void setUp() { service = new MemberService(tripService, membershipRepo); }

    private Trip trip() {
        return new Trip("Hunza", "Hunza", LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 25), 1L);
    }

    @Test
    void adminCanRemoveRegularMember() {
        Membership target = new Membership(new User("b@example.com", "hash", "B"), trip(), TripRole.MEMBER);
        when(membershipRepo.findByIdAndTripId(9L, 5L)).thenReturn(Optional.of(target));

        service.removeMember(5L, 9L, 1L);

        verify(tripService).requireAdmin(5L, 1L);
        verify(membershipRepo).delete(target);
    }

    @Test
    void adminCannotBeRemoved() {
        Membership admin = new Membership(new User("a@example.com", "hash", "A"), trip(), TripRole.ADMIN);
        when(membershipRepo.findByIdAndTripId(9L, 5L)).thenReturn(Optional.of(admin));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.removeMember(5L, 9L, 1L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(membershipRepo, never()).delete(any());
    }

    @Test
    void cannotRemoveMembershipOfAnotherTrip() {
        when(membershipRepo.findByIdAndTripId(9L, 5L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.removeMember(5L, 9L, 1L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(membershipRepo, never()).delete(any());
    }

    @Test
    void memberCannotRemoveAnyone() {
        when(tripService.requireAdmin(5L, 2L))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.removeMember(5L, 9L, 2L));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verifyNoInteractions(membershipRepo);
    }

    @Test
    void listMembersShowsNamesAndRoles() {
        Trip trip = trip();
        when(membershipRepo.findByTripIdOrderByJoinedAtAsc(5L)).thenReturn(List.of(
                new Membership(new User("a@example.com", "hash", "Ayaan"), trip, TripRole.ADMIN),
                new Membership(new User("s@example.com", "hash", "Sara"), trip, TripRole.MEMBER)));

        List<MemberView> members = service.listMembers(5L, 1L);

        verify(tripService).requireMember(5L, 1L);
        assertEquals(2, members.size());
        assertEquals("Ayaan", members.get(0).getDisplayName());
        assertTrue(members.get(0).isAdmin());
        assertEquals("Sara", members.get(1).getDisplayName());
        assertFalse(members.get(1).isAdmin());
    }
}