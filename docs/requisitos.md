# Requisitos — Palavra Culpada

**Versão:** 1.0 — 2026-12-07
**Papel deste arquivo:** transformar o escopo do [`CONTEXTO.md`](../CONTEXTO.md) em requisitos verificáveis. O contexto diz *o que o jogo é*; aqui dizemos *como provar que está pronto*. Cada etapa do roadmap aponta para os requisitos que entrega.

Legenda: `[ ]` = critério ainda não implementado; `[x]` = implementado e coberto por teste ou verificação manual registrada.

---

## 1. Objetivo

Um jogo web de palavras no estilo Termo, com uma campanha narrativa de mistério. O jogador interpreta uma detetive, avança por 101 fases (0 = tutorial, 1–100 = história) e, em cada fase, descobre palavras de 5 letras que funcionam como peças de evidência.

O produto é um projeto de portfólio: precisa rodar, ser testável, ter histórico de commits legível e documentação suficiente para outra pessoa executar.

---

## 2. Escopo

### 2.1 Dentro do MVP

- 101 fases: fase 0 tutorial + 100 fases de história.
- 4 pistas por fase; o modo define quantas entram na partida.
- 3 modos por fase: Fácil (1 palavra, 6 tentativas), Médio (2 palavras, 7), Difícil (4 palavras, 9).
- Avaliação de chutes no servidor, com a regra de letras repetidas em duas passadas.
- Normalização de acentos e cedilha na comparação; exibição da forma acentuada ao acertar.
- Cadastro, login e logout com BCrypt e sessão no servidor.
- Progresso persistido por usuário, fase e modo.
- Mapa de fases com desbloqueio.
- Conteúdo (narrativa e pistas) carregado no banco via migration.
- Interface em português do Brasil, responsiva e utilizável sem JavaScript.

### 2.2 Fora do MVP

- Ranking, placar global e comparação entre jogadores.
- Multiplayer ou desafio assíncrono.
- Aplicativo mobile nativo.
- Recuperação de senha por e-mail, login social, 2FA.
- Painel administrativo para editar fases pela web (o conteúdo entra por migration).
- Internacionalização (o jogo é pt-BR).
- Loja, conquistas, moedas, sons.
- Tema claro/escuro alternável (a identidade visual é única, definida na etapa 10).

---

## 3. Atores

| Ator | Descrição | O que pode fazer |
|---|---|---|
| Visitante | Pessoa sem sessão | Ver a página inicial, cadastrar-se, entrar |
| Jogador | Usuário autenticado | Jogar fases, ver progresso, sair |
| Sistema de conteúdo | Migrations + seed | Carregar fases, pistas e palavras-resposta |

Não há administrador no MVP: o conteúdo é versionado em SQL.

---

## 4. Requisitos funcionais

### RF-01 — Cadastro

**História:** como visitante, quero criar uma conta para que meu progresso seja salvo.

**Critérios de aceite**

- [x] Nome de usuário: 3 a 20 caracteres, apenas letras, números e `_`; espaços nas pontas são removidos.
- [x] Nome de usuário é único sem diferenciar maiúsculas de minúsculas (`Nara` e `nara` são o mesmo usuário).
- [x] Senha: mínimo de 8 caracteres; confirmação precisa ser igual.
- [x] A senha é gravada apenas como hash BCrypt (custo ≥ 10, alvo 12), nunca em texto puro.
- [x] Usuário duplicado devolve erro de formulário (HTTP 4xx), não HTTP 500.
- [x] Em erro, o formulário volta com o nome de usuário preenchido e a senha em branco.
- [x] Senha nunca aparece em resposta HTTP, log ou mensagem de erro.
- [x] Cadastro bem-sucedido autentica o jogador e redireciona para o destino pedido (hoje `/` depois do cadastro; o login restaura a rota protegida que o jogador tentou abrir).

### RF-02 — Login

**História:** como jogador cadastrado, quero entrar na minha conta.

**Critérios de aceite**

- [x] Credenciais corretas criam a sessão e redirecionam para o destino pedido.
- [x] Credenciais incorretas devolvem a mensagem genérica "usuário ou senha inválidos" — sem revelar qual campo errou.
- [x] A sessão é renovada no login (novo identificador), evitando fixação de sessão.
- [x] O cookie de sessão é `HttpOnly` e `SameSite=Lax`.
- [x] Rota protegida acessada sem sessão redireciona para `/login` e volta à rota original depois do login.

### RF-03 — Logout

**História:** como jogador, quero encerrar a sessão.

**Critérios de aceite**

- [x] `POST /logout` invalida a sessão e redireciona para `/login`.
- [x] `GET /logout` não encerra sessão (evita logout por link/CSRF).
- [x] Depois do logout, rota protegida volta a redirecionar para `/login`.

### RF-04 — Mapa de fases

**História:** como jogador, quero ver onde estou e o que já completei.

**Critérios de aceite**

- [ ] Lista as fases de 0 a 100 em ordem crescente de `numero`.
- [ ] Cada fase mostra o estado de cada modo: bloqueado, liberado ou concluído.
- [ ] Modo concluído mostra a melhor quantidade de tentativas usadas.
- [ ] Fase 0 aparece liberada para qualquer jogador autenticado.
- [ ] Fase 1 aparece liberada para jogador sem progresso.
- [ ] Fases sem liberação aparecem como bloqueadas, sem esconder o número e o título.
- [ ] A regra de liberação de fases novas segue a decisão pendente nº 1 (ver seção 7).

### RF-05 — Início de partida

**História:** como jogador, quero começar uma partida em um modo de uma fase.

**Critérios de aceite**

- [x] `GET /fase/{numero}/{modo}` abre a partida ou retoma a partida em andamento daquele modo.
- [x] Fase inexistente devolve 404; modo inválido devolve 404.
- [ ] Modo bloqueado devolve 403 com explicação e link para o modo anterior.
- [x] A página mostra: número e título da fase, trecho da narrativa, pistas do modo, tabuleiro(s) e tentativas restantes.
- [x] A(s) palavra(s)-resposta não aparecem no HTML, em atributos, em JSON nem em comentários.
- [ ] O estado da partida (respostas, chutes, tabuleiros, tentativas) fica no servidor, associado à sessão e ao jogador.

### RF-06 — Envio de chute

**História:** como jogador, quero enviar uma palavra e receber o feedback.

**Critérios de aceite**

- [x] `POST /partida/chute` recebe exatamente um campo `palavra`.
- [x] O chute é normalizado: sem acentos, `ç` vira `c`, tudo em maiúsculas.
- [x] Chute com tamanho diferente de 5, com caractere não alfabético ou vazio é rejeitado com mensagem e **não consome tentativa**.
- [x] Chute fora do dicionário é rejeitado com mensagem e **não consome tentativa**.
- [x] Chute válido consome exatamente 1 tentativa, mesmo que resolva mais de uma palavra.
- [x] O mesmo chute é avaliado contra todas as palavras ainda não resolvidas.
- [x] Repetir um chute já enviado é permitido (e consome tentativa, como no Termo).

### RF-07 — Avaliação de cores

**História:** como jogador, quero saber quais letras estão certas, presentes ou ausentes.

**Critérios de aceite**

- [x] **Verde:** letra existe na resposta e está na posição do chute.
- [x] **Amarelo:** letra existe na resposta, mas em outra posição, e ainda há ocorrência disponível.
- [x] **Cinza:** letra não existe na resposta ou todas as ocorrências já foram consumidas por verdes/amarelos.
- [x] O algoritmo usa duas passadas: primeiro marca verdes e conta sobras; depois marca amarelos consumindo as sobras; o resto é cinza.
- [x] Resposta `ARARA` com chute `AAAAA` produz `CERTA, AUSENTE, CERTA, AUSENTE, CERTA`.
- [x] Resposta `AMIGO` com chute `MAGOA` produz `PRESENTE, PRESENTE, PRESENTE, PRESENTE, AUSENTE` (o segundo `A` do chute não tem ocorrência sobrando).
- [x] Resposta `ABRIR` com chute `ARARA` produz `CERTA, PRESENTE, AUSENTE, PRESENTE, AUSENTE` (o `A` verde consome a ocorrência única; os outros `A` ficam cinza).
- [x] A avaliação acontece no servidor; o navegador recebe apenas letras e cores.

### RF-08 — Vitória, derrota e revelação

**História:** como jogador, quero saber quando ganhei ou perdi e ver a resposta.

**Critérios de aceite**

- [x] Vitória quando todas as palavras da partida forem descobertas dentro do limite de tentativas.
- [x] Derrota quando as tentativas acabarem com pelo menos uma palavra não descoberta.
- [x] Ao terminar, a página revela as respostas na forma acentuada original.
- [x] Depois de terminada, a partida não aceita novos chutes (HTTP 409 ou página de resultado).
- [ ] Vitória grava/atualiza o progresso do modo e libera o próximo modo da mesma fase.
- [ ] Derrota não libera o próximo modo.
- [x] Em ambos os casos o jogador pode iniciar uma nova partida no mesmo modo.

### RF-09 — Dueto e Quarteto

**História:** como jogador, quero jogar modos com 2 e 4 palavras ao mesmo tempo.

**Critérios de aceite**

- [x] Médio usa as pistas 1 e 2; Difícil usa as pistas 1 a 4.
- [x] O mesmo chute vale para todas as palavras ainda não resolvidas, cada uma com seu tabuleiro.
- [x] Palavra resolvida fica travada: chutes seguintes não alteram o tabuleiro dela.
- [x] Uma palavra resolvida na tentativa *k* não encerra a partida se ainda houver outras.
- [x] Vitória exige todas as palavras resolvidas dentro do limite (7 no Médio, 9 no Difícil).
- [x] O layout mostra um tabuleiro por palavra, identificado pela pista correspondente.

> Implementado de forma genérica na etapa 4 (`Partida` recebe 1, 2 ou 4 pistas e o template itera os tabuleiros). A etapa 5 revisou o layout com 2 e 4 tabuleiros e ampliou os testes de integração.

### RF-10 — Desbloqueio de modos

**História:** como jogador, quero que o jogo me apresente os modos em ordem de dificuldade.

**Critérios de aceite**

- [x] Em uma fase comum, Médio só libera após vitória no Fácil da mesma fase.
- [x] Difícil só libera após vitória no Médio da mesma fase.
- [x] A fase 0 (tutorial) libera os três modos desde o início.
- [x] Concluir um modo não bloqueia os anteriores; todos os modos concluídos continuam jogáveis.
- [x] O desbloqueio é calculado no servidor a cada requisição, não confiando em estado do navegador.

> Implementado na etapa 8 em `RegraDesbloqueio`. Tentar abrir um modo bloqueado devolve **403** com a explicação e o link do modo anterior.

### RF-11 — Avanço de fase

**História:** como jogador, quero saber quando a próxima fase da história libera.

**Critérios de aceite**

- [x] A fase seguinte só abre depois de o jogador vencer os três modos da fase atual (decisão D16).
- [x] A regra tem teste automatizado no domínio (`RegraDesbloqueio`) e nos testes HTTP.
- [x] A fase 0 é exceção: libera os três modos e não é pré-requisito da fase 1.
- [x] A fase 1 está sempre aberta para quem ainda não tem progresso.
- [x] A decisão está registrada em `docs/decisoes.md` (D16).

### RF-12 — Progresso persistido

**História:** como jogador, quero voltar depois e continuar de onde parei.

**Critérios de aceite**

- [x] Existe no máximo um registro de progresso por `(usuario_id, fase_numero, modo)`.
- [x] O registro guarda `concluido_em` e `tentativas_usadas`.
- [x] `tentativas_usadas` guarda o melhor resultado (menor número), não o último.
- [x] Rejogar um modo concluído pode melhorar o número, nunca piorar.
- [x] Progresso sobrevive a reinício do servidor.
- [x] Visitante sem conta não grava progresso.

### RF-13 — Conteúdo das fases

**História:** como jogador, quero uma história coerente e pistas justas.

**Critérios de aceite**

- [ ] 101 fases (0–100), cada uma com título, ato e trecho de narrativa.
- [ ] 4 pistas por fase, com `ordem` de 1 a 4 e texto em pt-BR.
- [ ] Total de 404 palavras-resposta (101 × 4).
- [ ] Toda palavra-resposta tem 5 letras, forma digitável sem acento, existe no dicionário e é única dentro da fase.
- [ ] A pista 1 é resolvível isoladamente; a pista 4 pode depender do resto do ato.
- [ ] O conteúdo é carregado por migration versionada, não por edição manual no banco.
- [ ] Um teste automatizado valida as 404 palavras antes do carregamento (5 letras, sem acento, presentes no dicionário).

### RF-14 — Tutorial (fase 0)

**História:** como jogador novo, quero aprender as regras dentro da ficção.

**Critérios de aceite**

- [x] A fase 0 ensina verde, amarelo, cinza e a regra de letras repetidas.
- [x] A fase 0 libera Fácil, Médio e Difícil de imediato.
- [x] Concluir a fase 0 não é pré-requisito para a fase 1 (mas é o caminho recomendado).
- [x] O texto do tutorial usa o caderno de campo da detetive, sem quebrar o tom da história.

> O tutorial provisório usa VERDE, TROCA, CINZA e DUPLA, todas no dicionário; a etapa 9 revisa o texto final.

### RF-15 — Estatísticas (pendente)

**História:** como jogador, quero ver meu desempenho.

**Critérios de aceite**

- [ ] Definir as métricas antes da etapa 10 (decisão pendente nº 4).
- [ ] Toda métrica precisa ser derivável do progresso já gravado ou de uma tabela nova justificada.
- [ ] Estatísticas de usuário só são visíveis para ele mesmo.

### RF-16 — Identidade visual (pendente)

**História:** como jogador, quero uma interface com clima de mistério/noir.

**Critérios de aceite**

- [ ] Paleta, tipografia e componentes definidos antes da etapa 10 (decisão pendente nº 3).
- [ ] Contraste mínimo AA (4.5:1 para texto normal).
- [ ] Layout funcional de 360 px a 1440 px.
- [ ] As cores de feedback (verde/amarelo/cinza) permanecem distinguíveis e não dependem só de cor (ícone ou rótulo acessível).

---

## 5. Regras de negócio

| ID | Regra |
|---|---|
| RN-01 | Toda palavra do jogo (resposta ou chute) tem exatamente 5 letras. |
| RN-02 | Comparação sempre normalizada: sem acento, `ç` = `c`, maiúsculas. A exibição usa a forma original acentuada. |
| RN-03 | A avaliação de cores usa duas passadas e trata letras repetidas desde a primeira versão. |
| RN-04 | Tentativas por modo: Fácil 6, Médio 7, Difícil 9. Não variam por fase. |
| RN-05 | Pistas por modo: Fácil 1, Médio 2, Difícil 4. |
| RN-06 | As 4 palavras-resposta de uma mesma fase são distintas entre si. |
| RN-07 | Chute só é aceito se existir no dicionário pt-BR carregado pelo servidor. |
| RN-08 | Uma palavra resolvida fica travada; a partida segue até resolver todas ou esgotar tentativas. |
| RN-09 | A palavra-resposta nunca é enviada ao navegador antes do fim da partida. |
| RN-10 | Senha só existe como hash BCrypt; nunca é registrada em log nem devolvida em resposta. |
| RN-11 | Vitória no modo N libera o modo N+1 da mesma fase, exceto na fase 0, que já nasce com os três liberados. |
| RN-12 | O progresso guarda o melhor número de tentativas por modo, não o último. |
| RN-13 | A fase N+1 só libera depois dos três modos da fase N; a fase 0 não é pré-requisito da fase 1 (D16). |

---

## 6. Requisitos não funcionais

| ID | Requisito | Como verificar |
|---|---|---|
| RNF-01 | Java 21, Javalin 7, Thymeleaf no servidor, Maven, PostgreSQL, Flyway, BCrypt, JUnit 5. | `pom.xml` e `mvn -v` |
| RNF-02 | Testes automatizados: unidade para o domínio (sem web/banco) e integração para rotas. | `mvn test` verde |
| RNF-03 | Renderização no servidor; o jogo funciona com JavaScript desativado (o teclado virtual é melhoria progressiva). | teste com JS desligado na etapa 10 |
| RNF-04 | Configuração por variável de ambiente (`PORT`, `DB_URL`, `DB_USUARIO`, `DB_SENHA`); nenhum segredo no repositório. | `docs/banco.md` + revisão |
| RNF-05 | Layout responsivo de 360 px a 1440 px, sem scroll horizontal. | inspeção visual + DevTools |
| RNF-06 | HTML semântico, foco visível, navegação por teclado, contraste AA, `lang="pt-BR"`. | inspeção + axe DevTools |
| RNF-07 | Cookie de sessão `HttpOnly`, `SameSite=Lax`; formulários mutáveis por POST; proteção CSRF a partir da etapa 7. | revisão + testes |
| RNF-08 | Erros 4xx/5xx com página amigável; log sem dados sensíveis; stack trace só no log do servidor. | revisão |
| RNF-09 | Resposta local < 300 ms (p95) para páginas de jogo. | medição manual |
| RNF-10 | Publicação definida antes da etapa 11 (decisão pendente nº 2). | `docs/decisoes.md` |
| RNF-11 | Conteúdo e interface em pt-BR; datas e números no formato brasileiro. | inspeção |

---

## 7. Decisões pendentes que afetam requisitos

| # | Decisão | Bloqueia | Requisito afetado |
|---|---|---|---|
| 2 | Onde publicar (local, caseiro, nuvem)? | Etapa 11 | RNF-04, RNF-10 |
| 3 | Identidade visual (paleta, tipografia, clima noir) | Etapa 10 | RF-16 |
| 4 | Quais estatísticas exibir | Etapa 10 | RF-15 |

**Resolvidas:** avanço de fase (era a pendência nº 1) — decisão **D16**: a fase seguinte exige os três modos, com tutorial e fase 1 como exceções. Origem do dicionário (era a pendência nº 2) — lista do Termo, licença MIT, decisão D11 em [`decisoes.md`](decisoes.md) e detalhes em [`dicionario.md`](dicionario.md). As pendências de divisão em atos e licença do projeto estão só em `decisoes.md` porque não mudam critério de aceite.

---

## 8. Rastreabilidade etapa → requisito

| Etapa | Entrega | Requisitos |
|---|---|---|
| 0 | Ambiente, Git, GitHub, documentação | RNF-01, RNF-04 |
| 1 | Esqueleto Maven + Javalin + Thymeleaf | RNF-01, RNF-03, RF-05 (esqueleto da rota) |
| 2 | Normalizador e Avaliador com testes | RN-01, RN-02, RN-03, RF-07 |
| 3 | Dicionário e validação de chutes | RF-06, RN-01, RN-07 |
| 4 | Modo Clássico na web | RF-05, RF-06, RF-07, RF-08, RF-09 (antecipado), RN-08 |
| 5 | Dueto e Quarteto | RF-09, RN-04, RN-05 |
| 6 | Banco, migrations e repositórios | RF-12, RF-13 (estrutura), RNF-01, RNF-04 |
| 7 | Cadastro, login e sessão | RF-01, RF-02, RF-03, RN-10, RNF-07 |
| 8 | Mapa, narrativa e desbloqueio | RF-04, RF-10, RF-11, RF-14 |
| 9 | 101 fases carregadas e validadas | RF-13, RF-14 |
| 10 | CSS, teclado virtual, animações, estatísticas | RF-15, RF-16, RNF-05, RNF-06 |
| 11 | README final, capturas, deploy | RNF-10 |

---

## 9. Definição de pronto (global)

Uma etapa só fecha quando:

1. `mvn test` passa localmente.
2. A aplicação sobe com `mvn exec:java` (ou comando documentado) e o objetivo da etapa é verificável na tela ou na API.
3. O `README.md` explica como rodar e o que mudou.
4. `CONTEXTO.md` e `docs/decisoes.md` refletem o estado real.
5. O commit segue Conventional Commits e está no `origin/main`.
6. Nenhum segredo, senha ou resposta de fase aparece no repositório.

---

## 10. Critérios de aceite da etapa 1 — Esqueleto web

- [x] `mvn -q test` termina com `BUILD SUCCESS`.
- [x] `mvn exec:java` sobe o servidor em `http://localhost:7070`.
- [x] `GET /` devolve 200 e HTML contendo o título "Palavra Culpada".
- [x] A página é renderizada pelo Thymeleaf: um valor vindo do model aparece no HTML e a expressão `th:text` **não** aparece crua no source.
- [x] `GET /css/estilo.css` devolve 200 com o conteúdo do arquivo estático.
- [x] `GET /rota-inexistente` devolve 404.
- [x] O teste de integração cobre `/` e o arquivo estático, e roda junto com `mvn test`.
- [x] O commit `feat: ...` da etapa está no GitHub.

---

## 11. Critérios de aceite da etapa 2 — Núcleo do jogo

- [x] Existe `Normalizador.normalizar`, com acentos removidos, `ç` → `c`, maiúsculas e espaços das pontas removidos.
- [x] `Normalizador` rejeita `null` com `IllegalArgumentException`.
- [x] Existe o enum `Cor` com `CERTA`, `PRESENTE` e `AUSENTE`.
- [x] `Avaliador.avaliar(chute, resposta)` devolve uma lista imutável com uma cor por letra.
- [x] A avaliação usa duas passadas e os casos de letras repetidas estão cobertos por teste (`MAGOA`/`AMIGO`, `AAAAA`/`ARARA`, `COROA`/`CARRO`, `ARARA`/`ABRIR`).
- [x] `Avaliador` normaliza as entradas antes de comparar.
- [x] `Avaliador` rejeita nulo, vazio, caractere não alfabético e tamanhos diferentes.
- [x] A suíte inteira roda em `mvn test` sem precisar de servidor nem banco.
- [x] O commit `feat:` da etapa está no GitHub.

**Correção de documentação:** o exemplo do RF-07 para `MAGOA` contra `AMIGO` estava errado (apontava um verde na posição 3, mas `G` ≠ `I`). O comportamento correto é `PRESENTE, PRESENTE, PRESENTE, PRESENTE, AUSENTE`, agora fixado por teste.

---

## 12. Critérios de aceite da etapa 3 — Dicionário

- [x] `src/main/resources/palavras.txt` tem 5.374 palavras únicas, uma por linha, 5 letras, sem acento e em maiúsculas.
- [x] A origem, o commit usado, o filtro, o SHA-256 e a licença MIT estão em [`dicionario.md`](dicionario.md).
- [x] `Dicionario.doClasspath()` carrega o arquivo e falha se o recurso não existir.
- [x] O carregamento rejeita linha nula, vazia com conteúdo inválido, fora de 5 letras ou com caractere não alfabético.
- [x] `Dicionario.contem` normaliza a entrada, ignora caixa/espaços e devolve `false` para nulo ou branco.
- [x] `Dicionario.palavras()` é somente leitura.
- [x] `ValidadorChute.validar` devolve `VAZIO`, `TAMANHO`, `NAO_ALFABETICO` ou `FORA_DO_DICIONARIO`, nessa ordem, e `Optional.empty()` para chute válido.
- [x] Todo motivo de recusa tem mensagem em pt-BR.
- [x] `mvn test` cobre dicionário e validador (45 testes no total).
- [x] O commit `feat:` da etapa está no GitHub.

---

## 13. Critérios de aceite da etapa 4 — Modo Clássico na web

- [x] `GET /fase/1/facil` abre a fase de demonstração com título, narrativa, pista, tabuleiro e contador de tentativas.
- [x] `GET /fase/{numero}/{modo}` retoma a partida em andamento daquele fase+modo; `?nova=1` começa outra.
- [x] Fase inexistente, número inválido e modo inválido devolvem 404.
- [x] `POST /partida/chute` valida o chute, avalia, consome no máximo uma tentativa e redireciona com 303 (POST/redirect/GET).
- [x] Chute inválido mostra a mensagem em pt-BR e não consome tentativa (testado por HTTP).
- [x] Chute válido errado aparece no tabuleiro com as cores certas.
- [x] Vitória e derrota revelam as respostas na forma acentuada e escondem o formulário.
- [x] Novo POST depois do fim devolve 409.
- [x] A resposta não aparece no HTML antes do fim; teste de integração verifica as quatro palavras do Difícil.
- [x] Fácil mostra só a pista 1; Difícil mostra as quatro e nove tentativas.
- [x] Partidas de modos diferentes mantêm contadores independentes na mesma sessão.
- [x] `mvn test` passa com 80 testes.
- [x] O commit `feat:` da etapa está no GitHub.

**Dívidas assumidas:** sem banco e sem login, reiniciar o servidor perde as partidas; o modo bloqueado (403) e o progresso persistido entram nas etapas 6–8; o conteúdo da fase 1 é provisório e a identidade visual é a da etapa 1.

---

## 14. Critérios de aceite da etapa 5 — Dueto e Quarteto na tela

- [x] Médio mostra 2 tabuleiros com as pistas 1–2; Difícil mostra 4 com as pistas 1–4.
- [x] Cada tabuleiro tem índice ("Palavra n de N"), pista, `aria-label` próprio e selo "descoberta" quando resolvido.
- [x] Com mais de um tabuleiro, uma linha de progresso mostra "x de N palavras descobertas".
- [x] Dueto e Quarteto ficam em 2 colunas no desktop e empilham em 1 coluna abaixo de 640 px, sem rolagem horizontal.
- [x] O número de linhas vazias é calculado por tabuleiro (`limite − linhas jogadas`), não pelo contador global.
- [x] Tabuleiro resolvido ganha destaque e não recebe linhas novas; os outros continuam recebendo cada chute.
- [x] Vitória no Médio (2 palavras) e no Difícil (4 palavras) encerra e revela as respostas acentuadas.
- [x] Derrota no Difícil revela as quatro respostas.
- [x] `?nova=1` no Médio não reinicia a partida do Difícil.
- [x] A primeira visita não reescreve URLs com `;jsessionid`; o CSS carrega (bug corrigido nesta etapa, decisão D13).
- [x] `mvn test` passa com 90 testes.
- [x] O commit `feat:` da etapa está no GitHub.

---

## 15. Critérios de aceite da etapa 6 — Banco de dados

- [x] A role `palavra_culpada` e os bancos `palavra_culpada` (dev) e `palavra_culpada_teste` existem; a criação está documentada em `docs/banco.md`.
- [x] `ConfiguracaoBanco` lê `DB_URL`, `DB_USUARIO` e `DB_SENHA`, com padrões públicos só de desenvolvimento.
- [x] O `main` abre o pool HikariCP, aplica as migrations do Flyway e fecha o pool no shutdown.
- [x] A migration `V1__tabelas_iniciais.sql` cria `usuarios`, `fases`, `pistas` e `progresso`; rodar de novo não aplica nada.
- [x] O banco recusa fase fora de 0–100, ato fora de 1–4, fase 0 com ato e mais de quatro pistas por fase.
- [x] O banco recusa resposta com mais/menos de 5 letras, resposta repetida na mesma fase e modo fora de `FACIL`/`MEDIO`/`DIFICIL`.
- [x] O login aceita 3 a 20 caracteres (`a-z`, `0-9`, `_`) e é único.
- [x] `UsuarioRepositorio` cria, busca por nome e por id; nome repetido vira erro em pt-BR, não 500.
- [x] `FaseRepositorio` grava fase e quatro pistas numa transação; salvar de novo substitui as pistas sem duplicar.
- [x] `ProgressoRepositorio` registra uma vitória por usuário/fase/modo, mantém a data da primeira e o menor número de tentativas.
- [x] Testes de repositório usam o PostgreSQL de verdade e são pulados (não falham) quando o banco não está acessível.
- [x] `mvn test` passa com 108 testes.
- [x] O servidor sobe aplicando a migration e responde 200 em `/fase/1/facil`.
- [x] O commit `feat:` da etapa está no GitHub.

**Dívidas assumidas:** o login e o uso do banco pelas telas entram na etapa 7; a partida em andamento continua na sessão, então reiniciar o servidor ainda perde o jogo; o conteúdo das fases continua provisório até a etapa 9.

---

## 16. Critérios de aceite da etapa 7 — Login

- [x] `GET /cadastro` e `GET /login` mostram formulários renderizados no servidor, com o campo oculto `_csrf`.
- [x] Nome de usuário é normalizado para minúsculas, sem espaços nas pontas, e validado por `^[a-z0-9_]{3,20}$`.
- [x] Senha exige 8 caracteres; a confirmação precisa ser igual; senhas acima de 72 bytes (limite do BCrypt) são recusadas.
- [x] Cadastro grava apenas o hash BCrypt de custo 12; senha em texto puro não é gravada nem devolvida.
- [x] Nome repetido (mesmo com outra caixa) devolve **422** com "já está em uso", não 500.
- [x] Cadastro válido autentica o jogador e redireciona com **303**.
- [x] Login válido renova o id da sessão e volta para o destino pedido; login inválido devolve **401** com mensagem genérica.
- [x] Todo POST sem token CSRF devolve **403**; o token é renovado no login.
- [x] O cookie de sessão é `HttpOnly` e `SameSite=Lax` (verificado pelo `Set-Cookie`).
- [x] `GET /conta` sem sessão redireciona para `/login`; depois do login volta para `/conta`.
- [x] `POST /logout` invalida a sessão e redireciona para `/login`; `GET /logout` devolve 404.
- [x] O cabeçalho e o rodapé mostram "Entrar"/"Criar conta" para visitante e "Minha conta (nome)"/"Sair" para jogador logado.
- [x] `mvn test` passa com 131 testes (108 da etapa 6 + 23 novos).
- [x] O commit `feat:` da etapa está no GitHub.

**Dívidas assumidas:** o progresso por usuário/fase/modo e o mapa de fases entram na etapa 8; as partidas em andamento continuam na sessão e o logout as descarta; a página `/conta` ainda é simples e ganha os dados de progresso na etapa 8.

---

## 17. Critérios de aceite da etapa 8 — Mapa, narrativa e desbloqueio

- [x] `GET /mapa` lista as 101 fases (0–100) agrupadas em Tutorial + quatro atos de 25, com número, título e estado dos três modos.
- [x] O mapa calcula bloqueado/liberado/concluído no servidor e mostra o melhor número de tentativas de cada modo concluído.
- [x] A fase 0 (tutorial) libera Fácil, Médio e Difícil desde a primeira visita; concluí-la não é pré-requisito da fase 1.
- [x] A fase 1 está sempre aberta e começa só com o Fácil.
- [x] Vitória no Fácil libera o Médio; vitória no Médio libera o Difícil; modo concluído continua jogável.
- [x] A fase seguinte só abre depois dos três modos da anterior (D16), com teste de domínio e de HTTP.
- [x] `GET /fase/{numero}/{modo}` bloqueado devolve **403** com página explicando o pré-requisito e o link do modo/fase que falta.
- [x] `POST /partida/chute` para modo bloqueado devolve **403**, mesmo com partida aberta na sessão.
- [x] A vitória grava `progresso` (usuário, fase, modo, melhor tentativa) para jogador logado e sobrevive a logout e reinício do servidor.
- [x] Visitante vê o próprio progresso na sessão, que não vira progresso da conta ao entrar (RF-12).
- [x] `/conta` e `/mapa` mostram quantos dos 303 modos foram concluídos.
- [x] O `main` lê o conteúdo das fases do PostgreSQL; a migration `V2` semeia tutorial e fase 1 enquanto as 100 fases chegam na etapa 9.
- [x] `mvn test` passa com **157 testes** (131 anteriores + 26 novos), 20 classes.
- [x] O commit `feat:` da etapa está no GitHub.

**Dívidas assumidas:** só o tutorial e a fase 1 têm narrativa e pistas; as outras 99 fases aparecem no mapa como "em breve" até a etapa 9. O conteúdo ainda é lido por `CatalogoFasesDoBanco` com cabeçalhos provisórios de `FasesDemo`. As partidas em andamento continuam na sessão (reiniciar perde o jogo). Identidade visual e estatísticas ficam para a etapa 10; publicação e licença, para a etapa 11.
