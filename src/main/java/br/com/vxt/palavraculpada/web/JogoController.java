package br.com.vxt.palavraculpada.web;

import br.com.vxt.palavraculpada.jogo.CatalogoFases;
import br.com.vxt.palavraculpada.jogo.ConsultaProgresso;
import br.com.vxt.palavraculpada.jogo.Dicionario;
import br.com.vxt.palavraculpada.jogo.Fase;
import br.com.vxt.palavraculpada.jogo.Modo;
import br.com.vxt.palavraculpada.jogo.Partida;
import br.com.vxt.palavraculpada.jogo.Pista;
import br.com.vxt.palavraculpada.jogo.RegraDesbloqueio;
import br.com.vxt.palavraculpada.jogo.ResultadoChute;
import br.com.vxt.palavraculpada.jogo.Tabuleiro;
import br.com.vxt.palavraculpada.servico.ProgressoJogador;
import io.javalin.config.RoutesConfig;
import io.javalin.http.ConflictResponse;
import io.javalin.http.Context;
import io.javalin.http.ForbiddenResponse;
import io.javalin.http.HttpStatus;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Rotas do jogo: mapa de uma fase, envio de chute e bloqueio por desbloqueio.
 *
 * <p>O estado das partidas fica na sessão do servidor, em um mapa por
 * fase+modo. O navegador só recebe o que já foi jogado. A liberação de fases e
 * modos é calculada no servidor a cada requisição (D16): a fase 0 nasce com os
 * três modos, a fase 1 está sempre aberta e a fase seguinte exige os três modos
 * da anterior.</p>
 */
public final class JogoController {

    private static final String PARTIDAS = "partidas";
    private static final String AVISO = "aviso";
    private static final String AVISO_ERRO = "avisoErro";

    private final Dicionario dicionario;
    private final CatalogoFases catalogo;
    private final Progressos progressos;

    public JogoController(Dicionario dicionario, CatalogoFases catalogo, Progressos progressos) {
        this.dicionario = dicionario;
        this.catalogo = catalogo;
        this.progressos = progressos;
    }

    /** Registra as rotas do jogo. */
    public void registrar(RoutesConfig rotas) {
        rotas.get("/fase/{numero}/{modo}", this::mostrarFase);
        rotas.post("/partida/chute", this::enviarChute);
    }

    private void mostrarFase(Context ctx) {
        int numero = numeroDaRota(ctx);
        Modo modo = modoDaRota(ctx);
        Fase fase = catalogo.buscar(numero)
                .orElseThrow(() -> new NotFoundResponse("fase " + numero + " não existe"));

        ProgressoJogador progresso = progressos.de(ctx);
        if (!RegraDesbloqueio.podeJogar(numero, modo, progresso)) {
            mostrarBloqueio(ctx, fase, modo, progresso);
            return;
        }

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
        modelo.put("proximoModo", proximoModo(partida, numero, modo, progresso));
        modelo.put("proximaFase", proximaFase(partida, numero, modo, progresso));
        modelo.put("faseCompleta", RegraDesbloqueio.concluiuTodos(numero, progresso));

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

        ProgressoJogador progresso = progressos.de(ctx);
        if (!RegraDesbloqueio.podeJogar(numero, modo, progresso)) {
            throw new ForbiddenResponse("este modo ainda está bloqueado");
        }

        ResultadoChute resultado = partida.jogar(ctx.formParam("palavra"), dicionario);

        if (resultado instanceof ResultadoChute.Invalido invalido) {
            ctx.sessionAttribute(AVISO, invalido.motivo().mensagem());
            ctx.sessionAttribute(AVISO_ERRO, true);
        } else if (resultado instanceof ResultadoChute.Aceito aceito) {
            if (aceito.vitoria()) {
                progresso.registrarVitoria(numero, modo, partida.getTentativasUsadas());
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

    /** Página 403 com o motivo do bloqueio e o caminho para destravar. */
    private void mostrarBloqueio(Context ctx, Fase fase, Modo modo, ConsultaProgresso progresso) {
        ctx.status(403);

        Map<String, Object> modelo = new HashMap<>();
        modelo.put("titulo", "Fase bloqueada");
        modelo.put("faseNumero", fase.numero());
        modelo.put("faseTitulo", fase.titulo());

        if (!RegraDesbloqueio.faseLiberada(fase.numero(), progresso)) {
            modelo.put("bloqueioTitulo", "A fase " + fase.numero() + " ainda está bloqueada");
            modelo.put("bloqueioTexto", "Para abrir esta fase, vença os três modos da fase "
                    + (fase.numero() - 1) + ".");
            modelo.put("linkTexto", "Ver o mapa de fases");
            modelo.put("linkUrl", "/mapa");
        } else {
            Modo anterior = RegraDesbloqueio.modoAnterior(modo);
            modelo.put("bloqueioTitulo", "O modo " + modo.getRotulo() + " ainda está bloqueado");
            modelo.put("bloqueioTexto", "Nesta fase, o " + modo.getRotulo()
                    + " abre depois de você vencer o " + anterior.getRotulo() + ".");
            modelo.put("linkTexto", "Jogar o " + anterior.getRotulo());
            modelo.put("linkUrl", "/fase/" + fase.numero() + "/" + anterior.getSlug());
        }

        Paginas.render(ctx, "bloqueada", modelo);
    }

    /** Próximo modo da mesma fase, quando a vitória acabou de liberá-lo. */
    private Modo proximoModo(Partida partida, int numero, Modo modo, ConsultaProgresso progresso) {
        if (!partida.isVitoria() || modo == Modo.DIFICIL) {
            return null;
        }
        Modo proximo = Modo.values()[modo.ordinal() + 1];
        return RegraDesbloqueio.podeJogar(numero, proximo, progresso) ? proximo : null;
    }

    /** Próxima fase, quando os três modos desta foram vencidos e há conteúdo. */
    private int proximaFase(Partida partida, int numero, Modo modo, ConsultaProgresso progresso) {
        if (!partida.isVitoria() || modo != Modo.DIFICIL || numero >= RegraDesbloqueio.ULTIMA_FASE) {
            return 0;
        }
        int proxima = numero + 1;
        if (RegraDesbloqueio.faseLiberada(proxima, progresso) && catalogo.temConteudo(proxima)) {
            return proxima;
        }
        return 0;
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
