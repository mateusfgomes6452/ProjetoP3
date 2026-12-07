package entidades;

import jakarta.persistence.*;

@Entity
@Table(name = "multa")
public class Multa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //não deve ser modificada (final, não criar set)
	
	@Column(nullable = false)
    private Long idContrato;
    
	@Column(nullable = false)
	private String tipo; //não deve ser modificada (final, não criar set)
    
	@Column(nullable = false)
	private String descricao; //não deve ser modificada (final, não criar set)
    
	@Column(nullable = false)
	private double valor;
   
	@Column(nullable = false)
	private boolean paga;
    
	@Column(nullable = false)
	private String dataCriacao; //não deve ser modificada (final, não criar set)
    
    protected Multa() {}

    private Multa(Builder b) {
    	this.idContrato = b.idContrato;
    	this.tipo = b.tipo;
    	this.descricao = b.descricao;
    	this.valor = b.valor;
    	this.paga = false;
    	this.dataCriacao = b.dataCriacao;
    }
    
    public static Builder builder() {
    	return new Builder();
    }
    
    public static final class Builder{
    	private Long idContrato;
    	private String tipo;
    	private String descricao;
    	private double valor;
    	private String dataCriacao;
    	
    	private Builder() {}
    	
    	public Builder idContrato(Long idContrato) {
    		this.idContrato = idContrato;
    		return this;
    	}
    	
    	public Builder tipo(String tipo) {
    		this.tipo = tipo;
    		return this;
    	}
    	
    	public Builder descricao(String descricao) {
    		this.descricao = descricao;
    		return this;
    	}
    	
    	public Builder valor(double valor) {
            this.valor = valor;
            return this;
        }

        public Builder dataCriacao(String dataCriacao) {
            this.dataCriacao = dataCriacao;
            return this;
        }
        
        public Multa build() {
            if (idContrato == null) {
                throw new IllegalStateException("O contrato da multa é obrigatório.");
            }
            obrigatorio(tipo, "tipo");
            obrigatorio(descricao, "descrição");
            obrigatorio(dataCriacao, "data de criação");
            return new Multa(this);
        }
        private static void obrigatorio(String valor, String campo) {
            if (valor == null || valor.isBlank()) {
                throw new IllegalStateException("O campo " + campo + " do item é obrigatório.");
            }
        }
}
    
    
    /*
    public Multa(Long idContrato, String tipo, String descricao, double valor, String dataCriacao) {
    	this.idContrato = idContrato;
        this.tipo = tipo;
        this.descricao = descricao;
        this.valor = valor;
        this.paga = false;
        this.dataCriacao = dataCriacao;
    }
    */

    public Long getId() {
        return id;
    }

    public Long getIdContrato() {
        return idContrato;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public boolean isPaga() {
        return paga;
    }

    public String getDataCriacao() {
        return dataCriacao;
    }

    
    public void setValor(double valor) {
        this.valor = valor;
    }

    public void setPaga(boolean paga) {
        this.paga = paga;
    }

    public void pagar() {
        this.paga = true;
    }

}
