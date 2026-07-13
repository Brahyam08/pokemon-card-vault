package com.brahyam.pokemoncardvault.service;

import com.brahyam.pokemoncardvault.entity.Card;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class PokemonTcgService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final String API_URL = "https://api.pokemontcg.io/v2/cards/";

    public Card enrichCard(Card card) {
        try {
            String response = restTemplate.getForObject(API_URL + card.getApiCardId(), String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode data = root.get("data");

            card.setName(data.get("name").asText());
            card.setSupertype(data.get("supertype").asText());
            card.setNumber(data.get("number").asText());
            card.setRarity(data.has("rarity") ? data.get("rarity").asText() : null);
            card.setTypes(data.has("types") ? data.get("types").get(0).asText() : null);
            card.setSet(data.get("set").get("name").asText());
            card.setImages(data.get("images").get("small").asText());

            if (data.has("cardmarket")) {
                JsonNode prices = data.get("cardmarket").get("prices");
                card.setMarketPrice(prices.get("averageSellPrice").asDouble());
            }

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener datos de la carta: " + e.getMessage());
        }

        return card;
    }

}