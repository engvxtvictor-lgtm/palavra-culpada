package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.CatalogoFases;
import br.com.vxt.palavraculpada.jogo.Fase;
import br.com.vxt.palavraculpada.jogo.FaseResumo;

import java.util.List;
import java.util.Optional;

/**
 * Catálogo de produção: o conteúdo vem do PostgreSQL e os cabeçalhos do mapa
 * ainda vêm do catálogo provisório.
 *
 * <p>A etapa 9 carrega as 101 fases no banco e aposenta {@code FasesDemo}; até
 * lá, o mapa precisa das 101 linhas e a partida só abre fases com conteúdo
 * gravado (tutorial e fase 1).</p>
 */
public final class CatalogoFasesDoBanco implements CatalogoFases {

    private final FaseRepositorio repositorio;
    private final CatalogoFases cabecalhos;

    public CatalogoFasesDoBanco(FaseRepositorio repositorio, CatalogoFases cabecalhos) {
        this.repositorio = repositorio;
        this.cabecalhos = cabecalhos;
    }

    @Override
    public Optional<Fase> buscar(int numero) {
        return repositorio.buscarPorNumero(numero);
    }

    @Override
    public List<FaseResumo> listar() {
        return cabecalhos.listar();
    }
}
