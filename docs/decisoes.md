# Registro de decisões

Decisões que afetam código, banco ou conteúdo, com data, motivo e onde batem.
Formato enxuto de ADR (Architecture Decision Record): o que foi decidido, por quê, e o que isso obriga.

---

## Fechadas

### D1 — Numeração das fases: 0 a 100

- **Data:** 2026-12-07
- **Decisão:** 101 fases, com a fase **0 como tutorial**.
- **Alternativa descartada:** 1 a 100 com tutorial como flag.
- **Motivo:** a fase 0 é conteúdo próprio (ensina as cores e a regra de letras repetidas dentro da ficção, no caderno da detetive), não um modificador da fase 1.
- **Consequências:**
  - `fases.numero` aceita `0`, então a coluna não pode ter `CHECK (numero > 0)`.
  - Ordenação e navegação usam `numero`, nunca `id`.
  - A fase 0 deve liberar os três modos direto, sem exigir sequência Fácil → Médio → Difícil.
  - Cálculo de progresso total: 101 fases × 3 modos = 303 vitórias possíveis.

### D2 — Pistas por fase: 4

- **Data:** 2026-12-07
- **Decisão:** cada fase tem **4 pistas**, e o modo define quantas entram na partida: Fácil = pista 1; Médio = pistas 1 e 2; Difícil = pistas 1 a 4.
- **Alternativa descartada:** 1 pista por fase, com Dueto/Quarteto pegando palavras emprestadas de fases vizinhas.
- **Motivo:** casa 1:1 com o número de palavras por modo (1, 2, 4) e transforma o modo em "profundidade da investigação" na mesma cena.
- **Consequências:**
  - `pistas` precisa de `ordem` de 1 a 4, com chave única `(fase_id, ordem)`.
  - O conteúdo terá ~404 palavras-resposta (101 fases × 4) — etapa 9 em lotes de 10 fases.
  - A pista 1 precisa ser resolvível sozinha; a 4 pode depender do resto do ato.
  - Toda palavra-resposta: 5 letras, existe no dicionário pt-BR, sem acento na forma digitada.

### D9 — Versões da stack web e charset do HTML

- **Data:** 2026-12-07
- **Decisão:** Javalin **7.3.0** com `javalin-rendering-thymeleaf` 7.3.0 (Thymeleaf 3.1.7), JUnit **5.14.5**, `slf4j-simple` 2.0.20, compiler plugin 3.14.1, surefire 3.6.1, exec 3.8.0. Rotas configuradas dentro de `Javalin.create(config -> ...)` via `config.routes`. O handler que renderiza define `Content-Type: text/html; charset=UTF-8`, porque `ctx.render()` sozinho grava `text/html` sem charset.
- **Alternativa descartada:** Javalin 6.x; JUnit 6; deixar o charset para o navegador adivinhar.
- **Motivo:** versões verificadas no Maven Central em 2026-12-07; charset explícito evita acento quebrado em clientes que ignoram o `<meta charset>`.
- **Consequências:**
  - Toda rota que renderiza template precisa repetir o `contentType` com charset (ou centralizar num helper a partir da etapa 4).
  - O cache de template fica desligado em desenvolvimento; ligar em produção é decisão da etapa 10.
  - A porta vem de `PORT`, com 7070 como padrão.

### D10 — Algoritmo de avaliação e escopo do domínio

- **Data:** 2026-12-07
- **Decisão:** o pacote `jogo` é Java puro, sem Javalin e sem banco. `Normalizador` usa `java.text.Normalizer` (NFD) + remoção de `\p{M}`; a cedilha cai junto como marca combinante. `Avaliador` marca verdes primeiro, conta as sobras da resposta num `HashMap<Character,Integer>` e só depois distribui amarelos; devolve `List<Cor>` imutável. O avaliador é genérico quanto ao tamanho das palavras.
- **Alternativas descartadas:** comparar com `toLowerCase` e tabela manual de acentos (mais código e mais buraco); marcar amarelos numa passada só (bug de letras repetidas); validar "5 letras" dentro do avaliador.
- **Motivo:** separar algoritmo de regra de partida facilita testar o núcleo e permite reusar o mesmo avaliador nos três modos; o teste de "5 letras" fica na etapa 3/4, onde existe dicionário.
- **Consequências:**
  - `Avaliador` rejeita nulo, vazio, não-letra e tamanhos diferentes com `IllegalArgumentException`.
  - O dicionário e a `Partida` (etapas 3–4) são os donos da regra RN-01.
  - Toda cor é decidida no servidor; a UI só recebe o resultado.

---

## Pendentes

| # | Decisão | Prazo | Observação |
|---|---|---|---|
| 3 | Divisão em atos | antes da etapa 9 | Rascunho em [`historia.md`](historia.md): 4 atos de 25 fases (1–25, 26–50, 51–75, 76–100). Falta confirmação formal. |
| 4 | Avanço de fase: Fácil basta ou precisa dos 3 modos? | antes da etapa 8 | Define a query de "fase liberada" no `ProgressoRepositorio` |
| 5 | Arquivo de dicionário pt-BR de 5 letras | antes da etapa 3 | Precisa de licença compatível e cobertura de palavras comuns |
| 6 | Publicação: caseiro, nuvem ou local | antes da etapa 11 | Define se entra Docker, CI e custo mensal |
| 7 | Identidade visual (paleta, tipografia, clima noir) | antes da etapa 10 | Vira o `static/css` e as variáveis de cor |
| 8 | Estatísticas do jogador | antes da etapa 10 | Sequência de vitórias, tentativas médias, fases por modo |

---

## Decisões de stack (fechadas no escopo)

| Tema | Decisão |
|---|---|
| Linguagem | Java 21 (LTS) |
| Framework web | Javalin |
| Templates | Thymeleaf no servidor |
| Build | Maven |
| Banco | PostgreSQL |
| Login | usuário + senha, BCrypt, sessão no servidor |
| IDE | VS Code |
| Testes | JUnit 5 |
| Avaliação do chute | sempre no servidor; a resposta nunca vai ao navegador antes do fim |
