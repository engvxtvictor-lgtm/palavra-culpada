package br.com.vxt.palavraculpada.jogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Catálogo provisório de fases usado antes da etapa 9.
 *
 * <p>Traz o tutorial (fase 0), a fase 1 da bíblia da história e os cabeçalhos
 * das 101 fases para o mapa. Na etapa 9 o conteúdo completo (narrativa e pistas)
 * passa a vir do PostgreSQL e esta classe sai. Lembrando: cenário e conteúdo
 * contêm spoilers — ver {@code docs/historia.md}.</p>
 */
public final class FasesDemo implements CatalogoFases {

    private static final FasesDemo INSTANCIA = new FasesDemo();

    private static final Fase FASE_0 = new Fase(
            0,
            "Caderno de campo",
            "O caderno de Nara abre numa página rabiscada: toda evidência tem cinco letras, "
                    + "e toda palavra esconde uma intenção. Antes de encarar Corvo Alto, ela revisa "
                    + "as cores e a regra das letras repetidas — verde é posição certa, amarelo é "
                    + "letra presente fora de lugar, cinza é ausência.",
            List.of(
                    new Pista("A cor da letra que está no lugar certo e encerra a dúvida.", "VERDE"),
                    new Pista("O que a letra amarela fez: existe na palavra, mas em outra posição.", "TROCA"),
                    new Pista("A cor da letra que não pertence à palavra.", "CINZA"),
                    new Pista("O que a mesma letra forma quando aparece duas vezes e precisa ser contada duas vezes.", "DUPLA")
            )
    );

    private static final Fase FASE_1 = new Fase(
            1,
            "A cliente",
            "Sete da manhã. Uma mulher de casaco molhado espera na recepção com um envelope "
                    + "amarelado nas mãos. Ela não diz o nome; diz apenas que o caso tem vinte anos.",
            List.of(
                    new Pista("Chegou sem remetente, com selo de vinte anos e uma palavra datilografada.", "CARTA"),
                    new Pista("O que mantém uma cidade pequena calada por duas décadas.", "PAVOR"),
                    new Pista("Lugar onde a água não devolve o que recebe.", "AÇUDE"),
                    new Pista("O que Damião pagou sem ter feito nada.", "PREÇO")
            )
    );

    private static final Map<Integer, Fase> FASES = Map.of(
            FASE_0.numero(), FASE_0,
            FASE_1.numero(), FASE_1
    );

    /** Blocos de cinco fases da bíblia, usados como títulos provisórios. */
    private static final List<Bloco> BLOCOS = List.of(
            new Bloco(1, "A cliente"),
            new Bloco(6, "Corvo Alto"),
            new Bloco(11, "O bolso do morto"),
            new Bloco(16, "Damião"),
            new Bloco(21, "A primeira testemunha"),
            new Bloco(26, "O locutor"),
            new Bloco(31, "A viúva"),
            new Bloco(36, "O prefeito"),
            new Bloco(41, "A escrivã"),
            new Bloco(46, "O médico"),
            new Bloco(51, "O carbono"),
            new Bloco(56, "A lista"),
            new Bloco(61, "O açude"),
            new Bloco(66, "A confissão"),
            new Bloco(71, "O nome riscado"),
            new Bloco(76, "O cerco"),
            new Bloco(81, "A mão"),
            new Bloco(86, "Os álibis"),
            new Bloco(91, "A palavra"),
            new Bloco(96, "A sentença")
    );

    private static final List<FaseResumo> RESUMOS = montarResumos();

    private FasesDemo() {
        // use instancia()
    }

    /** Instância compartilhada do catálogo provisório. */
    public static FasesDemo instancia() {
        return INSTANCIA;
    }

    @Override
    public Optional<Fase> buscar(int numero) {
        return Optional.ofNullable(FASES.get(numero));
    }

    @Override
    public List<FaseResumo> listar() {
        return RESUMOS;
    }

    private static List<FaseResumo> montarResumos() {
        List<FaseResumo> resumos = new ArrayList<>(RegraDesbloqueio.TOTAL_FASES);
        resumos.add(new FaseResumo(0, "Caderno de campo", 0));

        for (Bloco bloco : BLOCOS) {
            int ato = (bloco.inicio() - 1) / 25 + 1;
            for (int posicao = 0; posicao < 5; posicao++) {
                int numero = bloco.inicio() + posicao;
                String titulo = posicao == 0
                        ? bloco.titulo()
                        : bloco.titulo() + " — " + (posicao + 1) + "/5";
                resumos.add(new FaseResumo(numero, titulo, ato));
            }
        }
        return List.copyOf(resumos);
    }

    private record Bloco(int inicio, String titulo) {
    }
}
