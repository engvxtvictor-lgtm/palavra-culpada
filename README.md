# Palavra Culpada

Jogo web de palavras no estilo Termo, com uma história de mistério para investigar fase por fase.

**Status:** etapa 0 (ambiente e repositório) concluída. Ainda sem código executável — a etapa 1 é o esqueleto Javalin + Thymeleaf.

## O jogo

O jogador avança por 101 fases (0 = tutorial, 1–100 = história). Cada fase é uma página do dossiê de uma detetive: um trecho de narrativa e quatro pistas, cada uma apontando para uma palavra de cinco letras.

| Modo | Variante | Palavras simultâneas | Tentativas | Pistas usadas |
|------|----------|----------------------|------------|----------------|
| Fácil | Clássico | 1 | 6 | 1 |
| Médio | Dueto | 2 | 7 | 1 e 2 |
| Difícil | Quarteto | 4 | 9 | 1 a 4 |

Os modos desbloqueiam em sequência dentro de cada fase: Fácil → Médio → Difícil.

### Regras de avaliação

- **Verde:** letra certa na posição certa.
- **Amarela:** letra existe na palavra, em outra posição.
- **Cinza:** letra não existe, ou já foi consumida por outras letras do chute (regra de repetidas em duas passadas).
- Comparação sem acento (`ç` = `c`); ao acertar, a tela mostra a forma acentuada original.
- A avaliação acontece no servidor: a palavra-resposta nunca chega ao navegador antes do fim da partida.

## Stack

- Java 21 (LTS) + Javalin
- Thymeleaf para os templates no servidor
- Maven
- PostgreSQL + Flyway (migrations) — a partir da etapa 6
- JUnit 5
- VS Code

## Requisitos para rodar

| Ferramenta | Versão usada |
|---|---|
| JDK | 21 (Eclipse Adoptium) |
| Maven | 3.9.16 |
| PostgreSQL | a partir da etapa 6 |

Detalhes de instalação, variáveis de ambiente e as pegadinhas do PATH no Windows: [`docs/ambiente.md`](docs/ambiente.md).

## Como rodar

Ainda não há código executável. O passo a passo entra aqui na etapa 1, junto com o `pom.xml`.

## Documentação

| Arquivo | Conteúdo |
|---|---|
| [`CONTEXTO.md`](CONTEXTO.md) | escopo, decisões, regras do jogo, arquitetura, roadmap e estado atual |
| [`docs/historia.md`](docs/historia.md) | bíblia da história — atenção: contém spoilers da trama inteira |
| [`docs/ambiente.md`](docs/ambiente.md) | versões instaladas, configuração e reprodução do setup |
| [`docs/decisoes.md`](docs/decisoes.md) | registro de decisões com motivo e consequência |

## Autor

José Victor (VXT) — estudante de Engenharia de Software
