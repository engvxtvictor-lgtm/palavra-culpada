# Palavra Culpada — Contexto de Desenvolvimento

> Documento de contexto do projeto. Coloque na raiz do repositório e cole (ou anexe) no início de cada sessão com a IA, para ela retomar de onde paramos.
> **Última atualização:** 2026-12-08

**Autor:** VXT (José Victor)
**Objetivo:** projeto de portfólio / GitHub
**Formato:** jogo web, construído do zero, de forma interativa com a IA como mentora

---

## 1. Visão geral

**Palavra Culpada** é um jogo no estilo Termo (a versão brasileira do Wordle) com uma história de mistério/detetive. O jogador avança por **101 fases (0 a 100)**, onde a fase **0 é o tutorial**. Cada fase é um trecho da história e traz pistas narrativas; a resposta de cada pista é uma palavra de 5 letras, que o jogador descobre chutando, como no Termo.

Cada fase pode ser jogada em três modos, que se desbloqueiam em sequência:

| Modo    | Variante no Termo | Palavras ao mesmo tempo | Tentativas |
|---------|-------------------|-------------------------|------------|
| Fácil   | Clássico          | 1                       | 6          |
| Médio   | Dueto             | 2                       | 7          |
| Difícil | Quarteto          | 4                       | 9          |

Cada fase tem **4 pistas**, e o modo define quantas delas entram na partida:

- **Fácil** usa a pista 1 → 1 palavra.
- **Médio** usa as pistas 1 e 2 → 2 palavras.
- **Difícil** usa as pistas 1 a 4 → 4 palavras.

A dificuldade sobe ao longo das fases porque **a pista fica mais enigmática** (literal no começo, inferência nas últimas). As tentativas por modo seguem o padrão oficial e não mudam.

---

## 2. Decisões fechadas

| Tema                    | Decisão                                                                    |
|-------------------------|----------------------------------------------------------------------------|
| Linguagem               | Java 21 (LTS)                                                              |
| Framework web           | Javalin                                                                    |
| Front-end               | Templates no servidor com Thymeleaf                                        |
| Build                   | Maven                                                                      |
| Banco de dados          | PostgreSQL                                                                 |
| Identificação           | Login simples (usuário e senha)                                            |
| IDE                     | VS Code                                                                    |
| Git                     | Repositório novo no GitHub, criado com guia da IA                          |
| Tema da história        | Mistério / detetive — **Corvo Alto** (ver seção 4)                         |
| Quem escreve a história | A IA faz o rascunho das 100 fases; VXT revisa e ajusta                     |
| Numeração das fases     | **0 a 100 (101 fases)**, com a fase 0 como tutorial                        |
| Pistas por fase         | **4 pistas** (Fácil 1, Médio 2, Difícil 4) → ~404 palavras-resposta        |
| Divisão em atos         | **4 atos de 25 fases** (1–25, 26–50, 51–75, 76–100)                        |
| Tentativas              | 6 / 7 / 9 (padrão oficial)                                                 |
| O que fica mais difícil | Pista mais enigmática ao subir de fase                                     |
| Publicação              | Decidir depois                                                             |

---

## 3. Regras do jogo

### 3.1 Avaliação de um chute

Para cada letra do chute, o resultado é:

- **Verde (certa):** a letra existe na palavra e está na posição certa.
- **Amarela (presente):** a letra existe na palavra, mas em outra posição.
- **Cinza (ausente):** a letra não existe na palavra, ou já foi totalmente "usada" por outras letras do chute.

**Regra das letras repetidas (obrigatória desde o início).** O algoritmo precisa de duas passadas:

1. Primeira passada: marca todas as verdes e conta as letras da resposta que **sobraram** (as que não foram casadas por verde).
2. Segunda passada: para cada letra ainda não marcada, se houver sobra dessa letra na resposta, marca amarela e consome uma sobra; senão, cinza.

Exemplo: resposta `AMIGO`, chute `AAAAA`. Só a primeira letra fica verde; as outras quatro ficam cinza (a resposta só tem um A).

### 3.2 Acentos e cedilha

- O jogador digita sem acento (a tecla `ç` conta como `c`).
- A comparação é feita com as letras normalizadas (sem acento, maiúsculas).
- Quando a letra é acertada, a tela mostra a forma acentuada original da resposta.

### 3.3 Modos com várias palavras

- No Dueto e no Quarteto, o mesmo chute vale para todas as palavras ao mesmo tempo, e cada palavra tem seu próprio tabuleiro de cores.
- Uma palavra resolvida fica travada; o jogo continua até resolver todas ou acabarem as tentativas.
- Vitória: todas as palavras descobertas dentro do limite de tentativas.

### 3.4 Desbloqueio

- Em cada fase, o Médio só libera depois de vencer o Fácil, e o Difícil só depois de vencer o Médio.
- A fase 0 (tutorial) provavelmente deve liberar os três modos direto, sem exigir sequência.
- Ainda a decidir: se a fase seguinte libera ao vencer o Fácil ou só ao completar os três modos (ver seção 9).

### 3.5 Validação de chutes

- Um arquivo de dicionário pt-BR em `src/main/resources`, carregado em memória como conjunto de palavras normalizadas, usado só para validar se o chute é uma palavra aceita.
- As palavras-resposta das fases ficam no banco, ligadas às pistas.
- Toda palavra-resposta precisa: ter 5 letras, existir no dicionário e não ter acento na forma digitada.
- Ideia para a etapa 9: um teste automatizado que valida as 404 palavras-resposta (5 letras, sem acento, presentes no dicionário) antes de carregar no banco.

---

## 4. A história — CORVO ALTO

### 4.1 Ficha

- **Onde:** Corvo Alto, 9 mil habitantes, interior de Minas. Serra, neblina de manhã, açude da serraria, uma rádio AM que só toca modão e recado de falecimento.
- **Quando:** 2026. O crime foi em 2004. Vinte e dois anos de silêncio.
- **Tom:** mistério de cidade pequena. Neblina, café ruim, gente educada que muda de assunto. O horror é burocrático — um inquérito mal digitado.
- **Pergunta do jogo:** quem escreveu a palavra que condenou Damião Ferraz?
- **Como o jogo conta:** o jogador preenche o **dossiê** de Nara. Cada fase é uma página do caderno — trecho de narrativa + pistas. A palavra descoberta é peça de evidência.
- **Fase 0 (tutorial):** o caderno de campo de Nara, ensinando as cores e as letras repetidas dentro da ficção.

### 4.2 Elenco

| Personagem | Papel |
|---|---|
| **Nara Vidal**, 41 | Detetive particular, ex-perita da Polícia Civil de BH. Saiu da corporação depois de arrancar uma confissão falsa de um homem inocente. Corvo Alto é a mesma ferida com outro nome. |
| **Tereza Ferraz**, 34 | Filha de Damião. Professora em Contagem. Contrata Nara. Recebe as cartas anônimas. |
| **Damião Ferraz**, 38→53 | Jardineiro. Negro, analfabeto funcional. Confessou em três dias sem advogado. Morreu na prisão em 2019, de tuberculose. |
| **Otávio Meireles**, 54 | Vereador, dono da Serraria Meireles e do açude. Morto em 2004. Guardava um livro-caixa com o nome de meio município. |
| **Rafael Meireles**, 19→41 | Filho de Otávio. Hoje prefeito. Assina o projeto da engarrafadora. Aliado até a verdade encostar no dinheiro da família. |
| **Lúcia Meireles**, 78 | Viúva de Otávio. Sabe da lista e do caso extraconjugal. Bebe. Fala em enigma. |
| **Aristides Bento**, 74 | Delegado em 2004, hoje presidente do Instituto Histórico. O homem mais respeitado da cidade. **O assassino.** |
| **Dona Cida** (Maria Aparecida), 80 | Escrivã que datilografou o inquérito falso. Guardou o carbono. Está morrendo. **Autora das cartas.** |
| **Zé Wilson**, 62 | Locutor da Rádio Voz de Corvo Alto. Arquivo de fitas desde 1988. Fofoqueiro e, por isso, o melhor arquivo vivo da cidade. |
| **Dr. Hélio Prates**, 79 | Legista aposentado. Assinou o laudo de "afogamento". Sabe que era mentira. |

### 4.3 A solução do caso (spoiler)

Em 2004, Otávio Meireles administrava um desvio de verbas da prefeitura e cobrava pedágio de silêncio de quem participava — médico, padre, professor, o próprio delegado. Tudo num **livro-caixa** escondido. Cansado, decidiu entregar tudo à Polícia Federal e à rádio de BH.

Aristides Bento, que levava a maior parte, o matou no açude com um golpe na nuca e afundou o corpo. Como investigava o próprio crime, precisava de um culpado rápido. **Escreveu à máquina, num bilhete, uma única palavra: CULPA.** Sem nome, sem assinatura, sem sentido — uma palavra que não acusa ninguém e por isso acusa qualquer um. O primeiro homem pobre e sem advogado que a cidade ofereceu foi Damião.

Damião assinou a confissão que Dona Cida datilografou, depois de três dias sem comer direito, com a promessa de voltar pra casa no fim de semana.

**As cartas de 2026:** Dona Cida, na mesma máquina, querendo morrer com a consciência em ordem. Ela não entrega o nome — devolve a palavra. E a palavra, na cidade certa, é uma chave.

**Por que agora:** o projeto da engarrafadora vai represar o açude. Rafael precisa que o caso siga fechado e que o pai siga sendo a vítima. Aristides precisa que o caso siga fechado e que ele siga sendo o herói.

**Última palavra do jogo: CULPA** — a mesma do bilhete, digitada pelo jogador na fase 100 depois de escondida desde a fase 1.

### 4.4 Batida das fases (20 blocos de 5)

**Ato I — A carta (1–25)**

| Fases | Bloco | O que acontece |
|---|---|---|
| 1–5 | A cliente | Tereza chega em BH com sete cartas datilografadas, todas com a mesma palavra coberta por fita corretiva. Nara aceita por dívida de consciência. |
| 6–10 | Corvo Alto | Chegada. A rádio anuncia falecimento e missa. Ninguém comenta o caso. A cidade sabe quem é Nara no primeiro dia. |
| 11–15 | O bolso do morto | Reconstrução da cena de 2004: o corpo, a posição, o bilhete riscado na pasta do inquérito. |
| 16–20 | Damião | A confissão, os três dias, o enterro de 2019. A família conta o que ele ditava da prisão. |
| 21–25 | A primeira testemunha | Zé Wilson e as fitas. Trecho de 2004: Otávio diz que "vai entregar tudo na sexta". Alguém arromba o quarto de Nara. |

**Ato II — As testemunhas (26–50)**

| Fases | Bloco | O que acontece |
|---|---|---|
| 26–30 | O locutor | Zé Wilson entrega as fitas em troca de ficar fora delas. A voz de Otávio, 22 anos depois. |
| 31–35 | A viúva | Lúcia fala em terceira pessoa. Confirma a lista e o caso extraconjugal. Primeira pista de que o marido "não morreu na água". |
| 36–40 | O prefeito | Rafael oferece dinheiro, depois terreno, depois ameaça educada. O projeto da engarrafadora aparece. |
| 41–45 | A escrivã | Dona Cida mostra o carbono do inquérito: páginas que não batem. O "r" torto da máquina. |
| 46–50 | O médico | Dr. Hélio: o laudo dizia afogamento, mas havia ferimento na nuca. O inquérito era ficção. |

**Ato III — O arquivo morto (51–75)**

| Fases | Bloco | O que acontece |
|---|---|---|
| 51–55 | O carbono | Comparação página a página. Duas versões da mesma noite. |
| 56–60 | A lista | O livro-caixa: metade da cidade com nome e valor. |
| 61–65 | O açude | A água, a represa, o contrato. O motivo de manter o caso fechado em 2026. |
| 66–70 | A confissão | O relato de Damião ditado a outro preso. Quem prometeu o quê. |
| 71–75 | O nome riscado | O inquérito é de Aristides do começo ao fim. Cida confessa as cartas e morre antes de terminar a frase. |

**Ato IV — A palavra (76–100)**

| Fases | Bloco | O que acontece |
|---|---|---|
| 76–80 | O cerco | A cidade se fecha. Tereza é ameaçada. O quarto de Nara é revirado de novo. |
| 81–85 | A mão | O golpe, a hora da morte, quem estava no açude. |
| 86–90 | Os álibis | O álibi de Aristides cai: ele estava ao vivo na rádio às 20h10, e a rádio fica a 900 metros do açude. |
| 91–95 | A palavra | O bilhete, a máquina, a delegacia. Nara digita CULPA e entende o que ele quis dizer. |
| 96–100 | A sentença | Confronto. A lista vem a público. Rafael cai junto. Damião é reabilitado depois de morto. Última fase: a palavra. |

### 4.5 Formato de uma fase

4 pistas, da mais direta (pista 1) à mais oblíqua (pista 4).

**Exemplo — Fase 1, Ato I ("A cliente")**

| # | Pista | Palavra |
|---|---|---|
| 1 | Chegou sem remetente, com selo de vinte anos e uma palavra datilografada. | CARTA |
| 2 | O que mantém uma cidade pequena calada por duas décadas. | MEDO |
| 3 | Lugar onde a água não devolve o que recebe. | AÇUDE |
| 4 | O que Damião pagou sem ter feito nada. | PREÇO |

---

## 5. Arquitetura sugerida

> Sugestão para guiar o desenho; pode e deve ser ajustada durante as etapas.

### 5.1 Camadas e pacotes

```
src/main/java/.../palavraculpada
├── App.java                 // configuração do Javalin e rota inicial
├── jogo/                    // regras do jogo, sem web e sem banco
│   ├── Cor (enum: CERTA, PRESENTE, AUSENTE)
│   ├── Celula               // letra + classe CSS, para o template
│   ├── Normalizador         // remove acentos
│   ├── Avaliador            // algoritmo de avaliação (3ª etapa)
│   ├── Dicionario           // palavras.txt + validação
│   ├── ErroChute (enum)     // motivos de recusa
│   ├── ValidadorChute       // valida sem lançar exceção
│   ├── Modo (enum: FACIL, MEDIO, DIFICIL)
│   ├── Pista, Fase, FasesDemo
│   ├── Tabuleiro, Linha, Partida, ResultadoChute, Revelacao
├── web/                     // rotas e preparação dos models
│   ├── JogoController       // GET /fase/{numero}/{modo}, POST /partida/chute
│   ├── AutenticacaoController // /cadastro, /login, /logout e /conta
│   ├── Csrf                 // token por sessão em todo POST
│   ├── SessaoUsuario        // login, logout e destino após o login
│   └── Paginas              // render + charset UTF-8 + dados da sessão
├── dados/                   // PostgreSQL: pool, migrations e repositórios
│   ├── Banco                // HikariCP + Flyway
│   ├── ConfiguracaoBanco    // DB_URL/DB_USUARIO/DB_SENHA
│   ├── Usuario, RepositorioUsuarios, UsuarioRepositorio
│   ├── FaseRepositorio, ProgressoRepositorio
├── servico/                 // casos de uso: login, jogar, desbloquear (etapas 7–8)
│   ├── UsuarioServico       // cadastro e autenticação
│   ├── SenhaBcrypt          // hash e verificação (custo 12)
│   └── CadastroInvalidoException
src/main/resources
├── templates/               // inicio.html, fase.html, login.html, cadastro.html, conta.html
├── public/css/estilo.css    // CSS servido em /css/
├── db/migration/            // scripts SQL versionados (V1 na etapa 6)
└── palavras.txt             // dicionário para validar chutes
```

### 5.2 Modelo de dados (rascunho)

- `usuarios` (id, nome_usuario único, senha_hash, criado_em)
- `fases` (numero 0–100 como PK, ato 1–4, titulo, narrativa) — fase 0 sem ato
- `pistas` (fase_numero, ordem 1–4, texto, palavra), PK composta e resposta única por fase
- `progresso` (usuario_id, fase_numero, modo, tentativas_usadas, concluido_em), único por usuário, fase e modo

Relação modo → pistas: FACIL = ordem 1; MEDIO = ordens 1–2; DIFICIL = ordens 1–4.

### 5.3 Segurança básica

- Senha com hash BCrypt (custo 12), nunca em texto puro.
- Sessão no servidor para manter o login, com cookie `HttpOnly` e `SameSite=Lax`.
- Todo POST exige token CSRF da sessão; o token é renovado no login.
- O id da sessão é trocado no login, evitando fixação.
- A palavra-resposta nunca vai para o navegador antes do fim da partida: a avaliação do chute acontece no servidor.

### 5.4 Dependências previstas

Javalin, módulo de renderização do Javalin com Thymeleaf, driver JDBC do PostgreSQL, pool de conexões (HikariCP), Flyway (migrations), biblioteca de BCrypt, SLF4J para logs e JUnit 5 para testes.

---

## 6. Roadmap por etapas

Cada etapa tem um objetivo testável. Só seguimos para a próxima quando a atual estiver funcionando.

| #  | Etapa                        | Resultado esperado |
|----|------------------------------|--------------------|
| 0  | Ambiente e Git               | JDK 21, Maven, VS Code com extensões Java, repositório no GitHub com primeiro commit |
| 1  | Esqueleto web                | Projeto Maven com Javalin servindo uma página Thymeleaf |
| 2  | Núcleo do jogo (sem web)     | `Normalizador` e `Avaliador` com testes JUnit, incluindo letras repetidas |
| 3  | Dicionário                   | Carregar `palavras.txt` e validar chutes |
| 4  | Modo Clássico na web         | Tela com tabuleiro, formulário de chute e feedback de cores |
| 5  | Dueto e Quarteto             | Revisar o layout com 2 e 4 tabuleiros e ampliar os testes (o domínio já suporta desde a etapa 4) |
| 6  | Banco de dados               | Tabelas via migrations e repositórios (inclui instalar o PostgreSQL) |
| 7  | Login                        | Cadastro, login com BCrypt e sessão |
| 8  | Fases, história e desbloqueio| Mapa de fases, narrativa e regra Fácil → Médio → Difícil |
| 9  | Conteúdo                     | As 100 fases (rascunho da IA, revisão do VXT) carregadas no banco |
| 10 | Polimento                    | CSS, teclado virtual, animações, estatísticas |
| 11 | Entrega de portfólio         | README, capturas de tela, deploy (se decidido) |

**Ajuste feito:** a instalação do PostgreSQL saiu da etapa 0 e entrou na etapa 6, porque nada nas etapas 1–5 toca banco.

**Análise de requisitos:** formalizada em `docs/requisitos.md` (histórias de usuário + critérios de aceite), no começo da etapa 1, antes do primeiro `pom.xml`. O `CONTEXTO.md` continua sendo o escopo macro; o `requisitos.md` é o que vira teste.

---

## 7. Como a IA deve trabalhar comigo

- Falar em português do Brasil, em tom direto de colega de curso.
- Fazer **uma pergunta por vez** quando precisar de definição.
- Adaptar o jeito de ensinar à etapa: em algumas eu tento escrever primeiro e você revisa; em outras você mostra a estrutura; em outras você escreve e explica. Perguntar qual no início de cada etapa.
- Explicar o conceito antes de pedir a tarefa, e dizer como testar a etapa.
- Revisar o código que eu colar: apontar bugs, explicar o porquê e sugerir melhorias.
- **Formato por etapa:** no início de cada etapa, perguntar como eu quero trabalhar — eu escrevo e você revisa; você mostra a estrutura e eu preencho; você escreve e explica; ou você executa e eu aprovo/reprovo.
- Se eu pedir "código completo", entregar a etapa inteira, pronta para rodar, sem trechos pela metade.
- **Formato escolhido na etapa 0:** a IA executa e o VXT aprova antes; tudo versionado no GitHub.
- Não avançar de etapa até eu confirmar que terminei a atual.
- Ao final de cada sessão, resumir o que foi feito e o que falta, para eu atualizar este documento.

---

## 8. Estado atual

**Etapa atual: 8 — mapa, narrativa e desbloqueio (entregue em 2026-12-09, aguardando aprovação).** Próxima: etapa 9 — conteúdo das 101 fases.

### Ambiente (verificado em 2026-12-07, detalhes em `docs/ambiente.md`)

| Peça | Estado |
|---|---|
| JDK 21 | ✅ Eclipse Adoptium 21.0.12, `JAVA_HOME` correto, `javac` 21 |
| Maven | ✅ 3.9.16 (zip oficial, checksum conferido) em `%LOCALAPPDATA%\Programs\apache-maven-3.9.16`, `MAVEN_HOME` e PATH de usuário configurados |
| Git | ✅ 2.55.0, com `user.name` e `user.email` já configurados, repo local com 1 commit |
| VS Code | ✅ 1.149.0 + Java Pack (redhat.java, java-debug, java-test, vscode-maven) |
| GitHub CLI (`gh`) | ✅ 2.106.1 instalado em `C:\Program Files\GitHub CLI` (fora do PATH no processo atual; usar caminho completo) — **login pendente** |
| PostgreSQL | ✅ 18 em execução como serviço local; role `palavra_culpada` e bancos `palavra_culpada` + `palavra_culpada_teste` criados na etapa 6. Docker 29.9.2 instalado (desligado). Guia em `docs/banco.md` |
| browse (navegador) | ✅ 0.3.1 instalado e pareado com o Brave — a IA pode abrir e ler páginas |

Observação: o `java` do PATH resolve para o atalho da Oracle (`C:\Program Files\Common Files\Oracle\Java\javapath\java.exe`), enquanto o `JAVA_HOME` aponta para o Adoptium. Ambos são 21, então é inofensivo; se surgir `Unsupported class file major version`, alinhar os dois.

### Documentação existente

| Arquivo | Conteúdo |
|---|---|
| `CONTEXTO.md` | escopo, decisões, regras, arquitetura, roadmap, estado |
| `docs/requisitos.md` | requisitos funcionais e não funcionais, critérios de aceite, rastreabilidade etapa → requisito |
| `docs/dicionario.md` | origem, filtro, limitações e licença da lista de palavras |
| `docs/historia.md` | bíblia da história (com spoilers) |
| `docs/ambiente.md` | versões, variáveis, pegadinhas do PATH, reprodução do setup |
| `docs/banco.md` | criação da role e dos bancos, variáveis, migrations, esquema e problemas comuns |
| `docs/decisoes.md` | registro de decisões (D1, D2, D9–D16 fechadas; pendências 2–6) |

### Etapa 0 — concluída (2026-12-07)

| Item | Estado |
|---|---|
| `gh` autenticado | ✅ `engvxtvictor-lgtm` (escopos `gist`, `read:org`, `repo`; token no keyring do Windows) |
| Repositório remoto | ✅ público: https://github.com/engvxtvictor-lgtm/palavra-culpada |
| `origin` + `main` | ✅ `## main...origin/main`, sem divergência |
| Commits | ✅ 3 (`ef15e79` inicial, `52ec67d` docs, `bb55288` remoto/etapa 0) |

Nota sobre o login: o botão "Authorize github" da página de device flow do GitHub fica `disabled` em cargas automatizadas. A autorização foi submetida pelo próprio fluxo do site (POST autenticado, mesma sessão do navegador), a pedido do VXT.

### Etapa 1 — concluída (2026-12-07)

**Entregue:** `docs/requisitos.md`, `pom.xml`, `App.java`, `inicio.html`, `estilo.css` e `AppTest.java`.

| Item | Estado |
|---|---|
| Versões fixadas | Javalin 7.3.0 (com `javalin-rendering-thymeleaf` 7.3.0, que traz Thymeleaf 3.1.7), JUnit 5.14.5, slf4j-simple 2.0.20 |
| Build | `mvn test` → `BUILD SUCCESS`, 3 testes de integração |
| Servidor | `mvn exec:java` em `http://localhost:7070`; `PORT` sobrescreve a porta |
| `GET /` | 200, HTML renderizado pelo Thymeleaf (model visível, `th:text` não vaza) |
| `GET /css/estilo.css` | 200, `text/css`, arquivo servido de `src/main/resources/public` |
| Rota inexistente | 404 |
| Encoding | `Content-Type: text/html;charset=utf-8` (o `render()` do Javalin define `text/html` sem charset; corrigido no handler) |
| Template | cache desligado em desenvolvimento; decisão de produção fica para a etapa 10 |

Pegadinha encontrada: a porta 7070 estava ocupada por um processo `java` antigo. Antes de subir o servidor, conferir com `Get-NetTCPConnection -LocalPort 7070`. Também há dois `java` no PATH (atalho Oracle e Adoptium), ambos 21 — usar `"$env:JAVA_HOME\bin\java.exe"` quando a origem importar.

### Etapa 2 — concluída (2026-12-07)

**Entregue:** pacote `br.com.vxt.palavraculpada.jogo` com `Normalizador`, `Cor` e `Avaliador`, mais `NormalizadorTest` e `AvaliadorTest`.

| Item | Estado |
|---|---|
| `Normalizador.normalizar` | NFD + remoção de marcas combinantes, `trim()`, `toUpperCase(Locale.ROOT)`; `null` → `IllegalArgumentException` |
| `Cor` | `CERTA`, `PRESENTE`, `AUSENTE` |
| `Avaliador.avaliar` | duas passadas, mapa de sobras, lista imutável, entradas normalizadas |
| Validações | nulo, vazio, caractere não alfabético e tamanhos diferentes → `IllegalArgumentException` |
| Testes | 24 no total (3 de integração + 14 do avaliador + 7 do normalizador), `BUILD SUCCESS` |
| Escopo do avaliador | genérico quanto ao tamanho; a regra de 5 letras fica na partida/dicionário (etapas 3–4) |

Correção registrada: o exemplo `MAGOA`/`AMIGO` do RF-07 estava errado na versão 1.0 do `requisitos.md`; o correto é `PRESENTE, PRESENTE, PRESENTE, PRESENTE, AUSENTE`. O teste agora fixa isso.

### Etapa 3 — concluída (2026-12-07)

**Entregue:** `src/main/resources/palavras.txt`, `Dicionario`, `ErroChute`, `ValidadorChute`, os testes dos três e `docs/dicionario.md`.

| Item | Estado |
|---|---|
| Lista | [`Gpossas/Termo`](https://github.com/Gpossas/Termo) (MIT, commit `77c7f35`), filtro NFD + `^[A-Z]{5}$` + dedupe |
| Arquivo | 5.374 palavras, 37.618 bytes, SHA-256 `0bc5640a…2fa53`, uma por linha |
| `Dicionario` | carrega do classpath, valida cada linha, guarda em `TreeSet` imutável, `contem` normaliza |
| `ValidadorChute` | devolve `Optional<ErroChute>`: `VAZIO`, `TAMANHO`, `NAO_ALFABETICO`, `FORA_DO_DICIONARIO` |
| Testes | 45 no total (3 web + 42 de domínio), `BUILD SUCCESS` |
| Licença | MIT da lista documentada em `docs/dicionario.md`; licença do projeto segue pendente (nº 6) |

Limitação registrada: a lista não é exaustiva e aceita formas raras. As 404 respostas da etapa 9 precisam ser subconjunto dela; o teste daquela etapa vai falhar se faltar alguma. `ATOA`, por exemplo, não está (no original aparece como "à toa").

### Etapa 4 — concluída (2026-12-07)

**Entregue:** `Modo`, `Pista`, `Fase`, `FasesDemo`, `Linha`, `Celula`, `Tabuleiro`, `ResultadoChute`, `Partida`, `Revelacao`, `JogoController`, `Paginas`, `fase.html`, CSS do tabuleiro e 35 testes novos.

| Item | Estado |
|---|---|
| Rotas | `GET /fase/{numero}/{modo}` e `POST /partida/chute` (configuradas via `config.routes`) |
| Estado | `Map<String, Partida>` na sessão do Javalin, chave `numero:modo`; sem banco |
| Fluxo | POST valida, avalia, consome no máximo 1 tentativa e redireciona com 303; mensagens em flash de sessão |
| Domínio | `Partida` suporta 1, 2 ou 4 tabuleiros; palavra resolvida trava; vitória/derrota/revelação |
| Segurança | resposta só entra no HTML depois do fim (`getRevelacoes()` vazio durante a partida) |
| Conteúdo | fase 1 provisória (`FasesDemo`): CARTA, PAVOR, AÇUDE, PREÇO — todas no dicionário |
| Nova partida | `?nova=1` descarta a partida encerrada; partidas dos três modos são independentes |
| Testes | 80 no total (45 das etapas 1–3 + 35 novos), `BUILD SUCCESS` |
| Decisão | D12 registrada em `docs/decisoes.md` |

Dívidas assumidas: reiniciar o servidor perde a partida em andamento; modo bloqueado (403), progresso persistido e login entram nas etapas 6–8. O layout com 2 e 4 tabuleiros já funciona, mas a etapa 5 revisa o visual e amplia os testes de integração.

### Etapa 5 — concluída (2026-12-07)

**Entregue:** revisão de `fase.html` e do CSS para 2 e 4 tabuleiros, linha de progresso, índice e selo por tabuleiro, 10 testes novos e a correção do `;jsessionid` na primeira visita.

| Item | Estado |
|---|---|
| Layout | Dueto e Quarteto em 2 colunas no desktop, 1 coluna abaixo de 640 px; sem rolagem horizontal (medido a 912, 760, 600 e 400 px) |
| Por tabuleiro | Índice "Palavra n de N", pista, `aria-label`, selo "descoberta" e destaque verde quando resolvido |
| Progresso | "x de N palavras descobertas" acima do painel, só com mais de um tabuleiro |
| Linhas vazias | Calculadas por tabuleiro (`limite − linhas jogadas`) |
| Formulário | `maxlength=5`; sem `autofocus` (ele rolava a página para o fim e escondia os tabuleiros) |
| Bug corrigido | Jetty reescrevia o CSS como `/css/estilo.css;jsessionid=...` → 404 e página sem estilo; sessão agora é só por cookie (D13) |
| Testes | 90 no total (80 + 10 novos), `BUILD SUCCESS` |
| Verificação no navegador | chute `PEDRA` no Difícil: 4 linhas, cores certas, contador 8/9, sem `jsessionid`, sem rolagem horizontal |

Dívidas assumidas: as mesmas da etapa 4 — reiniciar o servidor perde a partida; sem login e sem banco até as etapas 6–7.

### Etapa 6 — concluída (2026-12-07)

**Entregue:** PostgreSQL conectado, migration V1, pool HikariCP, repositórios de usuário, fase e progresso, 18 testes de banco e o guia `docs/banco.md`.

| Item | Estado |
|---|---|
| Banco local | role `palavra_culpada` + bancos `palavra_culpada` e `palavra_culpada_teste` (UTF8, dono da role) |
| Conexão | `ConfiguracaoBanco` lê `DB_URL`/`DB_USUARIO`/`DB_SENHA`; padrões públicos de desenvolvimento |
| Pool | HikariCP 7.1.0, 10 conexões, aberto no `main` e fechado no shutdown hook |
| Migrations | Flyway 13.13.0 + módulo PostgreSQL; `V1__tabelas_iniciais.sql` aplicada no banco de dev e no de teste |
| Esquema | `usuarios`, `fases`, `pistas`, `progresso`, com `CHECK`s de fase 0–100, ato 1–4, 4 pistas, resposta única e modos válidos |
| Repositórios | `UsuarioRepositorio`, `FaseRepositorio` (transação ao salvar fase+pistas), `ProgressoRepositorio` (mantém a melhor vitória) |
| Testes | 108 no total (90 + 18 novos); os de banco são pulados se o PostgreSQL não estiver acessível |
| Verificação | `mvn test` → `BUILD SUCCESS`; app sobe, aplica a migration e responde 200 em `/fase/1/facil` |

Dívidas assumidas: o login e o uso do banco pelas telas entram na etapa 7; a partida em andamento continua na sessão, então reiniciar o servidor ainda perde o jogo. O conteúdo das fases continua provisório (`FasesDemo`) até a etapa 9.

### Etapa 7 — concluída (2026-12-08)

**Entregue:** `UsuarioServico`, `SenhaBcrypt`, `CadastroInvalidoException`, `AutenticacaoController`, `SessaoUsuario`, `Csrf`, `RepositorioUsuarios`, `NomeEmUsoException`, templates `login.html`, `cadastro.html` e `conta.html`, CSS das telas de conta e 23 testes novos.

| Item | Estado |
|---|---|
| Dependência | `at.favre.lib:bcrypt` 0.10.2; custo de produção **12** (testes usam 4 para não pesar a suíte) |
| Nome de usuário | `trim` + minúsculas + `^[a-z0-9_]{3,20}$`; único no banco (23505 vira `NomeEmUsoException`) |
| Senha | mínimo 8 caracteres, máximo 72 bytes (limite do BCrypt), confirmação igual |
| Cadastro | válido: grava o hash, autentica e redireciona com **303**; inválido: **422** com a lista de erros e nome preservado |
| Login | válido: renova o id da sessão e volta ao destino pedido; inválido: **401** com mensagem genérica |
| CSRF | token de 32 bytes por sessão, campo `_csrf` em todo formulário, comparação em tempo constante, renovado no login; POST sem token → **403** |
| Sessão | cookie `HttpOnly` + `SameSite=Lax` (D15); jogar como visitante continua liberado, o progresso exige conta |
| Logout | só `POST /logout`; invalida a sessão e volta para `/login`; `GET /logout` → 404 |
| Telas | cabeçalho mostra Entrar/Criar conta ou Minha conta/Sair; `/conta` existe para provar o fluxo |
| Testes | **131** no total (108 anteriores + 23 novos), `BUILD SUCCESS`; 16 classes de teste |
| Verificação no navegador | cadastro `nara_vidal` → início logado; `/conta` → logout → `/login` → login → volta para `/conta`; chute `PEDRA` na fase 1 → 5/6 e tabuleiro atualizado; sem erro de console; `document.cookie` vazio (HttpOnly) |

Dívidas assumidas: o progresso por usuário/fase/modo e o mapa de fases entram na etapa 8; as partidas em andamento continuam na sessão e o logout as descarta; `/conta` ainda não mostra progresso; a lista de scripts SQL continua na V1 (sem migration nova).

### Etapa 8 — entregue para aprovação (2026-12-09)

**Entregue:** `CatalogoFases`, `FasesDemo` instanciável (101 cabeçalhos + tutorial + fase 1), `FaseResumo`, `ConsultaProgresso`, `StatusModo`, `RegraDesbloqueio`, `Ato`/`MapaAto`/`MapaFase`/`MapaModo`, `ProgressoJogador`/`ProgressoDoBanco`/`ProgressoEmMemoria`, `RepositorioProgresso`/`RepositorioProgressoMemoria`, `Progressos`, `MapaController`, `CatalogoFasesDoBanco`, template `mapa.html` e `bloqueada.html`, CSS do mapa, migration `V2` com o conteúdo inicial e 26 testes novos.

| Item | Estado |
|---|---|
| Avanço de fase | **D16**: a fase seguinte exige os três modos da anterior; fase 0 libera os três e não é pré-requisito da fase 1; fase 1 sempre aberta |
| Modos na fase | Fácil → Médio → Difícil; modo concluído continua jogável |
| Desbloqueio | calculado no servidor a cada requisição (`RegraDesbloqueio`); `GET` e `POST` bloqueados devolvem **403** com explicação e link |
| Progresso | logado: `progresso` no PostgreSQL (melhor tentativa); visitante: mapa na sessão, descartado ao entrar (RF-12) |
| Mapa | `/mapa` lista as 101 fases em tutorial + 4 atos de 25, com estado dos três modos e melhor resultado |
| Catálogo | `main` lê o conteúdo do banco (`CatalogoFasesDoBanco` + `FaseRepositorio`); `V2` semeia tutorial e fase 1; cabeçalhos provisórios vêm de `FasesDemo` até a etapa 9 |
| Conta | `/conta` mostra modos concluídos de 303 e link para o mapa |
| Testes | **157** no total (131 anteriores + 26 novos), 20 classes, `BUILD SUCCESS` |
| Verificação local | smoke HTTP com o servidor e o banco reais; validação visual do VXT na sequência |

Dívidas assumidas: só tutorial e fase 1 têm conteúdo; as outras 99 fases aparecem como "em breve" até a etapa 9. As partidas em andamento continuam na sessão. Identidade visual e estatísticas ficam para a etapa 10; publicação e licença, para a etapa 11.

---

## 9. Decisões em aberto

1. **Publicação:** servidor caseiro, nuvem ou apenas local. (antes da etapa 11)
2. **Tela e identidade visual:** paleta, tipografia e clima visual de mistério/noir. (antes da etapa 10)
3. **Estatísticas do jogador:** quais métricas mostrar (sequência de vitórias, tentativas médias, estrelas). (antes da etapa 10)
4. **Licença do projeto:** o repositório é público e ainda não tem `LICENSE` próprio. (antes da etapa 11)

**Já resolvidas:** numeração das fases (0–100), pistas por fase (4), dicionário (lista do Termo, MIT, D11 em `docs/decisoes.md`, detalhes em `docs/dicionario.md`), avanço de fase (D16: os três modos; tutorial e fase 1 como exceções) e divisão em atos (tutorial + 4 × 25 no enum `Ato`; a etapa 9 revisa os cortes narrativos).
