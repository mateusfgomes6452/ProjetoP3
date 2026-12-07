package entidades;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Multa")
class MultaTest {

    private Multa multa;

    @BeforeEach
    void setUp() {
        multa = Multa.builder()
                .idContrato(10L).tipo("ATRASO").descricao("Devolução em atraso")
                .valor(45.0).dataCriacao("2026-01-15")
                .build();
    }

    @Test
    @DisplayName("deve nascer como não paga")
    void deveNascerNaoPaga() {
        assertFalse(multa.isPaga());
    }

    @Test
    @DisplayName("pagar deve marcar a multa como paga")
    void pagarDeveMarcarComoPaga() {
        multa.pagar();
        assertTrue(multa.isPaga());
    }

    @Test
    @DisplayName("deve manter os dados informados na criação")
    void deveManterDadosDeConstrucao() {
        assertEquals(10L, multa.getIdContrato());
        assertEquals("ATRASO", multa.getTipo());
        assertEquals("Devolução em atraso", multa.getDescricao());
        assertEquals(45.0, multa.getValor(), 0.0001);
        assertEquals("2026-01-15", multa.getDataCriacao());
    }

    @Test
    @DisplayName("deve nascer sem ID antes da persistência")
    void deveNascerSemId() {
        assertNull(multa.getId());
    }
    
    @Test
    @DisplayName("Builder: sem contrato, o build() recusa")
    void builderExigeContrato() {
        Multa.Builder semContrato = Multa.builder()
                .tipo("ATRASO")
                .descricao("Devolução em atraso")
                .valor(45.0)
                .dataCriacao("2026-01-15");

        assertThrows(IllegalStateException.class, semContrato::build);
    }
}