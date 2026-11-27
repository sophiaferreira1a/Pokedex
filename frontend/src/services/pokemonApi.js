const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

function toUiPokemon(pokemon) {
  return {
    id: pokemon.id,
    name: pokemon.name,
    stats: {
      hp: pokemon.hp,
      attack: pokemon.attack,
      defense: pokemon.defense,
      specialAttack: pokemon.specialAttack,
      specialDefense: pokemon.specialDefense,
      speed: pokemon.speed,
    },
    types: (pokemon.types || []).map((typeName, index) => ({
      id: index,
      name: typeName,
    })),
  };
}

function toApiPokemon(pokemon) {
  return {
    id: pokemon.id ?? null,
    name: pokemon.name,
    hp: Number(pokemon.hp),
    attack: Number(pokemon.attack),
    defense: Number(pokemon.defense),
    specialAttack: Number(pokemon.specialAttack),
    specialDefense: Number(pokemon.specialDefense),
    speed: Number(pokemon.speed),
    types: (pokemon.types || []).map((type) => (typeof type === 'string' ? type : type.name)),
  };
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  if (!response.ok) {
    let message = `Erro na requisição (${response.status})`;
    try {
      const errorBody = await response.json();
      message = errorBody.message || message;
    } catch {
      // Ignora corpo inválido e mantém mensagem padrão.
    }
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }

  if (response.status === 204) return null;
  return response.json();
}

export async function listPokemons() {
  const data = await request('/pokemons');
  return data.map(toUiPokemon);
}

export async function getPokemon(id) {
  const data = await request(`/pokemons/${id}`);
  return toUiPokemon(data);
}

export async function createPokemon(pokemon) {
  const data = await request('/pokemons', {
    method: 'POST',
    body: JSON.stringify(toApiPokemon(pokemon)),
  });
  return toUiPokemon(data);
}

export async function updatePokemon(id, pokemon) {
  const data = await request(`/pokemons/${id}`, {
    method: 'PUT',
    body: JSON.stringify(toApiPokemon(pokemon)),
  });
  return toUiPokemon(data);
}

export async function deletePokemon(id) {
  await request(`/pokemons/${id}`, { method: 'DELETE' });
}

export { toUiPokemon, toApiPokemon };
