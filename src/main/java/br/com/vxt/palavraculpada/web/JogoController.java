package br.com.vxt.palavraculpada.web;

import br.com.vxt.palavraculpada.jogo.Dicionario;
import br.com.vxt.palavraculpada.jogo.Fase;
import br.com.vxt.palavraculpada.jogo.FasesDemo;
import br.com.vxt.palavraculpada.jogo.Modo;
import br.com.vxt.palavraculpada.jogo.Partida;
import br.com.vxt.palavraculpada.jogo.Pista;
import br.com.vxt.palavraculpada.jogo.ResultadoChute;
import br.com.vxt.palavraculpada.jogo.Tabuleiro;
import io.javalin.config.RoutesConfig;
import io.javalin.http.ConflictResponse;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Rotas do jogo: abrir uma fase e enviar um chute.
 *
 * <p>O estado das partidas fica na sessão do servidor, em um mapa por
 * fase+modo. O navegador só recebe o que já foi jogado. Sem banco e sem login,
 * reiniciar o servidor perde as partidas em andamento — isso é esperado até as
 * etapas 6 e 7.</p>
 */
public final class JogoController {

    private static final String PARTIDAS = "partidas";
    private static final String AVISO = "aviso";
    private static final String AVISO_ERRO = "avisoErro";

    private final Dicionario dicionario;

    public JogoController(Dicionario dicionario) {
        this.dicionario = dicionario;
    }

    /** Registra as rotas do jogo. */
    public void registrar(RoutesConfig rotas) {
        rotas.get("/fase/{numero}/{modo}", this::mostrarFase);
        rotas.post("/partida/chute", this::enviarChute);
    }

    private void mostrarFase(Context ctx) {
        int numero = numeroDaRota(ctx);
        Fase fase = FasesDemo.buscar(numero)
                .orElseThrow(() -> new NotFoundResponse("fase " + numero + " não existe"));
        Modo modo = modoDaRota(ctx);
        boolean nova = "1".equals(ctx.queryParam("nova"));

        Map<String, Partida> partidas = partidasDaSessao(ctx);
        String chave = Partida.chave(numero, modo);
        Partida partida = partidas.get(chave);
        if (partida == null || nova) {
            partida = Partida.iniciar(fase, modo);
            partidas.put(chave, partida);
        }

        String aviso = ctx.consumeSessionAttribute(AVISO);
        Boolean avisoErro = ctx.consumeSessionAttribute(AVISO_ERRO);

        Map<String, Object> modelo = new HashMap<>();
        modelo.put("numero", fase.numero());
        modelo.put("titulo", fase.titulo());
        modelo.put("narrativa", fase.narrativa());
        modelo.put("modo", modo);
        modelo.put("tabuleiros", partida.getTabuleiros());
        modelo.put("totalPalavras", partida.getTabuleiros().size());
        modelo.put("resolvidas", resolvidas(partida));
        modelo.put("variosTabuleiros", partida.getTabuleiros().size() > 1);
        modelo.put("tentativasUsadas", partida.getTentativasUsadas());
        modelo.put("tentativasRestantes", partida.getTentativasRestantes());
        modelo.put("limiteTentativas", partida.getLimiteTentativas());
        modelo.put("terminada", partida.isTerminada());
        modelo.put("vitoria", partida.isVitoria());
        modelo.put("revelacoes", partida.getRevelacoes());
        modelo.put("aviso", aviso);
        modelo.put("avisoErro", Boolean.TRUE.equals(avisoErro));
        modelo.put("novaPartidaUrl", "/fase/" + numero + "/" + modo.getSlug() + "?nova=1");

        Paginas.render(ctx, "fase", modelo);
    }

    private void enviarChute(Context ctx) {
        int numero = inteiroDoFormulario(ctx, "fase");
        Modo modo = Modo.deSlug(ctx.formParam("modo"))
                .orElseThrow(() -> new NotFoundResponse("modo inválido"));

        Map<String, Partida> partidas = partidasDaSessao(ctx);
        Partida partida = partidas.get(Partida.chave(numero, modo));
        if (partida == null) {
            throw new NotFoundResponse("partida não encontrada");
        }
        if (partida.isTerminada()) {
            throw new ConflictResponse("partida já terminada");
        }

        ResultadoChute resultado = partida.jogar(ctx.formParam("palavra"), dicionario);

        if (resultado instanceof ResultadoChute.Invalido invalido) {
            ctx.sessionAttribute(AVISO, invalido.motivo().mensagem());
            ctx.sessionAttribute(AVISO_ERRO, true);
        } else if (resultado instanceof ResultadoChute.Aceito aceito) {
            if (aceito.vitoria()) {
                ctx.sessionAttribute(AVISO, "Caso encerrado!");
                ctx.sessionAttribute(AVISO_ERRO, false);
            } else if (aceito.derrota()) {
                ctx.sessionAttribute(AVISO, "Tentativas esgotadas. As palavras estão reveladas abaixo.");
                ctx.sessionAttribute(AVISO_ERRO, true);
            } else if (!aceito.resolvidasAgora().isEmpty()) {
                String palavras = aceito.resolvidasAgora().stream()
                        .map(Pista::resposta)
                        .collect(Collectors.joining(", "));
                ctx.sessionAttribute(AVISO, "Acertou: " + palavras + ".");
                ctx.sessionAttribute(AVISO_ERRO, false);
            }
        }

        ctx.redirect("/fase/" + numero + "/" + modo.getSlug(), HttpStatus.SEE_OTHER);
    }

    /** Quantos tabuleiros já foram descobertos nesta partida. */
    private static long resolvidas(Partida partida) {
        return partida.getTabuleiros().stream().filter(Tabuleiro::isResolvida).count();
    }

    private int numeroDaRota(Context ctx) {
        String valor = ctx.pathParam("numero");
        try {
            int numero = Integer.parseInt(valor);
            if (numero < 0) {
                throw new NumberFormatException("negativo");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new NotFoundResponse("fase inválida: " + valor);
        }
    }

    private Modo modoDaRota(Context ctx) {
        String valor = ctx.pathParam("modo");
        return Modo.deSlug(valor)
                .orElseThrow(() -> new NotFoundResponse("modo inválido: " + valor));
    }

    private int inteiroDoFormulario(Context ctx, String campo) {
        String valor = ctx.formParam(campo);
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new NotFoundResponse("campo " + campo + " inválido");
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Partida> partidasDaSessao(Context ctx) {
        Map<String, Partida> partidas = ctx.sessionAttribute(PARTIDAS);
        if (partidas == null) {
            partidas = new HashMap<>();
            ctx.sessionAttribute(PARTIDAS, partidas);
        }
        return partidas;
    }
}
