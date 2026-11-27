package com.pokedex.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pokedex.exception.DuplicateResourceException;
import com.pokedex.exception.ResourceNotFoundException;
import com.pokedex.model.Pokemon;
import com.pokedex.repository.PokemonRepository;

@Service
public class PokemonService {

    private final PokemonRepository repository;

    public PokemonService(PokemonRepository repository) {
        this.repository = repository;
    }

    public List<Pokemon> findAll() {
        return repository.findAll();
    }

    public Pokemon findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokémon não encontrado: " + id));
    }

    public Pokemon create(Pokemon pokemon) {
        if (pokemon.getId() == null) {
            pokemon.setId(nextId());
        } else if (repository.existsById(pokemon.getId())) {
            throw new DuplicateResourceException("Já existe um Pokémon com id: " + pokemon.getId());
        }
        return repository.save(pokemon);
    }

    public Pokemon update(Integer id, Pokemon pokemon) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Pokémon não encontrado: " + id);
        }
        pokemon.setId(id);
        return repository.save(pokemon);
    }

    public void delete(Integer id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Pokémon não encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private int nextId() {
        return repository.findAll().stream()
                .mapToInt(Pokemon::getId)
                .max()
                .orElse(0) + 1;
    }
}
