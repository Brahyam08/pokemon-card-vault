package com.brahyam.pokemoncardvault.controller;

import com.brahyam.pokemoncardvault.dto.PokemonCardResult;
import com.brahyam.pokemoncardvault.service.PokemonTcgService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pokemon")
@RequiredArgsConstructor
public class PokemonController {

    private final PokemonTcgService pokemonTcgService;

    @GetMapping("/search")
    public ResponseEntity<List<PokemonCardResult>> search(@RequestParam String name) {
        return ResponseEntity.ok(pokemonTcgService.searchCards(name));
    }

}