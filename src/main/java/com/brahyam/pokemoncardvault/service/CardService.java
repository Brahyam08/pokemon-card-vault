package com.brahyam.pokemoncardvault.service;

import com.brahyam.pokemoncardvault.entity.Card;
import com.brahyam.pokemoncardvault.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;

    public List<Card> findAll() {
        return cardRepository.findAll();
    }

    public List<Card> findByUserId(Long userId) {
        return cardRepository.findByUserId(userId);
    }

    public Card findById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Carta no encontrada"));
    }

    public Card save(Card card) {
        return cardRepository.save(card);
    }

    public Card update(Long id, Card updatedCard) {
        Card existing = findById(id);
        existing.setCondition(updatedCard.getCondition());
        existing.setAvailableForTrade(updatedCard.isAvailableForTrade());
        existing.setMarketPrice(updatedCard.getMarketPrice());
        return cardRepository.save(existing);
    }

    public void deleteById(Long id) {
        findById(id);
        cardRepository.deleteById(id);
    }

}