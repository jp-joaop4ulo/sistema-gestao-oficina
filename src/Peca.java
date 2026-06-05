public class Peca {
    private int id;
    private String nome;
    private String categoria;
    private int quantidade;
    private double preco;
    private String fornecedor;

    // Construtor vazio Obrigatório para o Javalin converter JSON em Objeto.
    public Peca() {}

    // Construtor Completo (Usado quando puxamos dados do SQLite)
    public Peca(int id, String nome, String categoria, int quantidade, double preco, String fornecedor) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.preco = preco;
        this.fornecedor = fornecedor;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public String getFornecedor() { return fornecedor; }
    public void setFornecedor(String fornecedor) { this.fornecedor = fornecedor; }
}