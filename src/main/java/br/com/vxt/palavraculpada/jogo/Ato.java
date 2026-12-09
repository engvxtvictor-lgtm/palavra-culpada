package br.com.vxt.palavraculpada.jogo;

/**
 * Divisão da história em atos.
 *
 * <p>A fase 0 é o tutorial; as fases 1–100 se dividem em quatro atos de 25
 * (D1). O mapa usa o ato para agrupar as fases e dar um respiro narrativo entre
 * os blocos.</p>
 */
public enum Ato {

    TUTORIAL(0, "Tutorial", "O caderno de campo",
            "Antes do caso, o caderno de Nara ensina as cores e a regra das letras repetidas."),
    A_CARTA(1, "Ato I", "A carta",
            "Tereza Ferraz traz sete cartas datilografadas. A primeira viagem a Corvo Alto."),
    AS_TESTEMUNHAS(2, "Ato II", "As testemunhas",
            "As testemunhas falam em círculos: o locutor, a viúva, o prefeito, a escrivã, o médico."),
    O_ARQUIVO_MORTO(3, "Ato III", "O arquivo morto",
            "O carbono do inquérito, o livro-caixa e o que o açude esconde."),
    A_PALAVRA(4, "Ato IV", "A palavra",
            "O cerco se fecha. A palavra escondida desde a fase 1 volta à mesa.");

    private final int numero;
    private final String rotulo;
    private final String titulo;
    private final String resumo;

    Ato(int numero, String rotulo, String titulo, String resumo) {
        this.numero = numero;
        this.rotulo = rotulo;
        this.titulo = titulo;
        this.resumo = resumo;
    }

    /** Número do ato (0 = tutorial, 1–4 = história). */
    public int getNumero() {
        return numero;
    }

    /** Rótulo curto: "Ato I", "Tutorial". */
    public String getRotulo() {
        return rotulo;
    }

    /** Título narrativo do ato. */
    public String getTitulo() {
        return titulo;
    }

    /** Resumo do que acontece no ato, exibido no mapa. */
    public String getResumo() {
        return resumo;
    }

    /** Ato correspondente ao número (0 a 4). */
    public static Ato de(int numero) {
        for (Ato ato : values()) {
            if (ato.numero == numero) {
                return ato;
            }
        }
        throw new IllegalArgumentException("ato inválido: " + numero);
    }
}
