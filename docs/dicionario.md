# Dicionário de palavras

O jogo aceita como chute apenas palavras de 5 letras que existam no arquivo [`src/main/resources/palavras.txt`](../src/main/resources/palavras.txt).

## Origem

| Item | Valor |
|---|---|
| Repositório | [`Gpossas/Termo`](https://github.com/Gpossas/Termo) |
| Arquivo original | `br-utf8.txt-5-letras.txt` |
| Commit usado | `77c7f35ceb015b06787981764d6d61c72de4fb99` |
| Licença | MIT (texto no fim deste documento) |
| Linhas no original | 5.953 |
| Palavras após o filtro | **5.374** |
| Tamanho do arquivo gerado | 37.618 bytes |
| SHA-256 do arquivo gerado | `0bc5640aa8f80856342fc648fac236f19ce7494fc1158b1e681d531735d2fa53` |

A lista é a mesma usada por um clone do Termo; é vocabulário de jogo, não um dicionário completo da língua.

## Filtro aplicado

O arquivo original tem palavras acentuadas e algumas formas que se repetem depois de normalizadas. O filtro:

1. remove espaços das pontas;
2. aplica `NFD` e remove as marcas combinantes (acentos e cedilha);
3. converte para maiúsculas;
4. mantém apenas linhas que casam com `^[A-Z]{5}$`;
5. remove duplicatas e ordena.

Resultado: uma palavra por linha, sem acento, em maiúsculas. O `Dicionario` valida isso de novo ao carregar, então uma edição manual errada no arquivo derruba os testes.

### Como reproduzir

```powershell
$resp = Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/Gpossas/Termo/main/br-utf8.txt-5-letras.txt'
$texto = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
$set = New-Object 'System.Collections.Generic.SortedSet[string]'
foreach ($l in ($texto -split "`r?`n")) {
    $d = $l.Trim().Normalize([System.Text.NormalizationForm]::FormD)
    $n = ([regex]::Replace($d, '\p{M}+', '')).Trim().ToUpperInvariant()
    if ($n -match '^[A-Z]{5}$') { [void]$set.Add($n) }
}
[System.IO.File]::WriteAllLines('src/main/resources/palavras.txt', $set,
    (New-Object System.Text.UTF8Encoding($false)))
```

## Limitações conhecidas

- **Não é exaustivo.** Formas como `ATOA` (de "à toa"), nomes próprios e gírias podem faltar. As 404 palavras-resposta da etapa 9 precisam ser um subconjunto deste arquivo; o teste da etapa 9 falha se alguma resposta não estiver aqui.
- **Aceita formas raras.** Conjugações e palavras pouco usadas entram como chute válido. É o comportamento do Termo: aceitar o chute, mas a resposta ser sempre uma palavra comum.
- **Sem acento no arquivo.** A exibição da resposta acentuada vem do conteúdo das fases, não deste arquivo.

## Licença da lista

A lista derivada mantém a licença do projeto de origem:

```
MIT License

Copyright (c) 2022 Guilherme D. Possas

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
