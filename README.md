# Palavra Culpada

Jogo web de palavras no estilo Termo, com uma história de mistério para investigar fase por fase.

**Status:** etapa 5 (Dueto e Quarteto na tela) concluída. Dueto e Quarteto já têm layout próprio (2 colunas no desktop, empilhado no celular), com progresso por partida e tabuleiro congelado ao acertar. O banco de dados entra na etapa 6.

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
- Só é aceito chute de 5 letras que exista no [dicionário embutido](docs/dicionario.md) (5.374 palavras).

### Exemplo de avaliação

Resposta `ABRIR`, chute `ARARA`:

| A | R | A | R | A |
|---|---|---|---|---|
| 🟩 | 🟨 | ⬛ | 🟨 | ⬛ |

O primeiro `A` é verde e "gasta" a única ocorrência de `A` na resposta; por isso os outros dois `A` do chute ficam cinza. Contar os verdes antes dos amarelos é o que evita o bug clássico de letras repetidas.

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

```powershell
# testes
mvn test

# servidor em http://localhost:7070
mvn exec:java
```

A porta padrão é 7070. Para usar outra: `$env:PORT = 8080; mvn exec:java`.

Com o servidor no ar, abra:

- `http://localhost:7070/` — página inicial com os links dos três modos;
- `http://localhost:7070/fase/1/facil` — fase 1 de demonstração no Clássico;
- `http://localhost:7070/fase/1/dificil` — a mesma fase no Quarteto (4 tabuleiros).

A fase 1 é conteúdo provisório. As partidas ficam na memória do servidor: reiniciar perde o que estava em andamento.

### Rotas

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/` | página inicial |
| `GET` | `/fase/{numero}/{modo}` | abre ou retoma a partida (`modo`: `facil`, `medio`, `dificil`); `?nova=1` recomeça |
| `POST` | `/partida/chute` | valida e avalia o chute, consome a tentativa e redireciona (303) |

A resposta nunca vai para o navegador antes do fim da partida: o servidor guarda a `Partida` na sessão e só revela as palavras quando o jogo termina.

### Estrutura

```
src/main/java/br/com/vxt/palavraculpada/App.java   ponto de entrada e configuração do Javalin
src/main/java/br/com/vxt/palavraculpada/jogo/      regras do jogo (sem web, sem banco)
src/main/java/br/com/vxt/palavraculpada/web/       rotas, sessão e renderização
src/main/resources/palavras.txt                     dicionário de 5.374 palavras aceitas
src/main/resources/templates/inicio.html           página inicial (Thymeleaf)
src/main/resources/templates/fase.html             tela da fase e tabuleiro
src/main/resources/public/css/estilo.css           estilos servidos em /css/
src/test/java/br/com/vxt/palavraculpada/           testes de integração e de domínio
```

## Documentação

| Arquivo | Conteúdo |
|---|---|
| [`CONTEXTO.md`](CONTEXTO.md) | escopo, decisões, regras do jogo, arquitetura, roadmap e estado atual |
| [`docs/requisitos.md`](docs/requisitos.md) | requisitos funcionais e não funcionais, critérios de aceite e rastreabilidade |
| [`docs/dicionario.md`](docs/dicionario.md) | origem, filtro, limitações e licença da lista de palavras |
| [`docs/historia.md`](docs/historia.md) | bíblia da história — atenção: contém spoilers da trama inteira |
| [`docs/ambiente.md`](docs/ambiente.md) | versões instaladas, configuração e reprodução do setup |
| [`docs/decisoes.md`](docs/decisoes.md) | registro de decisões com motivo e consequência |

## Autor

José Victor (VXT) — estudante de Engenharia de Software
