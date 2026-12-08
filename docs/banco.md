# Banco de dados

O jogo usa PostgreSQL desde a etapa 6. O Flyway cria e evolui o esquema; o app só precisa saber como conectar. Nenhuma senha real fica no repositório: os valores padrão abaixo são de desenvolvimento e valem para a máquina local.

## Criar a role e os bancos (uma vez)

Rode como superusuário (`postgres`) no psql ou no pgAdmin:

```sql
CREATE ROLE palavra_culpada LOGIN PASSWORD 'palavra_culpada_dev';

CREATE DATABASE palavra_culpada
    OWNER palavra_culpada ENCODING 'UTF8' TEMPLATE template0;

CREATE DATABASE palavra_culpada_teste
    OWNER palavra_culpada ENCODING 'UTF8' TEMPLATE template0;
```

No PowerShell, com o psql do PostgreSQL 18:

```powershell
$psql = 'C:\Program Files\PostgreSQL\18\bin\psql.exe'
& $psql -U postgres -h localhost -p 5432 -d postgres `
    -c "CREATE ROLE palavra_culpada LOGIN PASSWORD 'palavra_culpada_dev';"
& $psql -U postgres -h localhost -p 5432 -d postgres `
    -c "CREATE DATABASE palavra_culpada OWNER palavra_culpada ENCODING 'UTF8' TEMPLATE template0;"
& $psql -U postgres -h localhost -p 5432 -d postgres `
    -c "CREATE DATABASE palavra_culpada_teste OWNER palavra_culpada ENCODING 'UTF8' TEMPLATE template0;"
```

O `postgres` pede a senha do superusuário; a role do app (`palavra_culpada`) não tem poder de criar banco nem de mexer no esquema fora das migrations.

## Variáveis de ambiente

| Variável | Padrão | Para que serve |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/palavra_culpada` | banco de desenvolvimento |
| `DB_USUARIO` | `palavra_culpada` | role do app |
| `DB_SENHA` | `palavra_culpada_dev` | senha da role |
| `DB_TESTE_URL` | `jdbc:postgresql://localhost:5432/palavra_culpada_teste` | banco dos testes de repositório |
| `DB_TESTE_USUARIO` | `palavra_culpada` | role usada nos testes |
| `DB_TESTE_SENHA` | `palavra_culpada_dev` | senha usada nos testes |

Em produção, defina as três primeiras com valores próprios — os padrões são só para desenvolvimento.

## Migrations

Os arquivos ficam em `src/main/resources/db/migration`, com nome `V<n>__descricao.sql`. Regras:

- uma migration aplicada **não é editada**; qualquer correção vira `V2`, `V3`, ...;
- o Flyway roda sozinho no `main` antes de o servidor subir;
- a migration V1 cria `usuarios`, `fases`, `pistas` e `progresso`;
- `BancoTest.migrationEIdempotente` garante que rodar de novo não aplica nada.

O histórico fica em `flyway_schema_history`, no mesmo banco.

### Esquema da V1

| Tabela | O que guarda |
|---|---|
| `usuarios` | login em minúsculas, hash BCrypt da senha e data do cadastro |
| `fases` | número (0–100), ato (1–4; nulo na fase 0), título e narrativa |
| `pistas` | quatro por fase, com ordem, texto e a resposta de 5 letras |
| `progresso` | uma linha por usuário + fase + modo, com tentativas e data da primeira vitória |

As regras do jogo também estão no banco, como `CHECK`s: número de fase entre 0 e 100, ato coerente com o número, quatro pistas por fase, resposta única dentro da fase e modos `FACIL`, `MEDIO`, `DIFICIL`.

## Testes

Os testes de repositório usam `palavra_culpada_teste` de verdade, com `TRUNCATE` antes de cada teste. Se o banco não estiver acessível, essas classes são **puladas** e o resto do `mvn test` continua passando — assim o projeto não quebra em máquina sem PostgreSQL.

```powershell
mvn test
# Tests run: 108, ... BUILD SUCCESS
```

## Inspecionar à mão

```powershell
$env:PGPASSWORD = 'palavra_culpada_dev'
$psql = 'C:\Program Files\PostgreSQL\18\bin\psql.exe'
& $psql -U palavra_culpada -h localhost -p 5432 -d palavra_culpada -c '\dt'
& $psql -U palavra_culpada -h localhost -p 5432 -d palavra_culpada `
    -c "select version, description, success from flyway_schema_history;"
```

## Problemas comuns

| Sintoma | Causa provável | Saída |
|---|---|---|
| `Connection refused` ao subir | serviço do PostgreSQL parado | iniciar o serviço `postgresql-x64-18` |
| `password authentication failed` | `DB_SENHA` diferente da senha da role | conferir as variáveis ou recriar a role |
| `database "palavra_culpada" does not exist` | bancos não criados | rodar o SQL acima |
| testes de `dados` pulados | banco de teste inacessível | criar `palavra_culpada_teste` e conferir `DB_TESTE_*` |
| `Flyway ... checksum mismatch` | uma migration já aplicada foi editada | desfazer a edição e criar uma `V` nova |
