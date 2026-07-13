package com.brahyam.pokemoncardvault.repository;

import com.brahyam.pokemoncardvault.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
}
