package com.brahyam.pokemoncardvault.dto;

import com.brahyam.pokemoncardvault.entity.Condition;
import lombok.Data;

@Data
public class CardRequest {
    private String apiCardId;
    private Condition condition;
    private boolean availableForTrade;
}
