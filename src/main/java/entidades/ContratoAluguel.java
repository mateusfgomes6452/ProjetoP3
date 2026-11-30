package entidades;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "contratosAluguel")
public class ContratoAluguel {

	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //não deve ser modificada (final)
	@Column(nullable = false, unique = true)
	
    private Cliente cliente; //não deve ser modificada (final, não criar set)
    private String dataRetirada; //não deve ser modificada (final, não criar set)
    private String dataDevolucaoPrevista;
    private String dataDevolucaoReal;
    private double valorTotal; //não deve ser modificada (final, não criar set)
    private String status;
    private boolean ativo;
    private double valorMulta;
    private boolean multaPaga;
    
    @ManyToOne
    @JoinColumn(name = "idItem")
    private Item item;
    
    protected ContratoAluguel() {}
    
    public record Datas(String dataRetirada, String dataDevolucaoPrevista) {}

    public ContratoAluguel(Cliente cliente, Item item, Datas datas, double valorTotal) {
        this.cliente = cliente;
        this.item = item;
        this.dataRetirada = datas.dataRetirada();
        this.dataDevolucaoPrevista = datas.dataDevolucaoPrevista();
        this.dataDevolucaoReal = "";
        this.valorTotal = valorTotal;
        this.status = "ATIVO";
        this.ativo = true;
        this.valorMulta = 0.0;
        this.multaPaga = true;
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Item getItem() {
        return item;
    }

    public String getDataRetirada() {
        return dataRetirada;
    }

    public String getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public void setDataDevolucaoPrevista(String dataDevolucaoPrevista) {
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }
    public String getDataDevolucaoReal(){
        return dataDevolucaoReal;
    }
    public void setDataDevolucaoReal(String dataDevolucaoReal){
        this.dataDevolucaoReal = dataDevolucaoReal;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status){
        this.status = status;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public double getValorMulta() {
        return valorMulta;
    }

    public void setValorMulta(double valorMulta) {
        this.valorMulta = valorMulta;
    }
    public boolean isMultaPaga() {
    return multaPaga;
    }

    public void setMultaPaga(boolean multaPaga) {
        this.multaPaga = multaPaga;
    }

     public boolean estaAtivo() {
        return status.equals("ATIVO");
    }

    public boolean estaFinalizado() {
        return status.equals("FINALIZADO");
    }

    public boolean estaCancelado() {
        return status.equals("CANCELADO");
    }

    public boolean possuiMulta() {
    return valorMulta > 0;
    }
    
    public void finalizarContrato() {
        this.status = "FINALIZADO";
        this.ativo = false;
    }
    public void cancelarContrato() {
        this.ativo = false;
        this.status = "CANCELADO";
    }

}
