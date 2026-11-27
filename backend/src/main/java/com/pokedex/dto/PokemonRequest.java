package com.pokedex.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public class PokemonRequest {

    private Integer id;

    @NotBlank(message = "O nome é obrigatório")
    private String name;

    @Min(value = 0, message = "HP deve ser entre 0 e 255")
    @Max(value = 255, message = "HP deve ser entre 0 e 255")
    private int hp;

    @Min(value = 0, message = "Attack deve ser entre 0 e 255")
    @Max(value = 255, message = "Attack deve ser entre 0 e 255")
    private int attack;

    @Min(value = 0, message = "Defense deve ser entre 0 e 255")
    @Max(value = 255, message = "Defense deve ser entre 0 e 255")
    private int defense;

    @Min(value = 0, message = "Special Attack deve ser entre 0 e 255")
    @Max(value = 255, message = "Special Attack deve ser entre 0 e 255")
    private int specialAttack;

    @Min(value = 0, message = "Special Defense deve ser entre 0 e 255")
    @Max(value = 255, message = "Special Defense deve ser entre 0 e 255")
    private int specialDefense;

    @Min(value = 0, message = "Speed deve ser entre 0 e 255")
    @Max(value = 255, message = "Speed deve ser entre 0 e 255")
    private int speed;

    @NotEmpty(message = "O Pokémon deve ter ao menos um tipo")
    private List<@NotBlank(message = "O tipo não pode ser vazio") String> types;

    public PokemonRequest() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getAttack() { return attack; }
    public void setAttack(int attack) { this.attack = attack; }
    public int getDefense() { return defense; }
    public void setDefense(int defense) { this.defense = defense; }
    public int getSpecialAttack() { return specialAttack; }
    public void setSpecialAttack(int specialAttack) { this.specialAttack = specialAttack; }
    public int getSpecialDefense() { return specialDefense; }
    public void setSpecialDefense(int specialDefense) { this.specialDefense = specialDefense; }
    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = speed; }
    public List<String> getTypes() { return types; }
    public void setTypes(List<String> types) { this.types = types; }
}
