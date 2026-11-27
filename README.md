# Pokédex — Atividade 04 (Spring Boot + MongoDB)

Aplicação full stack desenvolvida para a **Atividade 04 – Pokédex com Spring Boot + MongoDB** da disciplina de Desenvolvimento e Integração de Aplicações Web.

A interface da Atividade 03 (React + Vite) foi preservada e integrada a uma API REST em Spring Boot, com persistência em MongoDB.

## Arquitetura

```text
Script_Pokedex.sql → MongoDB → Spring Boot REST API → React + Vite
```

## Estrutura do repositório

```text
pokedex/
├── frontend/                  # React + Vite (Atividade 03 integrada à API)
├── backend/                   # Spring Boot + Maven
│   └── src/main/resources/
│       └── seed/              # JSONs gerados a partir do SQL
├── scripts/
│   └── generate-seed.mjs      # Gera seed JSON a partir do Script_Pokedex.sql
├── Script_Pokedex.sql         # Fonte de dados original
├── .env.example
├── .gitignore
└── README.md
```

## Tecnologias

- **Backend:** Java 21, Spring Boot 3.4.x, Spring Web, Spring Data MongoDB, Bean Validation, Maven
- **Frontend:** React 18, Vite 5
- **Banco:** MongoDB (Atlas ou local)

## Pré-requisitos

- Java 17+ (recomendado 21)
- Maven 3.9+
- Node.js 18+ e npm
- Conta no [MongoDB Atlas](https://www.mongodb.com/atlas) (ou MongoDB local)

## Configuração do MongoDB Atlas

1. Crie um cluster no MongoDB Atlas.
2. Em **Database Access**, crie um usuário de banco com senha.
3. Em **Network Access**, adicione o IP da sua máquina (para desenvolvimento local, pode usar `0.0.0.0/0` temporariamente).
4. Em **Database > Connect > Drivers**, copie a connection string.
5. Crie um arquivo `.env` na raiz do projeto com base no `.env.example`:

```env
MONGODB_URI=mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=pokedex
```

> **Importante:** nunca commite `.env` ou credenciais reais. O `.gitignore` já ignora `.env` e `.env.*`, mantendo apenas `.env.example`.

## Variáveis de ambiente

### Backend

| Variável | Obrigatória | Padrão | Descrição |
|---|---:|---|---|
| `MONGODB_URI` | Sim (exceto default local) | `mongodb://localhost:27017/pokedex` | URI de conexão do MongoDB |
| `MONGODB_DATABASE` | Não | `pokedex` | Nome do banco |
| `CORS_ALLOWED_ORIGINS` | Não | `http://localhost:5173` | Origens permitidas pelo CORS (separadas por vírgula) |
| `app.seed.enabled` | Não | `true` | Habilita seed automático na inicialização |

### Frontend

Crie `frontend/.env` a partir de `frontend/.env.example`:

```env
VITE_API_URL=http://localhost:8080/api
```

## Como executar

### 1) Backend

```bash
cd backend
# Exporte as variáveis de ambiente ou use um .env carregado pelo seu shell/IDE
mvn spring-boot:run
```

No Windows PowerShell (exemplo):

```powershell
$env:MONGODB_URI="mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/?retryWrites=true&w=majority"
$env:MONGODB_DATABASE="pokedex"
cd backend
mvn spring-boot:run
```

API disponível em: `http://localhost:8080`.

### 2) Frontend

```bash
cd frontend
npm install
npm run dev
```

Aplicação disponível em: `http://localhost:5173`.

## Seed dos dados (SQL → MongoDB)

O arquivo `Script_Pokedex.sql` é a fonte original. O script `scripts/generate-seed.mjs` converte o SQL em JSONs para `backend/src/main/resources/seed/`.

```bash
node scripts/generate-seed.mjs
```

Saída esperada:

```text
Gerado: 151 pokemons, 18 types, 12 trainers
```

Na inicialização, o backend executa um seed idempotente: cada coleção (`types`, `pokemons`, `trainers`) só é populada se estiver vazia, e pode ser desabilitado com `app.seed.enabled=false`.

### Correções e decisões aplicadas no seed

- **Mew (#151):** no SQL original, Mew não possui linha em `Rel_Pokemon_Type`. O gerador atribui o tipo `Psychic` e registra a correção no código/README.
- **Repetições em `Rel_Trainer_Pokemon`:** preservadas como repetições em `pokemonIds`, pois representam o time do treinador. Exemplos: Koga possui 3x Venonat (48); Lance possui 2x Dragonite (149).
- **Nomes especiais:** normalizados corretamente na conversão (`Farfetch''d` → `Farfetch'd`, `Mr. Mime`, `NidoranF`, `NidoranM`).
- **Sem MySQL:** o script lê o `.sql` como texto e gera JSON; não há dependência de banco relacional.

## Endpoints da API

Base URL: `http://localhost:8080/api`

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| GET | `/pokemons` | Lista todos os Pokémon | 200 |
| GET | `/pokemons/{id}` | Busca Pokémon por ID | 200, 404 |
| POST | `/pokemons` | Cadastra Pokémon | 201, 400, 409 |
| PUT | `/pokemons/{id}` | Atualiza Pokémon | 200, 400, 404 |
| DELETE | `/pokemons/{id}` | Remove Pokémon | 204, 404 |

### Exemplos

#### Listar Pokémon

```bash
curl http://localhost:8080/api/pokemons
```

Resposta `200` (exemplo resumido):

```json
[
  {
    "id": 25,
    "name": "Pikachu",
    "hp": 35,
    "attack": 55,
    "defense": 40,
    "specialAttack": 50,
    "specialDefense": 50,
    "speed": 90,
    "types": ["Electric"]
  }
]
```

#### Buscar por ID

```bash
curl http://localhost:8080/api/pokemons/25
```

Resposta `404`:

```json
{
  "timestamp": "2026-11-27T03:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Pokémon não encontrado: 999",
  "path": "/api/pokemons/999",
  "fieldErrors": []
}
```

#### Cadastrar Pokémon

```bash
curl -X POST http://localhost:8080/api/pokemons \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Pikachu",
    "hp": 35,
    "attack": 55,
    "defense": 40,
    "specialAttack": 50,
    "specialDefense": 50,
    "speed": 90,
    "types": ["Electric"]
  }'
```

Resposta `201` com header `Location: /api/pokemons/152` (quando `id` é gerado automaticamente).

#### Atualizar Pokémon

```bash
curl -X PUT http://localhost:8080/api/pokemons/25 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Raichu",
    "hp": 60,
    "attack": 90,
    "defense": 55,
    "specialAttack": 90,
    "specialDefense": 80,
    "speed": 110,
    "types": ["Electric"]
  }'
```

#### Excluir Pokémon

```bash
curl -X DELETE http://localhost:8080/api/pokemons/25
```

Resposta `204 No Content`.

#### Erro de validação (`400`)

```json
{
  "timestamp": "2026-11-27T03:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Erro de validação",
  "path": "/api/pokemons",
  "fieldErrors": [
    { "field": "name", "message": "O nome é obrigatório" }
  ]
}
```

## Modelagem MongoDB

### Coleção `pokemons`

```json
{
  "_id": 25,
  "name": "Pikachu",
  "hp": 35,
  "attack": 55,
  "defense": 40,
  "specialAttack": 50,
  "specialDefense": 50,
  "speed": 90,
  "types": ["Electric"]
}
```

- `@Id Integer`: usa o ID da Pokédex, estável e amigável para URL.
- `types` embutidos por nome: simplifica filtro, resposta da API e integração com frontend.
- POST sem `id`: gera `max(id)+1`. POST com `id` já existente: retorna `409`.

### Coleção `types`

```json
{ "_id": 5, "name": "Electric" }
```

Mantida para consistência com a fonte SQL e consultas futuras.

### Coleção `trainers`

```json
{
  "_id": 1,
  "name": "Ash",
  "badges": 9,
  "pokemonIds": [25, 3, 6, 9, 131, 143]
}
```

`pokemonIds` preserva repetições, representando o time real do treinador.

## Frontend integrado

A interface da Atividade 03 foi mantida e integrada à API:

- **Mantido:** pesquisa, filtro por tipo, detalhes, atributos, favoritos, ordenação, aleatório, dark mode e visão de treinadores.
- **Adicionado:** cadastro, edição e exclusão de Pokémon via API, com formulário/modal e confirmação de exclusão.
- **Adaptação:** camada `services/pokemonApi.js` converte o formato plano da API para o formato usado pela UI (`stats` e `types` como objetos).

## Testes

Backend (MockMvc + SpringBootTest, com repositório mockado para testes de endpoint):

```bash
cd backend
mvn verify
```

Frontend (build de produção):

```bash
cd frontend
npm run build
```

## Escopo entregue

- Fase 0 a 3: concluídas.
- Fase 4 (desafio opcional): adiada por decisão do usuário (`?name=&type=`, endpoints de treinadores e integração completa de treinadores via API).

## Suposições

- Trabalho realizado individualmente por **Sophia Nicole Ferreira Reis Gonçalves**; a exigência de Pair Programming/Co-authored-by não foi aplicada para evitar autoria fictícia.
- Java 21 configurado no `pom.xml`; ambiente de desenvolvimento validado com Java 25 e Maven 3.9.16.
- Como a Fase 4 foi adiada, os dados de treinadores no frontend permanecem em `staticData.js`, enquanto Pokémon é carregado da API.
- O seed usa `app.seed.enabled=true` por padrão e popula apenas coleções vazias.
- Testes de endpoint usam MockMvc com repositório mockado; não dependem de Docker/Testcontainers.
