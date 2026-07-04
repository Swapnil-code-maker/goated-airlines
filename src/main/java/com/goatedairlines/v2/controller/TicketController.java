package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.response.TicketResponse;
import com.goatedairlines.v2.security.AppUserPrincipal;
import com.goatedairlines.v2.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Port of v1.0's {@code TicketGenerator} boarding-pass display.
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/{pnr}")
    @Operation(summary = "Get the e-ticket / boarding pass for a PNR", description = "Only the owning user can retrieve their ticket.")
    public ResponseEntity<TicketResponse> getTicketByPnr(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable String pnr
    ) {
        return ResponseEntity.ok(ticketService.getTicketByPnr(principal.getUserId(), pnr));
    }

}
