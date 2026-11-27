package com.pokedex.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pokedex.dto.PokemonRequest;
import com.pokedex.model.Pokemon;
import com.pokedex.repository.PokemonRepository;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration",
        "app.seed.enabled=false"
})
@AutoConfigureMockMvc
class PokemonControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PokemonRepository pokemonRepository;

    @Test
    void shouldListPokemons() throws Exception {
        when(pokemonRepository.findAll()).thenReturn(List.of(samplePokemon(25, "Pikachu")));

        mockMvc.perform(get("/api/pokemons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(25))
                .andExpect(jsonPath("$[0].name").value("Pikachu"))
                .andExpect(jsonPath("$[0].types[0]").value("Electric"));
    }

    @Test
    void shouldGetPokemonById() throws Exception {
        when(pokemonRepository.findById(25)).thenReturn(Optional.of(samplePokemon(25, "Pikachu")));

        mockMvc.perform(get("/api/pokemons/25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(25))
                .andExpect(jsonPath("$.name").value("Pikachu"));
    }

    @Test
    void shouldReturn404WhenPokemonNotFound() throws Exception {
        when(pokemonRepository.findById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/pokemons/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Pokémon não encontrado: 999"));
    }

    @Test
    void shouldCreatePokemon() throws Exception {
        PokemonRequest request = sampleRequest(null, "Pikachu");
        when(pokemonRepository.findAll()).thenReturn(List.of(samplePokemon(151, "Mew")));
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/pokemons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pokemons/152"))
                .andExpect(jsonPath("$.id").value(152))
                .andExpect(jsonPath("$.name").value("Pikachu"));
    }

    @Test
    void shouldReturn409WhenCreatingDuplicateId() throws Exception {
        PokemonRequest request = sampleRequest(25, "Pikachu");
        when(pokemonRepository.existsById(25)).thenReturn(true);

        mockMvc.perform(post("/api/pokemons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturn400WhenPayloadIsInvalid() throws Exception {
        PokemonRequest request = new PokemonRequest();
        request.setName("");
        request.setHp(300);
        request.setAttack(-1);
        request.setDefense(0);
        request.setSpecialAttack(0);
        request.setSpecialDefense(0);
        request.setSpeed(0);
        request.setTypes(List.of());

        mockMvc.perform(post("/api/pokemons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors").isArray())
                .andExpect(jsonPath("$.fieldErrors").isNotEmpty());
    }

    @Test
    void shouldUpdatePokemon() throws Exception {
        PokemonRequest request = sampleRequest(null, "Raichu");
        when(pokemonRepository.existsById(25)).thenReturn(true);
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(put("/api/pokemons/25")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(25))
                .andExpect(jsonPath("$.name").value("Raichu"));
    }

    @Test
    void shouldReturn404WhenUpdatingMissingPokemon() throws Exception {
        PokemonRequest request = sampleRequest(null, "Missing");
        when(pokemonRepository.existsById(999)).thenReturn(false);

        mockMvc.perform(put("/api/pokemons/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldDeletePokemon() throws Exception {
        when(pokemonRepository.existsById(25)).thenReturn(true);

        mockMvc.perform(delete("/api/pokemons/25"))
                .andExpect(status().isNoContent());

        verify(pokemonRepository).deleteById(25);
    }

    @Test
    void shouldReturn404WhenDeletingMissingPokemon() throws Exception {
        when(pokemonRepository.existsById(999)).thenReturn(false);

        mockMvc.perform(delete("/api/pokemons/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private Pokemon samplePokemon(int id, String name) {
        return new Pokemon(id, name, 35, 55, 40, 50, 50, 90, List.of("Electric"));
    }

    private PokemonRequest sampleRequest(Integer id, String name) {
        PokemonRequest request = new PokemonRequest();
        request.setId(id);
        request.setName(name);
        request.setHp(35);
        request.setAttack(55);
        request.setDefense(40);
        request.setSpecialAttack(50);
        request.setSpecialDefense(50);
        request.setSpeed(90);
        request.setTypes(List.of("Electric"));
        return request;
    }
}
