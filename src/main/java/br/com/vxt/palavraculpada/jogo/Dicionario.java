package br.com.vxt.palavraculpada.jogo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Conjunto de palavras aceitas como chute.
 *
 * <p>As palavras são guardadas na forma normalizada (maiúsculas, sem acento) e
 * ordenadas. O arquivo fica em {@code src/main/resources/palavras.txt}, uma
 * palavra por linha.</p>
 *
 * <p>O carregamento valida o arquivo: linha com tamanho diferente de
 * {@value #TAMANHO_PALAVRA} letras ou com caractere não alfabético derruba a
 * aplicação com {@link IllegalArgumentException}. É melhor falhar ao subir do
 * que aceitar chute inválido em produção.</p>
 */
public final class Dicionario {

    /** Tamanho fixo das palavras do jogo (RN-01). */
    public static final int TAMANHO_PALAVRA = 5;

    private static final String RECURSO = "/palavras.txt";

    private final Set<String> palavras;

    private Dicionario(Set<String> palavras) {
        this.palavras = Collections.unmodifiableSet(palavras);
    }

    /**
     * Carrega o dicionário embutido no classpath.
     *
     * @return dicionário pronto para consulta
     * @throws IllegalStateException  se o recurso não existir
     * @throws UncheckedIOException   se o arquivo não puder ser lido
     * @throws IllegalArgumentException se alguma linha for inválida
     */
    public static Dicionario doClasspath() {
        try (InputStream entrada = Dicionario.class.getResourceAsStream(RECURSO)) {
            if (entrada == null) {
                throw new IllegalStateException("recurso " + RECURSO + " não encontrado no classpath");
            }
            try (BufferedReader leitor = new BufferedReader(
                    new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
                return deLinhas(leitor.lines().toList());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("falha ao ler " + RECURSO, e);
        }
    }

    /**
     * Monta um dicionário a partir de linhas soltas. Usado pelo carregamento do
     * classpath e pelos testes; também serve para validar listas de conteúdo.
     *
     * <p>Linhas em branco são ignoradas. Duplicatas na forma normalizada são
     * reduzidas a uma. A primeira linha inválida interrompe a leitura.</p>
     *
     * @param linhas conteúdo do arquivo
     * @return dicionário pronto para consulta
     * @throws IllegalArgumentException se a lista for nula, estiver vazia depois
     *         do filtro ou tiver linha inválida
     */
    public static Dicionario deLinhas(List<String> linhas) {
        if (linhas == null) {
            throw new IllegalArgumentException("lista de linhas não pode ser nula");
        }

        Set<String> conjunto = new TreeSet<>();
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            int numero = i + 1;
            if (linha == null) {
                throw new IllegalArgumentException("linha " + numero + ": valor nulo");
            }

            String normalizada = Normalizador.normalizar(linha);
            if (normalizada.isEmpty()) {
                continue;
            }
            if (normalizada.length() != TAMANHO_PALAVRA) {
                throw new IllegalArgumentException("linha " + numero + ": \"" + linha
                        + "\" não tem " + TAMANHO_PALAVRA + " letras depois de normalizada");
            }
            for (int j = 0; j < normalizada.length(); j++) {
                if (!Character.isLetter(normalizada.charAt(j))) {
                    throw new IllegalArgumentException("linha " + numero + ": \"" + linha
                            + "\" contém caractere não alfabético");
                }
            }
            conjunto.add(normalizada);
        }

        if (conjunto.isEmpty()) {
            throw new IllegalArgumentException("dicionário vazio");
        }
        return new Dicionario(conjunto);
    }

    /**
     * Diz se a palavra é aceita como chute.
     *
     * <p>A comparação normaliza a entrada, então {@code "amigo"},
     * {@code "AMIGO"} e {@code " Amigo "} são a mesma palavra. Nulo ou texto em
     * branco devolvem {@code false}.</p>
     *
     * @param palavra palavra digitada
     * @return {@code true} se estiver no dicionário
     */
    public boolean contem(String palavra) {
        if (palavra == null || palavra.isBlank()) {
            return false;
        }
        return palavras.contains(Normalizador.normalizar(palavra));
    }

    /**
     * Visão somente leitura das palavras carregadas, em ordem alfabética.
     */
    public Set<String> palavras() {
        return palavras;
    }

    /** Quantidade de palavras aceitas. */
    public int tamanho() {
        return palavras.size();
    }
}
