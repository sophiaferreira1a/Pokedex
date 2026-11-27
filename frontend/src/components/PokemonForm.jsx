import { useState } from 'react';
import { types as allTypes } from '../data/staticData';
import '../css/PokemonForm.css';

const TYPE_OPTIONS = allTypes.filter((type) => type.name !== 'Typeless');

const EMPTY_FORM = {
  id: '',
  name: '',
  hp: '',
  attack: '',
  defense: '',
  specialAttack: '',
  specialDefense: '',
  speed: '',
  types: [],
};

function normalizeInitial(pokemon) {
  if (!pokemon) return EMPTY_FORM;
  return {
    id: pokemon.id ?? '',
    name: pokemon.name ?? '',
    hp: pokemon.stats?.hp ?? pokemon.hp ?? '',
    attack: pokemon.stats?.attack ?? pokemon.attack ?? '',
    defense: pokemon.stats?.defense ?? pokemon.defense ?? '',
    specialAttack: pokemon.stats?.specialAttack ?? pokemon.specialAttack ?? '',
    specialDefense: pokemon.stats?.specialDefense ?? pokemon.specialDefense ?? '',
    speed: pokemon.stats?.speed ?? pokemon.speed ?? '',
    types: (pokemon.types || []).map((type) => (typeof type === 'string' ? type : type.name)),
  };
}

function PokemonForm({ initialPokemon, onSubmit, onCancel, title, submitLabel }) {
  const [form, setForm] = useState(() => normalizeInitial(initialPokemon));
  const [errors, setErrors] = useState([]);
  const [submitting, setSubmitting] = useState(false);

  const isEdit = Boolean(initialPokemon?.id);

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  function toggleType(typeName) {
    setForm((current) => {
      const selected = current.types.includes(typeName)
        ? current.types.filter((name) => name !== typeName)
        : [...current.types, typeName];
      return { ...current, types: selected };
    });
  }

  function validate() {
    const nextErrors = [];
    if (!form.name.trim()) nextErrors.push('O nome é obrigatório.');
    if (form.types.length === 0) nextErrors.push('Selecione ao menos um tipo.');

    const numericFields = [
      ['hp', 'HP'],
      ['attack', 'Attack'],
      ['defense', 'Defense'],
      ['specialAttack', 'Special Attack'],
      ['specialDefense', 'Special Defense'],
      ['speed', 'Speed'],
    ];

    numericFields.forEach(([field, label]) => {
      const value = Number(form[field]);
      if (Number.isNaN(value) || value < 0 || value > 255) {
        nextErrors.push(`${label} deve ser um número entre 0 e 255.`);
      }
    });

    if (form.id !== '' && (!Number.isInteger(Number(form.id)) || Number(form.id) <= 0)) {
      nextErrors.push('O ID deve ser um número inteiro positivo.');
    }

    return nextErrors;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const nextErrors = validate();
    setErrors(nextErrors);
    if (nextErrors.length > 0) return;

    const payload = {
      id: form.id === '' ? null : Number(form.id),
      name: form.name.trim(),
      hp: Number(form.hp),
      attack: Number(form.attack),
      defense: Number(form.defense),
      specialAttack: Number(form.specialAttack),
      specialDefense: Number(form.specialDefense),
      speed: Number(form.speed),
      types: form.types,
    };

    try {
      setSubmitting(true);
      await onSubmit(payload);
    } catch (err) {
      setErrors([err.message || 'Erro ao salvar Pokémon.']);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="modal" onClick={onCancel}>
      <div className="modal__box pokemon-form" onClick={(e) => e.stopPropagation()}>
        <button className="modal__close" onClick={onCancel} aria-label="Fechar">✕</button>
        <h2>{title}</h2>

        {errors.length > 0 && (
          <div className="pokemon-form__errors">
            {errors.map((error) => <p key={error}>{error}</p>)}
          </div>
        )}

        <form className="pokemon-form__grid" onSubmit={handleSubmit}>
          <label>
            ID {isEdit ? '(fixo)' : '(opcional)'}
            <input name="id" type="number" min="1" value={form.id} onChange={handleChange} disabled={isEdit} />
          </label>
          <label>
            Nome
            <input name="name" value={form.name} onChange={handleChange} maxLength={60} required />
          </label>
          <label>HP<input name="hp" type="number" min="0" max="255" value={form.hp} onChange={handleChange} required /></label>
          <label>Attack<input name="attack" type="number" min="0" max="255" value={form.attack} onChange={handleChange} required /></label>
          <label>Defense<input name="defense" type="number" min="0" max="255" value={form.defense} onChange={handleChange} required /></label>
          <label>Special Attack<input name="specialAttack" type="number" min="0" max="255" value={form.specialAttack} onChange={handleChange} required /></label>
          <label>Special Defense<input name="specialDefense" type="number" min="0" max="255" value={form.specialDefense} onChange={handleChange} required /></label>
          <label>Speed<input name="speed" type="number" min="0" max="255" value={form.speed} onChange={handleChange} required /></label>

          <fieldset className="pokemon-form__types">
            <legend>Tipos</legend>
            <div className="pokemon-form__types-grid">
              {TYPE_OPTIONS.map((type) => (
                <label key={type.id} className="pokemon-form__type-option">
                  <input
                    type="checkbox"
                    checked={form.types.includes(type.name)}
                    onChange={() => toggleType(type.name)}
                  />
                  {type.name}
                </label>
              ))}
            </div>
          </fieldset>

          <div className="pokemon-form__actions">
            <button type="button" className="btn" onClick={onCancel} disabled={submitting}>Cancelar</button>
            <button type="submit" className="btn is-active" disabled={submitting}>
              {submitting ? 'Salvando...' : submitLabel}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default PokemonForm;
