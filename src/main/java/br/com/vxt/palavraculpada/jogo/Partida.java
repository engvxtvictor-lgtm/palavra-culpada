package br.com.vxt.palavraculpada.jogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Uma partida em andamento: fase, modo, tabuleiros e tentativas usadas.
 *
 * <p>O estado fica no servidor. O template recebe os tabuleiros (pista e linhas
 * jogadas), mas nunca as respostas antes do fim. A revelação só é liberada por
 * {@link #getRevelacoes()} quando a partida terminou.</p>
 *
 * <p>A classe não conhece HTTP nem sessão: isso é papel do controller. As
 * tentativas são contadas em {@link #jogar(String, Dicionario)}, que valida o
 * chute antes de consumir uma tentativa (RF-06).</p>
 */
public final class Partida {

    private final Fase fase;
    private final Modo modo;
    private final List<Tabuleiro> tabuleiros;
    private int tentativasUsadas;

    private Partida(Fase fase, Modo modo) {
        this.fase = fase;
        this.modo = modo;
        List<Tabuleiro> lista = new ArrayList<>();
        for (Pista pista : fase.pistasDoModo(modo)) {
            lista.add(new Tabuleiro(pista.texto(), pista.resposta()));
        }
        this.tabuleiros = List.copyOf(lista);
    }

    /**
     * Começa uma partida do zero.
     *
     * @param fase fase jogada
     * @param modo modo jogado (define quantas pistas entram e o limite de tentativas)
     * @return partida pronta para receber chutes
     */
    public static Partida iniciar(Fase fase, Modo modo) {
        Objects.requireNonNull(fase, "fase não pode ser nula");
        Objects.requireNonNull(modo, "modo não pode ser nulo");
        return new Partida(fase, modo);
    }

    /**
     * Tenta um chute.
     *
     * <p>Chute inválido devolve {@link ResultadoChute.Invalido} e não altera o
     * estado. Chute válido é avaliado contra cada tabuleiro ainda não resolvido,
     * consome uma tentativa e pode revelar uma ou mais palavras.</p>
     *
     * @param chute      texto digitado pelo jogador
     * @param dicionario dicionário usado na validação
     * @return o resultado da tentativa
     * @throws IllegalStateException se a partida já terminou
     */
    public synchronized ResultadoChute jogar(String chute, Dicionario dicionario) {
        if (isTerminada()) {
            throw new IllegalStateException("partida já terminada");
        }

        Optional<ErroChute> erro = ValidadorChute.validar(chute, dicionario);
        if (erro.isPresent()) {
            return new ResultadoChute.Invalido(erro.get());
        }

        String normalizado = Normalizador.normalizar(chute);
        List<Pista> resolvidasAgora = new ArrayList<>();

        for (Tabuleiro tabuleiro : tabuleiros) {
            if (tabuleiro.isResolvida()) {
                continue;
            }
            tabuleiro.adicionar(new Linha(normalizado, Avaliador.avaliar(normalizado, tabuleiro.respostaOriginal())));
            if (tabuleiro.corresponde(normalizado)) {
                tabuleiro.resolver();
                resolvidasAgora.add(new Pista(tabuleiro.getPista(), tabuleiro.respostaOriginal()));
            }
        }

        tentativasUsadas++;
        return new ResultadoChute.Aceito(List.copyOf(resolvidasAgora), isVitoria(), isDerrota());
    }

    /** Fase jogada. */
    public Fase getFase() {
        return fase;
    }

    /** Modo jogado. */
    public Modo getModo() {
        return modo;
    }

    /** Tabuleiros das pistas do modo, na ordem. */
    public List<Tabuleiro> getTabuleiros() {
        return tabuleiros;
    }

    /** Tentativas válidas já usadas. */
    public int getTentativasUsadas() {
        return tentativasUsadas;
    }

    /** Limite de tentativas do modo. */
    public int getLimiteTentativas() {
        return modo.getTentativas();
    }

    /** Tentativas que ainda podem ser enviadas (nunca negativo). */
    public int getTentativasRestantes() {
        return Math.max(0, getLimiteTentativas() - tentativasUsadas);
    }

    /** {@code true} quando todos os tabuleiros foram descobertos. */
    public boolean isVitoria() {
        for (Tabuleiro tabuleiro : tabuleiros) {
            if (!tabuleiro.isResolvida()) {
                return false;
            }
        }
        return true;
    }

    /** {@code true} quando as tentativas acabaram com pelo menos uma palavra pendente. */
    public boolean isDerrota() {
        return !isVitoria() && tentativasUsadas >= getLimiteTentativas();
    }

    /** {@code true} quando não aceita mais chutes. */
    public boolean isTerminada() {
        return isVitoria() || isDerrota();
    }

    /**
     * Respostas para a tela de resultado.
     *
     * <p>Devolve lista vazia enquanto a partida está em andamento: é a trava
     * que impede a resposta de vazar no HTML antes do fim.</p>
     */
    public List<Revelacao> getRevelacoes() {
        if (!isTerminada()) {
            return List.of();
        }
        List<Revelacao> revelacoes = new ArrayList<>(tabuleiros.size());
        for (Tabuleiro tabuleiro : tabuleiros) {
            revelacoes.add(new Revelacao(tabuleiro.getPista(), tabuleiro.respostaOriginal()));
        }
        return List.copyOf(revelacoes);
    }

    /** Chave usada para guardar a partida na sessão: fase e modo. */
    public String getChave() {
        return chave(fase.numero(), modo);
    }

    /** Monta a chave de sessão para uma fase e um modo. */
    public static String chave(int numeroFase, Modo modo) {
        return numeroFase + ":" + modo.getSlug();
    }
}
