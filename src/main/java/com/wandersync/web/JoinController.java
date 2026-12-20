package com.wandersync.web;

import com.wandersync.config.AppUserDetails;
import com.wandersync.service.InvalidInviteException;
import com.wandersync.service.TripService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class JoinController {

    private final TripService tripService;

    public JoinController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping("/join/{code}")
    public String join(@PathVariable String code,
                       @AuthenticationPrincipal AppUserDetails principal,
                       HttpServletResponse response) {
        try {
            Long tripId = tripService.joinByInviteCode(code, principal.getId());
            return "redirect:/trips/" + tripId;
        } catch (InvalidInviteException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "join-error";
        }
    }
}