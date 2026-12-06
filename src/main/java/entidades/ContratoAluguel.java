
package entidades;

import jakarta.persistence.*;

@Entity
@Table(name = "contratoAluguel")
public class ContratoAluguel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idCliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idItem", nullable = false)
    private Item item;

    @Column(nullable = false)
    private String dataRetirada;
    
    @Column(nullable = false)
    private String dataDevolucaoPrevista;
    
    @Column(nullable = false)
    private String dataDevolucaoReal;
    
    @Column(nullable = false)
    private double valorTotal;
    
    @Column(nullable = false)
    private String status;
    
    private boolean ativo;
    
    @Column(nullable = false)
    private double valorMulta;
    
    @Column(nullable = false)
    private boolean multaPaga;

    protected ContratoAluguel() {}

    public record Datas(
        String dataRetirada,
        String dataDevolucaoPrevista
    ) {}

    public ContratoAluguel(
            Cliente cliente,
            Item item,
            Datas datas,
            double valorTotal) {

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

    public String getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }

    public void setDataDevolucaoReal(String dataDevolucaoReal) {
        this.dataDevolucaoReal = dataDevolucaoReal;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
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