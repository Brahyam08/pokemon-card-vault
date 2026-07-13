package com.brahyam.pokemoncardvault.controller;

import com.brahyam.pokemoncardvault.dto.TradeRequest;
import com.brahyam.pokemoncardvault.entity.Card;
import com.brahyam.pokemoncardvault.entity.Trade;
import com.brahyam.pokemoncardvault.entity.User;
import com.brahyam.pokemoncardvault.service.CardService;
import com.brahyam.pokemoncardvault.service.TradeService;
import com.brahyam.pokemoncardvault.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;
    private final CardService cardService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<Trade> propose(@RequestBody TradeRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User proposer = userService.findByEmail(email);
        User receiver = userService.findById(request.getReceiverUserId());
        Card offeredCard = cardService.findById(request.getOfferedCardId());
        Card requestedCard = cardService.findById(request.getRequestedCardId());

        Trade trade = new Trade();
        trade.setProposerUser(proposer);
        trade.setReceiverUser(receiver);
        trade.setOfferedCard(offeredCard);
        trade.setRequestedCard(requestedCard);

        return ResponseEntity.status(HttpStatus.CREATED).body(tradeService.propose(trade));
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<Trade> accept(@PathVariable Long id) {
        return ResponseEntity.ok(tradeService.accept(id));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<Trade> reject(@PathVariable Long id) {
        return ResponseEntity.ok(tradeService.reject(id));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Trade> complete(@PathVariable Long id) {
        return ResponseEntity.ok(tradeService.complete(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trade> findById(@PathVariable Long id) {
        return ResponseEntity.ok(tradeService.findById(id));
    }

}