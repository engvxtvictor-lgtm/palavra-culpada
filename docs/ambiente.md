# Ambiente de desenvolvimento

Registro do que está instalado, em que versão, como verificar e o que ficou pendente.
Serve para (a) reproduzir o setup em outra máquina e (b) não perder tempo descobrindo de novo.

**Última verificação:** 2026-12-07 em Windows 11 (x64)

---

## 1. Versões instaladas

| Ferramenta | Versão | Onde está | Verificação |
|---|---|---|---|
| JDK | Eclipse Adoptium **21.0.12** (LTS) | `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot` | `java -version` e `javac -version` |
| Maven | **3.9.16** | `C:\Users\josev\AppData\Local\Programs\apache-maven-3.9.16` | `mvn -v` |
| Git | **2.55.0** | instalador oficial | `git --version` |
| VS Code | **1.149.0** + Java Pack | `E:\Dev.Vxt\Microsoft VS Code` | `code --version` |
| PostgreSQL | **18** (serviço local `postgresql-x64-18`) | `C:\Program Files\PostgreSQL\18` | `psql --version` e `Get-Service postgresql*` |

### Saída esperada do Maven

```
Apache Maven 3.9.16
Maven home: C:\Users\josev\AppData\Local\Programs\apache-maven-3.9.16
Java version: 21.0.12.1, vendor: Eclipse Adoptium
Default locale: pt_BR, platform encoding: UTF-8
```

O ponto que importa: `Java version: 21`. Se aparecer outra versão, o `mvn` está usando um JDK diferente do `JAVA_HOME`.

---

## 2. Variáveis de ambiente

| Variável | Escopo | Valor |
|---|---|---|
| `JAVA_HOME` | Usuário | `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot` |
| `MAVEN_HOME` | Usuário | `C:\Users\josev\AppData\Local\Programs\apache-maven-3.9.16` |
| `Path` | Usuário | inclui `%MAVEN_HOME%\bin` |

### Por que o Maven foi instalado à mão

O Apache Maven **não existe no repositório do winget** (o `winget install --id Apache.Maven` retorna "nenhum pacote encontrou os critérios"). A instalação oficial é:

1. baixar `apache-maven-3.9.16-bin.zip` de `https://dlcdn.apache.org/maven/maven-3/3.9.16/binaries/`;
2. conferir o SHA-512 publicado ao lado (`.sha512`);
3. extrair em `%LOCALAPPDATA%\Programs\`;
4. definir `MAVEN_HOME` e adicionar `%MAVEN_HOME%\bin` ao `Path` de usuário.

Sem administrador, sem instalador, e a versão fica isolada numa pasta previsível — atualizar é trocar a pasta e o `MAVEN_HOME`.

---

## 3. A pegadinha do PATH no Windows

O `Path` existe em **três camadas**: máquina (registro), usuário (registro) e processo (cópia em memória feita quando o processo nasceu).

Mudar o `Path` de usuário **não altera terminais já abertos** — nem abas novas no mesmo terminal. Para a janela atual enxergar a mudança sem fechar tudo:

```powershell
$env:Path = [Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [Environment]::GetEnvironmentVariable('Path','User')
```

Foi exatamente isso que fez o `mvn` "aparecer" depois da instalação.

Outro ponto do setup: o comando `java` do `PATH` resolve para o atalho da Oracle (`C:\Program Files\Common Files\Oracle\Java\javapath\java.exe`), enquanto o `JAVA_HOME` aponta para o Adoptium. Hoje os dois são 21, então é inofensivo. Se aparecer `Unsupported class file major version` ou comportamento estranho de `javac`, é o primeiro lugar a olhar.

---

## 4. Extensões do VS Code relevantes

Instaladas via Java Pack (`vscjava.vscode-java-pack`):

- `redhat.java` — Language Support for Java (autocomplete, navegação, formatação)
- `vscjava.vscode-java-debug` — debugger
- `vscjava.vscode-java-test` — runner de JUnit
- `vscjava.vscode-maven` — integração com o Maven
- `vscjava.vscode-java-dependency` — visão de dependências

Verificar com:

```powershell
code --list-extensions | Select-String -Pattern "java|maven"
```

---

## 5. Repositório

- Local: `E:\Dev.Vxt\palavra-culpada`
- Remoto: `https://github.com/engvxtvictor-lgtm/palavra-culpada`
- Branch principal: `main`
- Git configurado com `init.defaultBranch = main`

---

## 6. Pendências do ambiente

| Item | Quando entra | Por quê |
|---|---|---|
| PostgreSQL | **feito na etapa 6** | Serviço local na 5432; role e bancos criados conforme `docs/banco.md` |
| GitHub CLI (`gh`) | etapa 0, se necessário | Atalho para criar repo, issues e PRs; opcional |
| Navegador controlável pela IA (`browse`) | feito | Usado para conferir docs e testar telas a partir da etapa 4 |

---

## 7. Reproduzindo em outra máquina

```powershell
# 1. JDK 21
winget install --id EclipseAdoptium.Temurin.21.JDK -e

# 2. Maven (não existe no winget): baixar o zip oficial e conferir o SHA-512
#    https://dlcdn.apache.org/maven/maven-3/<versao>/binaries/

# 3. Git
winget install --id Git.Git -e

# 4. VS Code
winget install --id Microsoft.VisualStudioCode -e
code --install-extension vscjava.vscode-java-pack

# 5. PostgreSQL 18
winget install --id PostgreSQL.PostgreSQL.18 -e
# depois criar a role e os bancos: docs/banco.md

# 6. Conferir
java -version
mvn -v
git --version
psql --version
```
