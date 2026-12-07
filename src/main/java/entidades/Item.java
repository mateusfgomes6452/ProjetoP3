package entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "item")
public class Item {
	
	private static final String STATUS_DISPONIVEL = "DISPONIVEL";
	private static final String STATUS_ALUGADO = "ALUGADO";
	private static final String STATUS_MANUTENCAO = "MANUTENCAO";
	
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //não deve ser modificada (final, não criar set)
	
	@Column(nullable = false)
    private String nome;
	
	@Column(nullable = false)
    private String descricao;
	
	@Column(nullable = false)
    private double taxaDiaria;
	
	@Column(nullable = false)
    private String estadoConservacao;
	
	@Column(nullable = false)
    private double valorReposicao;
	
	@Column(nullable = false)
    private String status;
	
    private boolean ativo;
    
    @ManyToOne
    @JoinColumn(name = "idCategoria")
    private Categoria categoria;
    
    @ManyToOne
    @JoinColumn(name = "idFornecedor")
    private Fornecedor fornecedor;
    
    protected Item() {}
    
    private Item(Builder b) {
    	this.nome = b.nome;
    	this.descricao = b.descricao;
    	this.estadoConservacao = b.estadoConservacao;
    	this.taxaDiaria = b.taxaDiaria;
        this.valorReposicao = b.valorReposicao;
        this.categoria = b.categoria;
        this.fornecedor = b.fornecedor;
        this.status = STATUS_DISPONIVEL;
        this.ativo = true;
    }
    
    public static Builder builder() {
    	return new Builder();
    }
    
    public static final class Builder {
        private String nome;
        private String descricao;
        private String estadoConservacao;
        private double taxaDiaria;
        private double valorReposicao;
        private Categoria categoria;
        private Fornecedor fornecedor;

        private Builder() {}

        public Builder nome(String nome) {
            this.nome = nome;
            return this;          // devolve o proprio Builder para encadear as chamadas
        }
        
        public Builder descricao(String descricao) {
            this.descricao = descricao;
            return this;          
        }
        
        public Builder estadoConservacao(String estadoConservacao) {
            this.estadoConservacao = estadoConservacao;
            return this;
        }
        
        public Builder taxaDiaria(double taxaDiaria) {
            this.taxaDiaria = taxaDiaria;
            return this;
        }
        
        public Builder valorReposicao(double valorReposicao) {
        	this.valorReposicao = valorReposicao;
        	return this;
        }
        
        public Builder categoria(Categoria categoria) {
        	this.categoria = categoria;
        	return this;
        }
        
        public Builder fornecedor(Fornecedor fornecedor) {
        	this.fornecedor = fornecedor;
        	return this;
        }
        
        public Item build() {
            obrigatorio(nome, "nome");
            obrigatorio(descricao, "descrição");
            obrigatorio(estadoConservacao, "estado de conservação");
            return new Item(this);
        }
        
        private static void obrigatorio(String valor, String campo) {
            if (valor == null || valor.isBlank()) {
                throw new IllegalStateException("O campo " + campo + " do item é obrigatório.");
            }
        }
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
