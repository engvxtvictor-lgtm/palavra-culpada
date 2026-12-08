package br.com.vxt.palavraculpada.jogo;

import java.util.Locale;
import java.util.Optional;

/**
 * Modos de jogo. O modo define quantas pistas entram na partida e quantas
 * tentativas o jogador tem (RN-04 e RN-05).
 */
public enum Modo {

    FACIL("facil", "Fácil", "Clássico", 1, 6),
    MEDIO("medio", "Médio", "Dueto", 2, 7),
    DIFICIL("dificil", "Difícil", "Quarteto", 4, 9);

    private final String slug;
    private final String rotulo;
    private final String variante;
    private final int palavras;
    private final int tentativas;

    Modo(String slug, String rotulo, String variante, int palavras, int tentativas) {
        this.slug = slug;
        this.rotulo = rotulo;
        this.variante = variante;
        this.palavras = palavras;
        this.tentativas = tentativas;
    }

    /** Forma usada na URL: {@code facil}, {@code medio}, {@code dificil}. */
    public String getSlug() {
        return slug;
    }

    /** Nome exibido na tela. */
    public String getRotulo() {
        return rotulo;
    }

    /** Nome da variante: Clássico, Dueto ou Quarteto. */
    public String getVariante() {
        return variante;
    }

    /** Quantidade de palavras simultâneas. */
    public int getPalavras() {
        return palavras;
    }

    /** Limite de tentativas válidas. */
    public int getTentativas() {
        return tentativas;
    }

    /**
     * Converte o trecho da URL para o modo correspondente, ignorando caixa.
     *
     * @param slug valor vindo da rota
     * @return o modo, ou vazio se não existir
     */
    public static Optional<Modo> deSlug(String slug) {
        if (slug == null) {
            return Optional.empty();
        }
        String alvo = slug.trim().toLowerCase(Locale.ROOT);
        for (Modo modo : values()) {
            if (modo.slug.equals(alvo)) {
                return Optional.of(modo);
            }
        }
        return Optional.empty();
    }
}
