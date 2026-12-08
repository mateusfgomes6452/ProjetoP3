package business.cruds;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entidades.Multa;
import support.FakeMultaRepositorio;
import support.IdsDeTeste;

@DisplayName("GerenciamentoMultas")
class GerenciamentoMultasTest {

    private FakeMultaRepositorio repositorio;
    private GerenciamentoMultas gerenciamentoMultas;

    @BeforeEach
    void setUp() {
        repositorio = new FakeMultaRepositorio();
        gerenciamentoMultas = new GerenciamentoMultas(repositorio);
    }

    private Multa novaMulta(Long idContrato, double valor) {
        return Multa.builder()
                .idContrato(idContrato)
                .tipo("ATRASO")
                .descricao("Devolução em atraso")
                .valor(valor)
                .dataCriacao("2026-01-15")
                .build();
    }

    @Test
    @DisplayName("registrarMulta deve registrar uma multa nova")
    void deveRegistrarMultaNova() {
        Multa multa = novaMulta(10L, 50.0);
        assertNull(multa.getId());
        assertTrue(gerenciamentoMultas.registrarMulta(multa));
        assertNotNull(multa.getId());
        assertEquals(1, gerenciamentoMultas.listarMultas().size());
    }

    @Test
    @DisplayName("registrarMulta deve rejeitar ID duplicado")
    void deveRejeitarMultaComIdDuplicado() {
        Multa primeira = novaMulta(10L, 50.0);
        gerenciamentoMultas.registrarMulta(primeira);
        Multa segunda = novaMulta(20L, 30.0);
        IdsDeTeste.atribuir(segunda, primeira.getId());
        assertFalse(gerenciamentoMultas.registrarMulta(segunda));
        assertEquals(1, gerenciamentoMultas.listarMultas().size());
    }

    @Test
    @DisplayName("buscarMulta deve retornar a multa quando existir")
    void deveEncontrarMultaExistente() {
        Multa multa = novaMulta(10L, 50.0);
        gerenciamentoMultas.registrarMulta(multa);
        assertSame(multa, gerenciamentoMultas.buscarMulta(multa.getId()));
    }

    @Test
    @DisplayName("buscarMulta deve retornar null quando não existir")
    void deveRetornarNullAoBuscarMultaInexistente() {
        assertNull(gerenciamentoMultas.buscarMulta(999L));
    }

    @Test
    @DisplayName("listarMultasPorContrato deve retornar somente multas do contrato informado")
    void deveFiltrarMultasPorContrato() {
        Multa primeira = novaMulta(1000L, 50.0);
        Multa segunda = novaMulta(1000L, 30.0);
        assertTrue(gerenciamentoMultas.registrarMulta(primeira));
        assertTrue(gerenciamentoMultas.registrarMulta(segunda));
        assertTrue(gerenciamentoMultas.registrarMulta(novaMulta(2000L, 40.0)));
        List<Multa> resultado = gerenciamentoMultas.listarMultasPorContrato(Long.valueOf("1000"));
        assertEquals(List.of(primeira, segunda), resultado);
        assertNotEquals(primeira.getId(), segunda.getId());
    }

    @Test
    @DisplayName("listarMultasPendentes deve retornar somente multas ainda não pagas")
    void deveListarSomenteMultasNaoPagas() {
        Multa primeira = novaMulta(10L, 50.0);
        Multa segunda = novaMulta(11L, 30.0);
        gerenciamentoMultas.registrarMulta(primeira);
        gerenciamentoMultas.registrarMulta(segunda);
        gerenciamentoMultas.quitarMulta(primeira.getId());
        assertEquals(List.of(segunda), gerenciamentoMultas.listarMultasPendentes());
    }

    @Test
    @DisplayName("quitarMulta deve retornar false quando a multa não existe")
    void deveRetornarFalseAoQuitarMultaInexistente() {
        assertFalse(gerenciamentoMultas.quitarMulta(999L));
    }

    @Test
    @DisplayName("quitarMulta deve marcar a multa como paga e persistir a alteração")
    void deveQuitarMultaPendente() {
        Multa multa = novaMulta(10L, 50.0);
        gerenciamentoMultas.registrarMulta(multa);
        assertTrue(gerenciamentoMultas.quitarMulta(multa.getId()));
        assertTrue(gerenciamentoMultas.buscarMulta(multa.getId()).isPaga());
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("quitarMulta deve retornar false quando a multa já está paga")
    void deveRetornarFalseQuandoMultaJaPaga() {
        Multa multa = novaMulta(10L, 50.0);
        gerenciamentoMultas.registrarMulta(multa);
        gerenciamentoMultas.quitarMulta(multa.getId());
        assertFalse(gerenciamentoMultas.quitarMulta(multa.getId()));
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("a sequência simulada deve avançar após um ID explícito")
    void deveIncrementarAPartirDoMaiorId() {
        Multa primeira = novaMulta(10L, 50.0);
        IdsDeTeste.atribuir(primeira, 1000L);
        assertTrue(gerenciamentoMultas.registrarMulta(primeira));
        Multa segunda = novaMulta(10L, 30.0);
        assertTrue(gerenciamentoMultas.registrarMulta(segunda));
        assertEquals(1001L, segunda.getId());
        assertSame(primeira, gerenciamentoMultas.buscarMulta(Long.valueOf("1000")));
    }
}