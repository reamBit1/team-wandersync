package com.wandersync.web;

import com.wandersync.Membership;
import com.wandersync.Trip;
import com.wandersync.TripRole;
import com.wandersync.config.AppUserDetails;
import com.wandersync.dto.TripForm;
import com.wandersync.service.MemberService;
import com.wandersync.service.TripService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@Controller
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;
    private final MemberService memberService;

    public TripController(TripService tripService, MemberService memberService) {
        this.tripService = tripService;
        this.memberService = memberService;
    }

    @ModelAttribute("currencies")
    public List<String> currencies() {
        return List.of("PKR", "USD", "EUR", "GBP", "AED", "SAR");
    }

    @GetMapping("/new")
    public String newTripForm(Model model) {
        model.addAttribute("tripForm", new TripForm());
        return "trip-form";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal AppUserDetails principal,
                         @Valid @ModelAttribute("tripForm") TripForm form,
                         BindingResult result) {
        if (form.getStartDate() != null && form.getEndDate() != null
                && form.getEndDate().isBefore(form.getStartDate())) {
            result.rejectValue("endDate", "dates.invalid", "End date must be on or after the start date.");
        }
        if (result.hasErrors()) {
            return "trip-form";
        }
        Trip trip = tripService.createTrip(form, principal.getId());
        return "redirect:/trips/" + trip.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal AppUserDetails principal,
                         Model model) {
        Membership membership = tripService.requireMember(id, principal.getId());
        Trip trip = tripService.getTripForMember(id, principal.getId());
        boolean isAdmin = membership.getRole() == TripRole.ADMIN;
        model.addAttribute("trip", trip);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("members", memberService.listMembers(id, principal.getId()));
        if (isAdmin && trip.getInviteCode() != null) {
            model.addAttribute("inviteUrl", ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/join/{code}").buildAndExpand(trip.getInviteCode()).toUriString());
        }
        return "trip-detail";
    }

    @PostMapping("/{id}/invite/regenerate")
    public String regenerateInvite(@PathVariable Long id,
                                   @AuthenticationPrincipal AppUserDetails principal) {
        tripService.regenerateInviteCode(id, principal.getId());
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/invite/revoke")
    public String revokeInvite(@PathVariable Long id,
                               @AuthenticationPrincipal AppUserDetails principal) {
        tripService.revokeInviteCode(id, principal.getId());
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/members/{membershipId}/remove")
    public String removeMember(@PathVariable Long id,
                               @PathVariable Long membershipId,
                               @AuthenticationPrincipal AppUserDetails principal,
                               RedirectAttributes redirectAttributes) {
        memberService.removeMember(id, membershipId, principal.getId());
        redirectAttributes.addFlashAttribute("message", "Member removed.");
        return "redirect:/trips/" + id;
    }
}