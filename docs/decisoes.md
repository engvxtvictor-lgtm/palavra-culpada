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

### D11 — Dicionário de chutes

- **Data:** 2026-12-07
- **Decisão:** a lista base é a do repositório [`Gpossas/Termo`](https://github.com/Gpossas/Termo) (MIT), arquivo `br-utf8.txt-5-letras.txt` no commit `77c7f35`. Depois do filtro (NFD, sem marcas, `^[A-Z]{5}$`, dedupe, ordenação) sobram **5.374 palavras**, versionadas em `src/main/resources/palavras.txt`. O `Dicionario` revalida o arquivo ao carregar e o `ValidadorChute` devolve `Optional<ErroChute>` (vazio, tamanho, não alfabético, fora do dicionário).
- **Alternativas descartadas:** [`pythonprobr/palavras`](https://github.com/pythonprobr/palavras) (MPL-2.0, 10.584 palavras de 5 letras — amplo demais, aceita abreviações e formas raras); [`CaiqueDourado/dicionario-portugues`](https://github.com/CaiqueDourado/dicionario-portugues) (dados CC BY 4.0, compilação de origem difusa); lista própria inicial de ~2 mil palavras (risco de faltar palavra comum).
- **Motivo:** MIT é simples de atribuir, o tamanho (~5 mil) é o de um jogo e não de um dicionário, e é o vocabulário que quem joga Termo espera ver aceito. A validação no carregamento transforma erro de conteúdo em falha de build.
- **Consequências:**
  - As 404 palavras-resposta da etapa 9 precisam existir neste arquivo; o teste da etapa 9 falha se alguma faltar.
  - A origem, o filtro, o SHA-256 e o texto da licença MIT estão em [`dicionario.md`](dicionario.md).
  - O arquivo derivado é versionado; não é baixado em tempo de execução.
  - A licença do projeto em si continua pendente (decisão nº 6).

### D12 — Estado da partida na sessão e POST/redirect/GET

- **Data:** 2026-12-07
- **Decisão:** o estado de cada partida vive no servidor, na sessão do Javalin, num `Map<String, Partida>` com chave `numeroDoFase:slugDoModo` (`Partida.chave`). O domínio `Partida` não conhece HTTP nem sessão; quem lê e grava é o `JogoController`. O envio de chute usa POST/redirect/GET com **303**: o POST só altera o estado e redireciona; a mensagem (erro de validação, acerto, fim de jogo) vai em atributos de sessão consumidos no GET seguinte. `?nova=1` descarta a partida encerrada e começa outra. O conteúdo da fase é provisório (`FasesDemo`, fase 1) até a etapa 9.
- **Alternativas descartadas:** guardar tabuleiro e respostas em campos ocultos do formulário (o jogador vê e adultera); guardar a partida em cookie (a resposta iria para o cliente); gravar no banco agora (a etapa 6 ainda não existe); renderizar o resultado direto no POST sem redirect (F5 reenvia o chute e quebra o contador).
- **Motivo:** a resposta nunca sai do servidor antes do fim; o PRG evita reenvio ao recarregar; a chave por fase+modo permite manter partidas independentes nos três modos e retomar ao voltar para a fase.
- **Consequências:**
  - Reiniciar o servidor perde as partidas em andamento — aceito até a etapa 8, quando o progresso vai para o PostgreSQL.
  - Rodar mais de uma instância exigiria sessão compartilhada ou sticky session — decisão de publicação (nº 2).
  - O controller devolve **409** para chute em partida encerrada e **404** para fase/modo inexistente ou partida ausente.
  - `Partida.getRevelacoes()` devolve lista vazia enquanto a partida não terminou; é a trava contra vazamento no HTML.

### D13 — Sessão só por cookie (URL rewriting desligado)

- **Data:** 2026-12-07
- **Decisão:** fixar `SessionTrackingMode.COOKIE` no `SessionHandler` do Jetty, dentro de `App.createApp()`. O JSESSIONID viaja apenas no cookie, nunca na URL.
- **Alternativa descartada:** escrever `href="/css/estilo.css"` na mão e deixar os outros links como estão. O problema voltaria em qualquer `@{...}` novo, inclusive no `action` do formulário.
- **Motivo:** na primeira visita o navegador ainda não tem o cookie; o Jetty então reescreve as URLs com `;jsessionid=...`. O Javalin não reconhece matriz de parâmetros nas rotas, então `/css/estilo.css;jsessionid=...` dava **404** (página sem estilo) e o POST do formulário também falharia. Só aparecia no navegador: os testes HTTP mandavam cookie ou não seguiam o link.
- **Consequências:**
  - Navegador sem cookie não mantém a partida — aceitável para um jogo web.
  - O link do CSS e o `action` do formulário saem limpos; `AppTest.linksSemJsessionid` e uma asserção em `JogoControllerTest` travam a regressão.
  - A sessão continua no servidor (D12); mudar para cookie de sessão compartilhado é assunto da publicação (pendência nº 2).

### D14 — Esquema versionado e acesso ao PostgreSQL

- **Data:** 2026-12-07
- **Decisão:** o app fala com o PostgreSQL por HikariCP e Flyway. O `main` abre o pool, aplica as migrations de `classpath:db/migration` e só então sobe o Javalin; o pool é fechado num shutdown hook. As credenciais vêm de `DB_URL`, `DB_USUARIO` e `DB_SENHA`, com padrões públicos de desenvolvimento (`docs/banco.md`). O esquema usa o número da fase como chave (`fases.numero`, `pistas.fase_numero`) em vez de `id` gerado. As regras invariantes do conteúdo ficam também no banco (`CHECK`: fase 0–100, ato 1–4, quatro pistas por fase, resposta de 5 letras maiúsculas, modo válido). Os repositórios traduzem `SQLException` em `RepositorioException`, sem vazar JDBC para as camadas de cima.
- **Alternativas descartadas:** `CREATE TABLE` na mão (sem histórico e sem reprodução); H2 em memória nos testes (não exercita `CHECK`, `TIMESTAMPTZ` nem o SQL real); `id` sintético em `fases` (o número já é único e é a chave natural, inclusive na URL); guardar a senha do banco em `application.properties` (vai para o repositório).
- **Motivo:** migrations versionadas deixam o esquema reproduzível e evoluível; validar no banco protege até contra carga manual errada; testar no PostgreSQL real pega diferenças que o H2 esconderia.
- **Consequências:**
  - Uma migration aplicada não é editada; correção vira `V2`, `V3`, ...
  - Os testes de `dados` usam `palavra_culpada_teste` e são **pulados** quando o banco não está acessível — CI sem PostgreSQL continua verde, mas sem cobrir os repositórios.
  - O login (etapa 7) usa as tabelas `usuarios`; a partida em andamento continua em memória até o progresso persistido da etapa 8.
  - O usuário do banco não é superusuário: não cria banco nem altera o esquema fora das migrations.

### D15 — Cadastro, login, sessão e CSRF

- **Data:** 2026-12-08
- **Decisão:** o cadastro e o login ficam em `servico.UsuarioServico`, que depende da interface `dados.RepositorioUsuarios` (o app usa o PostgreSQL; os testes de HTTP usam uma implementação em memória). O nome é normalizado para minúsculas e validado por `^[a-z0-9_]{3,20}$`; a senha exige 8 caracteres e no máximo 72 bytes (limite do BCrypt). O hash usa `at.favre.lib:bcrypt` **0.10.2** com custo **12**. Todo POST passa por um filtro global que exige o campo `_csrf`, um token de 32 bytes por sessão, comparado em tempo constante e renovado no login. No login a sessão é renovada com `changeSessionId()`; o cookie é `HttpOnly` e `SameSite=Lax`. Depois do login o jogador volta para a rota que tentou abrir (guardada na sessão, só caminho local). O logout é apenas `POST` e invalida a sessão.
- **Alternativas descartadas:** guardar a senha em texto puro ou com SHA-256 (sem salt e rápido demais); validar CSRF só no formulário de login (o de chute também muda estado); usar `GET /logout` (logout por link/CSRF); deixar o usuário escolher maiúsculas (o banco já é único, normalizar evita contas "Nara" e "nara").
- **Motivo:** BCrypt com custo 12 é o alvo do RF-01 e resiste a força bruta; o token por sessão fecha o CSRF sem JavaScript; renovar o id no login evita fixação de sessão; a interface de repositório mantém os testes de tela rápidos e independentes do banco.
- **Consequências:**
  - Todo formulário novo precisa do `<input type="hidden" name="_csrf" th:value="${csrf}">`; o `Paginas.render` injeta o token em todos os templates.
  - `POST` sem token (ou com token de outra sessão) devolve **403**; token antigo depois do login também.
  - O cadastro devolve **422** com a lista de erros; login inválido devolve **401** com mensagem genérica.
  - O logout invalida a sessão inteira, então partidas em andamento se perdem — o progresso persistido chega na etapa 8.
  - A página `/conta` existe para provar o fluxo; o mapa de fases entra na etapa 8.

### D16 — Avanço de fase exige os três modos

- **Data:** 2026-12-09
- **Decisão:** a fase N+1 só abre depois de o jogador vencer **Fácil, Médio e Difícil** da fase N. Dentro da fase, os modos seguem em cadeia (Fácil → Médio → Difícil). Duas exceções: a fase 0 (tutorial) nasce com os três modos liberados e **não** é pré-requisito da fase 1; a fase 1 está sempre disponível para quem ainda não tem progresso. A liberação é calculada no servidor a cada requisição (`RegraDesbloqueio`), a partir do progresso do banco (jogador logado) ou da sessão (visitante). Modo já concluído continua jogável.
- **Alternativas descartadas:** liberar a fase seguinte apenas com o Fácil (daria para correr pela história sem jogar Dueto/Quarteto, tornando as pistas 2–4 opcionais); liberar tudo desde o início (contraria a progressão e expõe a narrativa fora de ordem); calcular o desbloqueio no navegador (o jogador poderia forjar o estado).
- **Motivo:** a história foi escrita para os três modos; exigir os três garante que o jogador veja as quatro pistas de cada fase e dá sentido ao mapa. O cálculo no servidor mantém a regra testável e à prova de adulteração (RF-10, RF-11, RF-14).
- **Consequências:**
  - `GET /fase/{numero}/{modo}` bloqueado devolve **403** com página explicando o pré-requisito e o link para o modo/fase que falta; `POST /partida/chute` bloqueado também devolve **403**.
  - O mapa mostra as 101 fases mesmo bloqueadas, com o estado de cada modo; fase ainda sem conteúdo aparece como "em breve".
  - A fase 0 não conta para abrir a fase 1; a fase 1 abre direto para visitante e para conta nova.
  - O progresso de visitante fica na sessão e não vira progresso da conta ao entrar (RF-12).

---

## Pendentes

| # | Decisão | Prazo | Observação |
|---|---|---|---|
| 2 | Publicação: caseiro, nuvem ou local | antes da etapa 11 | Define se entra Docker, CI e custo mensal |
| 3 | Identidade visual (paleta, tipografia, clima noir) | antes da etapa 10 | Vira o `static/css` e as variáveis de cor |
| 4 | Estatísticas do jogador | antes da etapa 10 | Sequência de vitórias, tentativas médias, fases por modo |
| 5 | Divisão em atos | antes da etapa 9 | Implementada em `Ato` (etapa 8): tutorial + 4 × 25 fases (1–25, 26–50, 51–75, 76–100). A etapa 9 revisa os cortes narrativos. |
| 6 | Licença do projeto (código próprio) | antes da etapa 11 | O repositório é público e ainda não tem `LICENSE`; a lista de palavras já tem a licença dela documentada |

**Resolvida:** a pendência nº 1 (avanço de fase) virou a **D16**, acima.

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
