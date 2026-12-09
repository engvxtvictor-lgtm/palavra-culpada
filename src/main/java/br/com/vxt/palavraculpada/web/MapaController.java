package br.com.vxt.palavraculpada.web;

import br.com.vxt.palavraculpada.jogo.Ato;
import br.com.vxt.palavraculpada.jogo.CatalogoFases;
import br.com.vxt.palavraculpada.jogo.FaseResumo;
import br.com.vxt.palavraculpada.jogo.MapaAto;
import br.com.vxt.palavraculpada.jogo.MapaFase;
import br.com.vxt.palavraculpada.jogo.MapaModo;
import br.com.vxt.palavraculpada.jogo.Modo;
import br.com.vxt.palavraculpada.jogo.RegraDesbloqueio;
import br.com.vxt.palavraculpada.jogo.StatusModo;
import br.com.vxt.palavraculpada.servico.ProgressoJogador;
import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapa das 101 fases.
 *
 * <p>Mostra todas as fases, inclusive as que ainda não foram liberadas: número,
 * título, ato e o estado de cada modo. O estado é calculado no servidor a cada
 * requisição (RF-10), a partir do progresso de quem está olhando.</p>
 */
public final class MapaController {

    private final CatalogoFases catalogo;
    private final Progressos progressos;

    public MapaController(CatalogoFases catalogo, Progressos progressos) {
        this.catalogo = catalogo;
        this.progressos = progressos;
    }

    public void registrar(RoutesConfig rotas) {
        rotas.get("/mapa", this::mostrar);
    }

    private void mostrar(Context ctx) {
        ProgressoJogador progresso = progressos.de(ctx);

        Map<Ato, List<MapaFase>> porAto = new EnumMap<>(Ato.class);
        for (Ato ato : Ato.values()) {
            porAto.put(ato, new ArrayList<>());
        }

        for (FaseResumo resumo : catalogo.listar()) {
            List<MapaModo> modos = new ArrayList<>(Modo.values().length);
            for (Modo modo : Modo.values()) {
                StatusModo status = RegraDesbloqueio.status(resumo.numero(), modo, progresso);
                int tentativas = status == StatusModo.CONCLUIDO ? progresso.tentativas(resumo.numero(), modo) : 0;
                modos.add(new MapaModo(modo, status, tentativas));
            }
            porAto.get(Ato.de(resumo.ato())).add(new MapaFase(
                    resumo,
                    RegraDesbloqueio.faseLiberada(resumo.numero(), progresso),
                    catalogo.temConteudo(resumo.numero()),
                    modos));
        }

        List<MapaAto> atos = new ArrayList<>(porAto.size());
        porAto.forEach((ato, fases) -> atos.add(new MapaAto(ato, fases)));

        Map<String, Object> modelo = new HashMap<>();
        modelo.put("titulo", "Mapa do caso");
        modelo.put("atos", atos);
        modelo.put("vitorias", progresso.totalVitorias());
        modelo.put("totalVitorias", RegraDesbloqueio.TOTAL_MODOS);
        Paginas.render(ctx, "mapa", modelo);
    }
}
