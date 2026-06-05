import io.javalin.Javalin;

public class Main {
    public static void main(String[] args) {
        Database.inicializarBanco();
        StockService servico = new StockService();

        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
        }).start(7070);

        System.out.println("[Javalin] Servidor online em http://localhost:63342/Sistema%20De%20Gestao%20de%20Oficina/index.html?_ijt=kafeht77se20d9k9t3bu8pord3&_ij_reload=RELOAD_ON_SAVE");

        app.get("/api/pecas", ctx -> {
            try {
                ctx.json(servico.listar());
            } catch (Exception e) {
                ctx.status(500).result("Erro interno ao listar peças.");
            }
        });

        app.get("/api/resumo", ctx -> {
            try {
                ctx.json(servico.obterResumo());
            } catch (Exception e) {
                ctx.status(500).result("Erro interno ao obter resumo.");
            }
        });

        app.delete("/api/pecas/{id}", ctx -> {
            try {
                int id = Integer.parseInt(ctx.pathParam("id"));
                boolean sucesso = servico.eliminar(id);
                if (sucesso) {
                    ctx.status(200).result("Peça eliminada com sucesso.");
                } else {
                    ctx.status(404).result("Peça não encontrada com o ID #" + id);
                }
            } catch (NumberFormatException e) {
                ctx.status(400).result("ID inválido — tem de ser um número.");
            }
        });

        app.post("/api/pecas", ctx -> {
            try {
                Peca p = ctx.bodyAsClass(Peca.class);
                boolean sucesso = servico.inserir(
                        p.getNome(), p.getCategoria(),
                        p.getQuantidade(), p.getPreco(), p.getFornecedor()
                );
                if (sucesso) {
                    ctx.status(201).result("Peça criada com sucesso.");
                } else {
                    // Cobre: dados inválidos, preço zero, e duplicado
                    ctx.status(400).result("Dados inválidos ou peça já existe no sistema.");
                }
            } catch (Exception e) {
                ctx.status(400).result("Pedido mal formatado.");
            }
        });

        app.put("/api/pecas/{id}", ctx -> {
            try {
                int id = Integer.parseInt(ctx.pathParam("id"));
                Peca p = ctx.bodyAsClass(Peca.class);
                boolean sucesso = servico.editar(
                        id, p.getNome(), p.getCategoria(),
                        p.getQuantidade(), p.getPreco(), p.getFornecedor()
                );
                if (sucesso) {
                    ctx.status(200).result("Peça atualizada com sucesso.");
                } else {
                    // Cobre: ID não existe, dados inválidos, preço zero, e duplicado
                    ctx.status(400).result("Dados inválidos, peça não encontrada ou já existe uma peça igual.");
                }
            } catch (NumberFormatException e) {
                ctx.status(400).result("ID inválido — tem de ser um número.");
            } catch (Exception e) {
                ctx.status(400).result("Pedido mal formatado.");
            }
        });
    }
}