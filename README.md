# Palavra Culpada

Jogo web de palavras no estilo Termo, com uma história de mistério para investigar fase por fase.

**Status:** etapa 8 (mapa de fases e desbloqueio) entregue, com 157 testes verdes. Cadastro e login com BCrypt, CSRF, mapa das 101 fases, progresso persistido e a regra "três modos para abrir a fase seguinte" estão no ar. O conteúdo completo das 100 fases entra na etapa 9.

## O jogo

O jogador avança por 101 fases (0 = tutorial, 1–100 = história). Cada fase é uma página do dossiê de uma detetive: um trecho de narrativa e quatro pistas, cada uma apontando para uma palavra de cinco letras.

| Modo | Variante | Palavras simultâneas | Tentativas | Pistas usadas |
|------|----------|----------------------|------------|----------------|
| Fácil | Clássico | 1 | 6 | 1 |
| Médio | Dueto | 2 | 7 | 1 e 2 |
| Difícil | Quarteto | 4 | 9 | 1 a 4 |

Os modos desbloqueiam em sequência dentro de cada fase: Fácil → Médio → Difícil. A fase seguinte só abre depois de o jogador vencer os três modos da atual (D16). Exceções: a fase 0 (tutorial) já nasce com os três modos liberados e não é pré-requisito da fase 1; a fase 1 está sempre aberta.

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
- PostgreSQL + Flyway (migrations)
- BCrypt (`at.favre.lib:bcrypt`) para as senhas
- JUnit 5
- VS Code

## Requisitos para rodar

| Ferramenta | Versão usada |
|---|---|
| JDK | 21 (Eclipse Adoptium) |
| Maven | 3.9.16 |
| PostgreSQL | 18 (role e bancos em [`docs/banco.md`](docs/banco.md)) |

Detalhes de instalação, variáveis de ambiente e as pegadinhas do PATH no Windows: [`docs/ambiente.md`](docs/ambiente.md).

## Banco de dados

O app espera um PostgreSQL local com a role `palavra_culpada` e os bancos `palavra_culpada` e `palavra_culpada_teste`. O SQL de criação, as variáveis (`DB_URL`, `DB_USUARIO`, `DB_SENHA`, `DB_TESTE_*`) e o esquema estão em [`docs/banco.md`](docs/banco.md).

As migrations rodam sozinhas no `mvn exec:java`: o Flyway aplica o que faltar antes de o servidor abrir a porta. Os valores padrão são de desenvolvimento; em outro ambiente, configure as variáveis.

## Como rodar

```powershell
# testes
mvn test

# servidor em http://localhost:7070
mvn exec:java
```

A porta padrão é 7070. Para usar outra: `$env:PORT = 8080; mvn exec:java`.

Com o servidor no ar, abra:

- `http://localhost:7070/` — página inicial com os links do mapa e do tutorial;
- `http://localhost:7070/mapa` — mapa das 101 fases, com o estado dos três modos;
- `http://localhost:7070/cadastro` — criar conta;
- `http://localhost:7070/login` — entrar;
- `http://localhost:7070/conta` — área do jogador logado, com os modos concluídos;
- `http://localhost:7070/fase/0/facil` — tutorial (os três modos já estão liberados);
- `http://localhost:7070/fase/1/facil` — fase 1 de demonstração no Clássico;
- `http://localhost:7070/fase/1/medio` — bloqueada até vencer o Fácil (403 com explicação).

Só o tutorial e a fase 1 têm conteúdo até a etapa 9; as outras fases aparecem no mapa como "em breve". Dá para jogar como visitante, mas o progresso do visitante fica só na sessão. Com conta, cada vitória é gravada no PostgreSQL por fase e modo, com o melhor número de tentativas, e sobrevive a logout e reinício. As partidas em andamento ficam na memória do servidor: reiniciar (ou sair da conta) perde o que estava em andamento.

### Rotas

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/` | página inicial |
| `GET` | `/mapa` | mapa das 101 fases com o estado dos modos |
| `GET` | `/cadastro` | formulário de criação de conta |
| `POST` | `/cadastro` | valida, grava o hash BCrypt e autentica (303; erros → 422) |
| `GET` | `/login` | formulário de entrada |
| `POST` | `/login` | confere a senha, renova a sessão e volta ao destino (303; inválido → 401) |
| `POST` | `/logout` | invalida a sessão e volta para `/login` (GET não existe) |
| `GET` | `/conta` | área do jogador logado; sem sessão, redireciona para `/login` |
| `GET` | `/fase/{numero}/{modo}` | abre ou retoma a partida (`modo`: `facil`, `medio`, `dificil`); `?nova=1` recomeça; modo bloqueado → 403 |
| `POST` | `/partida/chute` | valida e avalia o chute, consome a tentativa e redireciona (303) |

Todo `POST` exige o campo oculto `_csrf` com o token da sessão; sem ele (ou com token de outra sessão) a resposta é **403**. A resposta nunca vai para o navegador antes do fim da partida: o servidor guarda a `Partida` na sessão e só revela as palavras quando o jogo termina.

### Estrutura

```
src/main/java/br/com/vxt/palavraculpada/App.java   ponto de entrada, pool do banco e configuração do Javalin
src/main/java/br/com/vxt/palavraculpada/jogo/      regras do jogo (sem web, sem banco)
src/main/java/br/com/vxt/palavraculpada/web/       rotas, sessão, CSRF e renderização
src/main/java/br/com/vxt/palavraculpada/servico/   cadastro, login e hash BCrypt
src/main/java/br/com/vxt/palavraculpada/dados/     pool HikariCP, migrations e repositórios
src/main/resources/palavras.txt                     dicionário de 5.374 palavras aceitas
src/main/resources/db/migration/V1__tabelas_iniciais.sql  esquema inicial
src/main/resources/db/migration/V2__conteudo_inicial.sql  tutorial e fase 1 no banco
src/main/resources/templates/inicio.html           página inicial (Thymeleaf)
src/main/resources/templates/mapa.html             mapa das 101 fases
src/main/resources/templates/fase.html             tela da fase e tabuleiro
src/main/resources/templates/bloqueada.html        explicação de fase/modo bloqueado
src/main/resources/templates/login.html            formulário de entrada
src/main/resources/templates/cadastro.html         formulário de criação de conta
src/main/resources/templates/conta.html            área do jogador logado
src/main/resources/public/css/estilo.css           estilos servidos em /css/
src/test/java/br/com/vxt/palavraculpada/           testes de integração, domínio, serviço e banco
```

## Documentação

| Arquivo | Conteúdo |
|---|---|
| [`CONTEXTO.md`](CONTEXTO.md) | escopo, decisões, regras do jogo, arquitetura, roadmap e estado atual |
| [`docs/requisitos.md`](docs/requisitos.md) | requisitos funcionais e não funcionais, critérios de aceite e rastreabilidade |
| [`docs/dicionario.md`](docs/dicionario.md) | origem, filtro, limitações e licença da lista de palavras |
| [`docs/historia.md`](docs/historia.md) | bíblia da história — atenção: contém spoilers da trama inteira |
| [`docs/ambiente.md`](docs/ambiente.md) | versões instaladas, configuração e reprodução do setup |
| [`docs/banco.md`](docs/banco.md) | criação da role e dos bancos, variáveis, migrations, esquema e problemas comuns |
| [`docs/decisoes.md`](docs/decisoes.md) | registro de decisões com motivo e consequência |

## Autor

José Victor (VXT) — estudante de Engenharia de Software
