package com.brahyam.pokemoncardvault.service;

import com.brahyam.pokemoncardvault.entity.Card;
import com.brahyam.pokemoncardvault.entity.Trade;
import com.brahyam.pokemoncardvault.entity.TradeStatus;
import com.brahyam.pokemoncardvault.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final CardService cardService;

    public Trade propose(Trade trade) {
        trade.setStatus(TradeStatus.PROPOSED);
        trade.setCreatedAt(LocalDateTime.now());
        return tradeRepository.save(trade);
    }

    public Trade findById(Long id) {
        return tradeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trade no encontrado"));
    }

    public Trade accept(Long id) {
        Trade trade = findById(id);
        trade.setStatus(TradeStatus.ACCEPTED);
        return tradeRepository.save(trade);
    }

    public Trade reject(Long id) {
        Trade trade = findById(id);
        trade.setStatus(TradeStatus.REJECTED);
        trade.setRejectedAt(LocalDateTime.now());
        return tradeRepository.save(trade);
    }

    public Trade complete(Long id) {
        Trade trade = findById(id);

        Card offeredCard = trade.getOfferedCard();
        Card requestCard = trade.getRequestedCard();

        offeredCard.setUser(trade.getReceiverUser());
        requestCard.setUser(trade.getProposerUser());

        cardService.save(offeredCard);
        cardService.save(requestCard);

        trade.setStatus(TradeStatus.COMPLETED);
        return tradeRepository.save(trade);
    }

}