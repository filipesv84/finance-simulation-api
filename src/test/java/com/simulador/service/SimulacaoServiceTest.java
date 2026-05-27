package com.simulador.service; // Localizado na pasta de teste de serviços

import com.simulador.domain.Simulacao;
import com.simulador.domain.SistemaAmortizacao;
import com.simulador.domain.TipoSimulacao;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

@QuarkusTest // Permite injetar o Service e usar o banco H2 embutido nos testes
public class SimulacaoServiceTest {

    @Inject // Injeta a regra de negócios para testarmos os métodos diretamente
    SimulacaoService service;

    @Test // TESTE DE UNIDADE 1: Verifica o cálculo matemático isolado do Price
    public void testCalcularEmprestimoPriceUnidade() {
        // Cenário de entrada para simular uma tabela PRICE
        Simulacao simulacao = new Simulacao();
        simulacao.setValorInicial(BigDecimal.valueOf(10000.00));
        simulacao.setTaxaJurosMensal(BigDecimal.valueOf(2.0));
        simulacao.setPrazoMeses(12);
        simulacao.setTipo(TipoSimulacao.EMPRESTIMO);
        simulacao.setSistemaAmortizacao(SistemaAmortizacao.PRICE);

        // Executa o método do serviço diretamente (sem passar por requisição web HTTP)
        Simulacao resultado = service.salvarEExecutar(simulacao);

        // Asserções (Validações): Garante que os cálculos internos bateram perfeitamente
        Assertions.assertNotNull(resultado.getId(), "O ID deveria ter sido gerado pelo banco");
        Assertions.assertEquals(12, resultado.getMemoriaCalculo().size(), "Deveria gerar exatamente 12 meses");

        // No Price de R$ 10.000 a 2% em 12x, o total de juros dá aproximadamente R$ 1.347,15
        Assertions.assertEquals(BigDecimal.valueOf(1347.15), resultado.getValorTotalJuros());
    }

    @Test // TESTE DE BORDA/ERRO: Garante que o Service barra valores inválidos lançando exceção
    public void testSalvarEExecutarDeveLancarExcecaoParaValorInvalido() {
        Simulacao simulacaoInvalida = new Simulacao();
        simulacaoInvalida.setValorInicial(BigDecimal.valueOf(-50.00)); // Valor negativo!

        // Valida se o Java lança o "IllegalArgumentException" ao receber o valor incorreto
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.salvarEExecutar(simulacaoInvalida);
        }, "Deveria ter lançado uma exceção de parâmetro inválido.");
    }
}