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
