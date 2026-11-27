package com.pokedex.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.pokedex.model.Pokemon;

public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    List<Pokemon> findByTypesContainingIgnoreCase(String type);

    List<Pokemon> findByNameContainingIgnoreCase(String name);
}
