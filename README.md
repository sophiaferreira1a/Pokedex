# Pokédex — Atividade 04 (Spring Boot + MongoDB)

Aplicação full stack desenvolvida para a **Atividade 04 – Pokédex com Spring Boot + MongoDB** da disciplina de Desenvolvimento e Integração de Aplicações Web.

## Arquitetura

```text
Script_Pokedex.sql → MongoDB → Spring Boot REST API → React + Vite
```

## Estrutura do repositório

```text
pokedex/
├── frontend/            # React + Vite (Atividade 03 integrada à API)
├── backend/             # Spring Boot, Maven
├── scripts/             # Geração de seed a partir do SQL
├── Script_Pokedex.sql   # Fonte de dados original
├── .gitignore
└── README.md
```

## Configuração do MongoDB Atlas

1. Crie uma conta/cluster no [MongoDB Atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário com senha para a aplicação.
3. Em **Network Access**, libere o IP da sua máquina (ou `0.0.0.0/0` apenas para desenvolvimento local, com cautela).
4. Em **Database > Connect > Drivers**, copie a string de conexão (formato `mongodb+srv://...`).
5. Crie um arquivo `.env` na raiz (não versionado) a partir do `.env.example`:

```env
MONGODB_URI=mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=pokedex
```

> Nunca commite credenciais reais. O backend lê `MONGODB_URI` e `MONGODB_DATABASE` via variáveis de ambiente.

## Status

Projeto em construção. As instruções completas de execução, seed, endpoints e modelagem serão documentadas na finalização.

## Autoria

- Sophia Nicole Ferreira Reis Gonçalves

> Trabalho realizado individualmente (sem Pair Programming).
