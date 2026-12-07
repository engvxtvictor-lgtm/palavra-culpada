# Palavra Culpada

Jogo web de palavras no estilo Termo, com uma história de mistério para investigar fase por fase.

**Status:** em desenvolvimento — etapa 0 (ambiente e repositório).

## O jogo

O jogador avança por 101 fases (0 = tutorial, 1–100 = história). Cada fase é uma página do dossiê de uma detetive: um trecho de narrativa e quatro pistas, cada uma apontando para uma palavra de cinco letras.

| Modo | Variante | Palavras simultâneas | Tentativas |
|------|----------|----------------------|------------|
| Fácil | Clássico | 1 | 6 |
| Médio | Dueto | 2 | 7 |
| Difícil | Quarteto | 4 | 9 |

Os modos desbloqueiam em sequência dentro de cada fase: Fácil → Médio → Difícil.

## Stack

- Java 21 (LTS) + Javalin
- Thymeleaf para os templates no servidor
- Maven
- PostgreSQL + Flyway (migrations)
- JUnit 5
- VS Code

## Documentação

- [`CONTEXTO.md`](CONTEXTO.md) — escopo, decisões, regras do jogo, arquitetura, roadmap e estado atual
- [`docs/historia.md`](docs/historia.md) — bíblia da história (contém spoilers da trama inteira)

## Como rodar

Ainda não há código executável. O passo a passo de execução entra aqui na etapa 1.

## Autor

José Victor (VXT)
