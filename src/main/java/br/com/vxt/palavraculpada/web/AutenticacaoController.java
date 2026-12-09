package br.com.vxt.palavraculpada.web;

import br.com.vxt.palavraculpada.dados.Usuario;
import br.com.vxt.palavraculpada.jogo.RegraDesbloqueio;
import br.com.vxt.palavraculpada.servico.CadastroInvalidoException;
import br.com.vxt.palavraculpada.servico.ProgressoJogador;
import br.com.vxt.palavraculpada.servico.UsuarioServico;
import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Rotas de cadastro, login, logout e conta.
 *
 * <p>As páginas de formulário recebem o token CSRF pelo {@link Paginas}; todo
 * POST passa pelo filtro global de CSRF antes de chegar aqui. O login troca o
 * id da sessão e volta para o destino que o jogador tentou abrir.</p>
 */
public final class AutenticacaoController {

    private final UsuarioServico usuarios;
    private final Progressos progressos;

    public AutenticacaoController(UsuarioServico usuarios, Progressos progressos) {
        this.usuarios = usuarios;
        this.progressos = progressos;
    }

    public void registrar(RoutesConfig rotas) {
        rotas.get("/login", this::mostrarLogin);
        rotas.post("/login", this::entrar);
        rotas.get("/cadastro", this::mostrarCadastro);
        rotas.post("/cadastro", this::cadastrar);
        rotas.post("/logout", this::sair);
        rotas.get("/conta", this::mostrarConta);
    }

    private void mostrarLogin(Context ctx) {
        if (SessaoUsuario.estaLogado(ctx)) {
            ctx.redirect("/", HttpStatus.SEE_OTHER);
            return;
        }
        Map<String, Object> modelo = new HashMap<>();
        modelo.put("titulo", "Entrar");
        modelo.put("nomeUsuario", "");
        Paginas.render(ctx, "login", modelo);
    }

    private void entrar(Context ctx) {
        String nome = ctx.formParam("nomeUsuario");
        Optional<Usuario> usuario = usuarios.autenticar(nome, ctx.formParam("senha"));

        if (usuario.isEmpty()) {
            ctx.status(401);
            Map<String, Object> modelo = new HashMap<>();
            modelo.put("titulo", "Entrar");
            modelo.put("nomeUsuario", nome == null ? "" : nome);
            modelo.put("erro", "Usuário ou senha inválidos.");
            Paginas.render(ctx, "login", modelo);
            return;
        }

        SessaoUsuario.entrar(ctx, usuario.get());
        ctx.redirect(SessaoUsuario.consumirDestino(ctx), HttpStatus.SEE_OTHER);
    }

    private void mostrarCadastro(Context ctx) {
        if (SessaoUsuario.estaLogado(ctx)) {
            ctx.redirect("/", HttpStatus.SEE_OTHER);
            return;
        }
        Map<String, Object> modelo = new HashMap<>();
        modelo.put("titulo", "Criar conta");
        modelo.put("nomeUsuario", "");
        Paginas.render(ctx, "cadastro", modelo);
    }

    private void cadastrar(Context ctx) {
        String nome = ctx.formParam("nomeUsuario");
        String senha = ctx.formParam("senha");

        try {
            Usuario criado = usuarios.cadastrar(nome, senha, ctx.formParam("confirmacao"));
            SessaoUsuario.entrar(ctx, criado);
            ctx.redirect(SessaoUsuario.consumirDestino(ctx), HttpStatus.SEE_OTHER);
        } catch (CadastroInvalidoException e) {
            ctx.status(422);
            Map<String, Object> modelo = new HashMap<>();
            modelo.put("titulo", "Criar conta");
            modelo.put("nomeUsuario", nome == null ? "" : nome);
            modelo.put("erros", e.erros());
            Paginas.render(ctx, "cadastro", modelo);
        }
    }

    private void sair(Context ctx) {
        SessaoUsuario.sair(ctx);
        ctx.redirect("/login", HttpStatus.SEE_OTHER);
    }

    private void mostrarConta(Context ctx) {
        if (!SessaoUsuario.exigirLogin(ctx)) {
            return;
        }
        ProgressoJogador progresso = progressos.de(ctx);
        Map<String, Object> modelo = new HashMap<>();
        modelo.put("titulo", "Minha conta");
        modelo.put("nomeUsuario", SessaoUsuario.nome(ctx));
        modelo.put("vitorias", progresso.totalVitorias());
        modelo.put("totalVitorias", RegraDesbloqueio.TOTAL_MODOS);
        Paginas.render(ctx, "conta", modelo);
    }
}
