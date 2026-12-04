package org.nacionaltripas.model;

import jakarta.persistence.*;
import org.nacionaltripas.exception.NegocioException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_produto")
public abstract class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 255)
    private String descricao;

    @Column(nullable = false, length = 10)
    private String unidade;

    @Column(nullable = false)
    private int quantidadeEstoque;

    @Column(nullable = false)
    private int estoqueMinimo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    // N:1 (muitos produtos para uma categoria)
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    // N:N (um produto pode ter vários fornecedores e vice-versa)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "produto_fornecedor",
            joinColumns = @JoinColumn(name = "produto_id"),
            inverseJoinColumns = @JoinColumn(name = "fornecedor_id"))
    private Set<Fornecedor> fornecedores = new HashSet<>();

    // Polimorfismo: cada tipo de produto informa a sua situação de validade
    public abstract String getSituacaoValidade();

    public abstract String getTipoDescricao();

    public void entrada(int quantidade) {
        if (quantidade <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }
        this.quantidadeEstoque += quantidade;
    }

    public void saida(int quantidade) {
        if (quantidade <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }
        if (quantidade > quantidadeEstoque) {
            throw new NegocioException("Estoque insuficiente. Disponível: "
                    + quantidadeEstoque + " " + unidade + ".");
        }
        this.quantidadeEstoque -= quantidade;
    }

    public boolean isEstoqueBaixo() {
        return quantidadeEstoque < estoqueMinimo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Set<Fornecedor> getFornecedores() { return fornecedores; }
    public void setFornecedores(Set<Fornecedor> fornecedores) { this.fornecedores = fornecedores; }

    @Override
    public String toString() {
        return codigo + " - " + nome;
    }
}