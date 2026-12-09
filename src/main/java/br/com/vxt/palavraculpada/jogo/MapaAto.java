package br.com.vxt.palavraculpada.jogo;

import java.util.List;

/**
 * Um ato do mapa com as fases que pertencem a ele.
 *
 * @param ato   ato da história (tutorial ou 1–4)
 * @param fases fases do ato, em ordem crescente de número
 */
public record MapaAto(Ato ato, List<MapaFase> fases) {

    public MapaAto {
        if (ato == null) {
            throw new IllegalArgumentException("ato não pode ser nulo");
        }
        if (fases == null) {
            throw new IllegalArgumentException("fases não podem ser nulas");
        }
        fases = List.copyOf(fases);
    }
}
