package com.pokedex.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pokedex.dto.PokemonRequest;
import com.pokedex.model.Pokemon;
import com.pokedex.service.PokemonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Pokemon>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pokemon> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<Pokemon> create(@Valid @RequestBody PokemonRequest request) {
        Pokemon created = service.create(toModel(request));
        URI location = URI.create("/api/pokemons/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pokemon> update(@PathVariable Integer id, @Valid @RequestBody PokemonRequest request) {
        return ResponseEntity.ok(service.update(id, toModel(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Pokemon toModel(PokemonRequest request) {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(request.getId());
        pokemon.setName(request.getName());
        pokemon.setHp(request.getHp());
        pokemon.setAttack(request.getAttack());
        pokemon.setDefense(request.getDefense());
        pokemon.setSpecialAttack(request.getSpecialAttack());
        pokemon.setSpecialDefense(request.getSpecialDefense());
        pokemon.setSpeed(request.getSpeed());
        pokemon.setTypes(request.getTypes());
        return pokemon;
    }
}
