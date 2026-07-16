package com.brahyam.pokemoncardvault.service;

import com.brahyam.pokemoncardvault.dto.PokemonCardResult;
import com.brahyam.pokemoncardvault.entity.Card;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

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

    public List<PokemonCardResult> searchCards(String name) {
        List<PokemonCardResult> results = new ArrayList<>();

        try {
            String url = API_URL + "?q=name:" + name + "&pageSize=20";
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode dataArray = root.get("data");

            for (JsonNode card : dataArray) {
                PokemonCardResult result = new PokemonCardResult();
                result.setApiCardId(card.get("id").asText());
                result.setName(card.get("name").asText());
                result.setSet(card.get("set").get("name").asText());
                result.setRarity(card.has("rarity") ? card.get("rarity").asText() : null);
                result.setImages(card.get("images").get("small").asText());

                if (card.has("cardmarket")) {
                    JsonNode prices = card.get("cardmarket").get("prices");
                    result.setMarketPrice(prices.has("averageSellPrice") ? prices.get("averageSellPrice").asDouble() : null);
                }

                results.add(result);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error al buscar cartas: " + e.getMessage());
        }

        return results;
    }

}