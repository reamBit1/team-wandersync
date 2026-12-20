package com.wandersync;

import com.wandersync.dto.TripForm;
import com.wandersync.service.TripService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock TripRepository tripRepo;
    @Mock MembershipRepository membershipRepo;
    @Mock UserRepository userRepo;
    TripService service;

    @BeforeEach
    void setUp() { service = new TripService(tripRepo, membershipRepo, userRepo); }

    private TripForm validForm() {
        TripForm f = new TripForm();
        f.setName("  Hunza Trip ");
        f.setDestination(" Hunza ");
        f.setStartDate(LocalDate.of(2026, 12, 23));
        f.setEndDate(LocalDate.of(2026, 12, 25));
        f.setCurrency("pkr");
        return f;
    }

    @Test
    void createTripMakesCreatorAdminAndSetsInviteCode() {
        User user = new User("ayaan@example.com", "hash", "Ayaan");
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(tripRepo.save(any(Trip.class))).thenAnswer(i -> i.getArgument(0));

        Trip trip = service.createTrip(validForm(), 1L);

        assertEquals("Hunza Trip", trip.getName());
        assertEquals("Hunza", trip.getDestination());
        assertEquals("PKR", trip.getCurrency());
        assertEquals(TripStatus.DRAFT, trip.getStatus());
        assertEquals(1L, (long) trip.getCreatedBy());
        assertNotNull(trip.getInviteCode());

        ArgumentCaptor<Membership> captor = ArgumentCaptor.forClass(Membership.class);
        verify(membershipRepo).save(captor.capture());
        assertEquals(TripRole.ADMIN, captor.getValue().getRole());
        assertSame(user, captor.getValue().getUser());
    }

    @Test
    void createTripRejectsEndDateBeforeStartDate() {
        TripForm form = validForm();
        form.setEndDate(LocalDate.of(2026, 12, 20));

        assertThrows(IllegalArgumentException.class, () -> service.createTrip(form, 1L));
        verify(tripRepo, never()).save(any());
        verifyNoInteractions(membershipRepo);
    }

    @Test
    void createTripAllowsSingleDayTrip() {
        TripForm form = validForm();
        form.setEndDate(form.getStartDate());
        when(userRepo.findById(1L)).thenReturn(Optional.of(new User("a@example.com", "hash", "A")));
        when(tripRepo.save(any(Trip.class))).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() -> service.createTrip(form, 1L));
    }

    @Test
    void requireMemberRejectsNonMemberWith404() {
        when(membershipRepo.findByUserIdAndTripId(2L, 1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.requireMember(1L, 2L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getTripForMemberDoesNotLoadTripForNonMember() {
        when(membershipRepo.findByUserIdAndTripId(2L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.getTripForMember(1L, 2L));
        verify(tripRepo, never()).findById(any());
    }

    @Test
    void getTripForMemberReturnsTripForMember() {
        User user = new User("a@example.com", "hash", "A");
        Trip trip = new Trip("Hunza", "Hunza", LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 25), 1L);
        when(membershipRepo.findByUserIdAndTripId(1L, 5L))
                .thenReturn(Optional.of(new Membership(user, trip, TripRole.MEMBER)));
        when(tripRepo.findById(5L)).thenReturn(Optional.of(trip));

        assertSame(trip, service.getTripForMember(5L, 1L));
    }
        @Test
    void regenerateInviteCodeChangesCodeForAdmin() {
        User user = new User("a@example.com", "hash", "A");
        Trip trip = new Trip("Hunza", "Hunza", LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 25), 1L);
        trip.setInviteCode("old-code");
        when(membershipRepo.findByUserIdAndTripId(1L, 5L))
                .thenReturn(Optional.of(new Membership(user, trip, TripRole.ADMIN)));
        when(tripRepo.findById(5L)).thenReturn(Optional.of(trip));

        String code = service.regenerateInviteCode(5L, 1L);

        assertNotEquals("old-code", code);
        assertEquals(code, trip.getInviteCode());
    }

    @Test
    void revokeInviteCodeClearsCodeForAdmin() {
        User user = new User("a@example.com", "hash", "A");
        Trip trip = new Trip("Hunza", "Hunza", LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 25), 1L);
        trip.setInviteCode("some-code");
        when(membershipRepo.findByUserIdAndTripId(1L, 5L))
                .thenReturn(Optional.of(new Membership(user, trip, TripRole.ADMIN)));
        when(tripRepo.findById(5L)).thenReturn(Optional.of(trip));

        service.revokeInviteCode(5L, 1L);

        assertNull(trip.getInviteCode());
    }

    @Test
    void memberCannotChangeInviteLink() {
        User user = new User("b@example.com", "hash", "B");
        Trip trip = new Trip("Hunza", "Hunza", LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 25), 1L);
        when(membershipRepo.findByUserIdAndTripId(2L, 5L))
                .thenReturn(Optional.of(new Membership(user, trip, TripRole.MEMBER)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.regenerateInviteCode(5L, 2L));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(tripRepo, never()).findById(any());
    }
        @Test
    void joinByInviteCodeAddsNewMemberAsMember() {
        User user = new User("b@example.com", "hash", "B");
        Trip trip = mock(Trip.class);
        when(trip.getId()).thenReturn(5L);
        when(tripRepo.findByInviteCode("abc")).thenReturn(Optional.of(trip));
        when(membershipRepo.findByUserIdAndTripId(2L, 5L)).thenReturn(Optional.empty());
        when(userRepo.findById(2L)).thenReturn(Optional.of(user));

        Long tripId = service.joinByInviteCode("abc", 2L);

        assertEquals(5L, (long) tripId);
        ArgumentCaptor<Membership> captor = ArgumentCaptor.forClass(Membership.class);
        verify(membershipRepo).save(captor.capture());
        assertEquals(TripRole.MEMBER, captor.getValue().getRole());
        assertSame(user, captor.getValue().getUser());
    }

    @Test
    void joinByInviteCodeDoesNotAddTwice() {
        User user = new User("b@example.com", "hash", "B");
        Trip trip = mock(Trip.class);
        when(trip.getId()).thenReturn(5L);
        when(tripRepo.findByInviteCode("abc")).thenReturn(Optional.of(trip));
        when(membershipRepo.findByUserIdAndTripId(2L, 5L))
                .thenReturn(Optional.of(new Membership(user, trip, TripRole.MEMBER)));

        Long tripId = service.joinByInviteCode("abc", 2L);

        assertEquals(5L, (long) tripId);
        verify(membershipRepo, never()).save(any());
    }

    @Test
    void joinByInviteCodeRejectsUnknownCode() {
        when(tripRepo.findByInviteCode("nope")).thenReturn(Optional.empty());

        assertThrows(com.wandersync.service.InvalidInviteException.class,
                () -> service.joinByInviteCode("nope", 2L));
        verify(membershipRepo, never()).save(any());
    }

    @Test
    void joinByInviteCodeRejectsBlankCode() {
        assertThrows(com.wandersync.service.InvalidInviteException.class,
                () -> service.joinByInviteCode(" ", 2L));
        verifyNoInteractions(tripRepo);
    }
}