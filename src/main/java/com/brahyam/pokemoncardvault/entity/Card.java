package com.brahyam.pokemoncardvault.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cards")

public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String apiCardId;

    @Column(nullable = true)
    private String name;

    @Column
    private String supertype;

    @Column
    private String types;

    @Column
    private String number;

    @Column
    private String rarity;

    @Column
    private String set;

    @Column
    private String images;

    @Column
    private Double marketPrice;

    @Column
    private boolean availableForTrade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Condition condition;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}