package com.brahyam.pokemoncardvault.controller;

import com.brahyam.pokemoncardvault.dto.CardRequest;
import com.brahyam.pokemoncardvault.entity.Card;
import com.brahyam.pokemoncardvault.entity.User;
import com.brahyam.pokemoncardvault.service.CardService;
import com.brahyam.pokemoncardvault.service.PokemonTcgService;
import com.brahyam.pokemoncardvault.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;
    private final UserService userService;
    private final PokemonTcgService pokemonTcgService;


    @GetMapping
    public ResponseEntity<List<Card>> findAll() {
        return ResponseEntity.ok(cardService.findAll());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Card>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(cardService.findByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Card> findById(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Card> save(@RequestBody CardRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByEmail(email);

        Card card = new Card();
        card.setApiCardId(request.getApiCardId());
        card.setCondition(request.getCondition());
        card.setAvailableForTrade(request.isAvailableForTrade());
        card.setUser(user);
        pokemonTcgService.enrichCard(card);

        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.save(card));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Card> update(@PathVariable Long id, @RequestBody CardRequest request) {
        Card card = new Card();
        card.setCondition(request.getCondition());
        card.setAvailableForTrade(request.isAvailableForTrade());
        return ResponseEntity.ok(cardService.update(id, card));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        cardService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}