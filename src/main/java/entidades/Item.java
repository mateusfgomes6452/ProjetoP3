package entidades;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "itens")
public class Item {
	
	private static final String STATUS_DISPONIVEL = "DISPONIVEL";
	private static final String STATUS_ALUGADO = "ALUGADO";
	private static final String STATUS_MANUTENCAO = "MANUTENCAO";
	
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //não deve ser modificada (final, não criar set)
	@Column(nullable = false, unique = true)
	
    private String nome;
    private String descricao;
    private double taxaDiaria;
    private String estadoConservacao;
    private double valorReposicao;
    private String status;
    private boolean ativo;
    
    @ManyToOne
    @JoinColumn(name = "idCategoria")
    private Categoria categoria;
    
    @ManyToOne
    @JoinColumn(name = "idFornecedor")
    private Fornecedor fornecedor;
    
    @OneToMany (mappedBy = "item")
    private List<ContratoAluguel> contratos = new ArrayList<>();
    
    protected Item() {}

    public record Infos(String nome, String descricao, String estadoConservacao) {}
    public record ValoresItem(double taxaDiaria, double valorReposicao) {}
    
    public Item(Infos infos, ValoresItem valores, Categoria categoria, Fornecedor fornecedor) {
        this.nome = infos.nome();
        this.descricao = infos.descricao();
        this.taxaDiaria = valores.taxaDiaria();
        this.estadoConservacao = infos.estadoConservacao();
        this.valorReposicao = valores.valorReposicao();
        this.categoria = categoria;
        this.fornecedor = fornecedor;
        this.status = STATUS_DISPONIVEL;
        this.ativo = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getTaxaDiaria() {
        return taxaDiaria;
    }

    public void setTaxaDiaria(double taxaDiaria) {
        this.taxaDiaria = taxaDiaria;
    }

    public String getEstadoConservacao() {
        return estadoConservacao;
    }

    public void setEstadoConservacao(String estadoConservacao) {
        this.estadoConservacao = estadoConservacao;
    }

    public double getValorReposicao() {
        return valorReposicao;
    }

    public void setValorReposicao(double valorReposicao) {
        this.valorReposicao = valorReposicao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status.toUpperCase();
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void desativar() {
        this.ativo = false;
    }

    public boolean estaDisponivel() {
    	return ativo && status.equals(STATUS_DISPONIVEL);
    }

    public boolean estaAlugado() {
        return status.equals(STATUS_ALUGADO);
    }

    public boolean estaEmManutencao() {
        return status.equals(STATUS_MANUTENCAO);
    }

    public void alugar() {
        this.status = STATUS_ALUGADO;
    }

    public void devolver() {
        this.status = STATUS_DISPONIVEL;
    }

    public void enviarParaManutencao() {
        this.status = STATUS_MANUTENCAO;
    }
}
