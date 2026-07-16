package com.brahyam.pokemoncardvault.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PokemonCardResult {
    private String apiCardId;
    private String name;
    private String set;
    private String rarity;
    private String images;
    private Double marketPrice;
}