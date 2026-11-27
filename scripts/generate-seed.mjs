import { readFileSync, mkdirSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const rootDir = path.resolve(__dirname, '..');
const sqlPath = path.join(rootDir, 'Script_Pokedex.sql');
const outDir = path.join(rootDir, 'backend', 'src', 'main', 'resources', 'seed');

const sql = readFileSync(sqlPath, 'utf8');

function extractInsertBlock(tableName) {
  const marker = `INSERT INTO ${tableName}`;
  const start = sql.indexOf(marker);
  if (start === -1) throw new Error(`Tabela não encontrada no SQL: ${tableName}`);
  const valuesIndex = sql.indexOf('VALUES', start);
  const semicolonIndex = sql.indexOf(';', valuesIndex);
  return sql.slice(valuesIndex + 'VALUES'.length, semicolonIndex).trim();
}

function parseTuples(block) {
  const tuples = [];
  let i = 0;
  while (i < block.length) {
    if (block[i] === '(') {
      i++;
      const values = [];
      let current = '';
      let inString = false;
      while (i < block.length) {
        const ch = block[i];
        if (inString) {
          if (ch === "'" && block[i + 1] === "'") {
            // Aspas escapadas no SQL ('') representam uma aspa simples no valor.
            current += "'";
            i += 2;
            continue;
          }
          if (ch === "'") {
            inString = false;
            i++;
            continue;
          }
          current += ch;
          i++;
          continue;
        }

        if (ch === "'") {
          inString = true;
          i++;
          continue;
        }
        if (ch === ',') {
          values.push(parseValue(current.trim()));
          current = '';
          i++;
          continue;
        }
        if (ch === ')') {
          values.push(parseValue(current.trim()));
          tuples.push(values);
          i++;
          break;
        }
        current += ch;
        i++;
      }
    } else {
      i++;
    }
  }
  return tuples;
}

function parseValue(raw) {
  if (raw === 'NULL' || raw === 'null') return null;
  if (/^-?\d+$/.test(raw)) return Number(raw);
  return raw;
}

const pokemonRows = parseTuples(extractInsertBlock('Pokemon'));
const typeRows = parseTuples(extractInsertBlock('Types'));
const relPokemonTypeRows = parseTuples(extractInsertBlock('Rel_Pokemon_Type'));
const trainerRows = parseTuples(extractInsertBlock('Trainers'));
const relTrainerPokemonRows = parseTuples(extractInsertBlock('Rel_Trainer_Pokemon'));

const typesById = new Map(typeRows.map(([id, name]) => [Number(id), name]));

const typeIdsByPokemon = new Map();
for (const [pokemonId, typeId] of relPokemonTypeRows) {
  const id = Number(pokemonId);
  const list = typeIdsByPokemon.get(id) ?? [];
  list.push(Number(typeId));
  typeIdsByPokemon.set(id, list);
}

const pokemons = pokemonRows.map(([id, name, hp, attack, defense, specialAttack, specialDefense, speed]) => {
  const pokemonId = Number(id);
  let typeIds = typeIdsByPokemon.get(pokemonId) ?? [];

  // Correção de dado: Mew (#151) não possui linha em Rel_Pokemon_Type no SQL original.
  // Atribuímos Psychic (ID 11) para manter consistência e documentamos no README.
  if (pokemonId === 151 && typeIds.length === 0) {
    typeIds = [11];
  }

  const types = typeIds.map((typeId) => {
    const typeName = typesById.get(typeId);
    if (!typeName) throw new Error(`Tipo inválido ${typeId} para Pokémon ${pokemonId}`);
    return typeName;
  });

  return {
    _id: pokemonId,
    name,
    hp,
    attack,
    defense,
    specialAttack,
    specialDefense,
    speed,
    types,
  };
});

const types = typeRows
  .map(([id, name]) => ({ _id: Number(id), name }))
  .sort((a, b) => a._id - b._id);

const pokemonIdsByTrainer = new Map();
for (const [trainerId, pokemonId] of relTrainerPokemonRows) {
  const id = Number(trainerId);
  const list = pokemonIdsByTrainer.get(id) ?? [];
  // Preserva repetições intencionalmente: o time pode conter o mesmo Pokémon mais de uma vez.
  list.push(Number(pokemonId));
  pokemonIdsByTrainer.set(id, list);
}

const trainers = trainerRows.map(([id, name, badges]) => ({
  _id: Number(id),
  name,
  badges: Number(badges),
  pokemonIds: pokemonIdsByTrainer.get(Number(id)) ?? [],
}));

mkdirSync(outDir, { recursive: true });
writeFileSync(path.join(outDir, 'pokemons.json'), JSON.stringify(pokemons, null, 2) + '\n');
writeFileSync(path.join(outDir, 'types.json'), JSON.stringify(types, null, 2) + '\n');
writeFileSync(path.join(outDir, 'trainers.json'), JSON.stringify(trainers, null, 2) + '\n');

console.log(`Gerado: ${pokemons.length} pokemons, ${types.length} types, ${trainers.length} trainers`);
console.log(`Saída: ${outDir}`);

const mew = pokemons.find((p) => p._id === 151);
console.log(`Mew tipos: ${JSON.stringify(mew?.types)}`);
const koga = trainers.find((t) => t._id === 6);
console.log(`Koga pokemonIds: ${JSON.stringify(koga?.pokemonIds)}`);
const lance = trainers.find((t) => t._id === 12);
console.log(`Lance pokemonIds: ${JSON.stringify(lance?.pokemonIds)}`);
