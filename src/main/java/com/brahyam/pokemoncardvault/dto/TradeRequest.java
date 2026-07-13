package com.brahyam.pokemoncardvault.dto;

import lombok.Data;

@Data
public class TradeRequest {
    private Long offeredCardId;
    private Long requestedCardId;
    private Long receiverUserId;
}
