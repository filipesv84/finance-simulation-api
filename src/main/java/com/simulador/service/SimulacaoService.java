package com.simulador.service; // Informa que esta classe está na pasta 'service' (onde ficam as regras do negócio)

// Importações dos pacotes de dados do próprio projeto (as entidades e o repositório)
import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.domain.SistemaAmortizacao;
import com.simulador.domain.TipoSimulacao;
import com.simulador.repository.SimulacaoRepository;

// Importações das ferramentas do Quarkus e Jakarta para controlar componentes e transações
import jakarta.enterprise.context.ApplicationScoped; // Mantém essa classe ativa na memória para uso geral do app
import jakarta.inject.Inject; // Faz a "injeção de dependência" (conecta o repositório automaticamente)
import jakarta.transaction.Transactional; // Controla o banco: se qualquer cálculo der erro, cancela o salvamento

// Importações matemáticas do Java para lidar com números e dinheiro de forma segura
import java.math.BigDecimal; // Tipo de número exato para finanças (evita sumiço de centavos)
import java.math.RoundingMode; // Define o arredondamento comercial padrão (ex: aproxima para cima ou para baixo)
import java.util.ArrayList; // Cria listas dinâmicas expansíveis na memória

@ApplicationScoped // Avisa ao Quarkus que esta classe é um serviço que serve a aplicação inteira
public class SimulacaoService {

    @Inject // O Quarkus localiza e gerencia a inicialização do repositório abaixo sozinho
    SimulacaoRepository repository; // Nosso canal direto para ler e salvar coisas no banco de dados

    @Transactional // Abre uma transação. Se tudo der certo, grava; se falhar, desfaz (rollback)
    public Simulacao salvarEExecutar(Simulacao simulacao) {
        // VALIDAÇÃO DE SEGURANÇA: Se o usuário não colocar valor inicial, ou digitar zero/valores negativos, o sistema para aqui
        if (simulacao.getValorInicial() == null || simulacao.getValorInicial().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Parâmetros de simulação inválidos."); // Dispara um aviso de erro
        }

        // Limpa ou inicializa a lista de parcelas/meses criando uma lista zerada e nova
        simulacao.setMemoriaCalculo(new ArrayList<>()); //

        // ROTEADOR DE REGRAS: Descobre qual é o objetivo da simulação
        if (simulacao.getTipo() == TipoSimulacao.INVESTIMENTO) { // Se for poupança/investimento...
            simulacao.setSistemaAmortizacao(SistemaAmortizacao.NENHUM); // Define amortização como NENHUM (já que investimento não tem dívida)
            calcularInvestimento(simulacao); // Aciona o motor de juros compostos

        } else if (simulacao.getTipo() == TipoSimulacao.EMPRESTIMO) { // Mas se for um financiamento/empréstimo...
            if (simulacao.getSistemaAmortizacao() == SistemaAmortizacao.SAC) {
                calcularEmprestimoSAC(simulacao); // Aciona o motor do sistema SAC
            } else if (simulacao.getSistemaAmortizacao() == SistemaAmortizacao.PRICE) {
                calcularEmprestimoPrice(simulacao); // Aciona o motor do sistema PRICE
            } else {
                // Se tentarem enviar outra coisa que não seja SAC ou PRICE para empréstimos:
                throw new IllegalArgumentException("Sistema de amortização inválido para empréstimo."); //
            }
        }

        // Com as contas feitas e os meses todos preenchidos na memória, grava de verdade no banco de dados
        repository.persist(simulacao);
        return simulacao; // Entrega a simulação preenchida de volta para quem a chamou
    }

    // Busca uma simulação arquivada no banco de dados com base no número do seu ID
    public Simulacao buscarPorId(Long id) {
        return repository.findById(id); //
    }

    // =========================================================================
    // 🛠️ MOTOR 1: CÁLCULO DE INVESTIMENTO (Dinheiro gerando rendimentos)
    // =========================================================================
    private void calcularInvestimento(Simulacao s) {
        BigDecimal saldoAtual = s.getValorInicial(); // O saldo inicial do investimento é o dinheiro que você aplicou

        // Regra de segurança: Se não digitarem taxa de juros, o Java assume 1% (BigDecimal.ONE). Senão, usa a taxa informada
        BigDecimal taxaOriginal = s.getTaxaJurosMensal() != null ? s.getTaxaJurosMensal() : BigDecimal.ONE; //
        // Transforma a taxa percentual em número decimal (Ex: 1.5% vira 0.015) usando precisão de 10 casas decimais
        BigDecimal taxaJuros = taxaOriginal.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP); //

        BigDecimal totalJuros = BigDecimal.ZERO; // Cria um contador começando em zero para somar todos os rendimentos
        // Regra de segurança: Se o prazo em meses não for informado, define automaticamente o padrão de 10 meses
        int prazo = s.getPrazoMeses() != null ? s.getPrazoMeses() : 10; //

        // LOOP (REPETIÇÃO): Vai rodar um ciclo para cada mês do prazo determinado
        for (int i = 1; i <= prazo; i++) { // Começa no mês 1 e vai subindo até bater o prazo
            MemoriaCalculo mc = new MemoriaCalculo(); // Abre uma linha nova para a folha de histórico deste mês
            mc.setMes(i); // Preenche: "Mês número X"
            mc.setSaldoInicial(saldoAtual.setScale(2, RoundingMode.HALF_UP)); // Grava o saldo do início do mês com duas casas após a vírgula

            // MATEMÁTICA: Descobre quanto rendeu multiplicando o saldo atual pela taxa (Ex: R$ 1000 * 0.01)
            BigDecimal juroMes = saldoAtual.multiply(taxaJuros); //
            mc.setJuroPeriodo(juroMes.setScale(2, RoundingMode.HALF_UP)); // Registra os juros gerados especificamente neste mês
            totalJuros = totalJuros.add(juroMes); // Adiciona esse rendimento no pote total de juros acumulados

            // Investimentos não são dívidas, logo não reduzem saldo devedor (amortização) e nem geram cobrança de boleto (parcela)
            mc.setAmortizacao(BigDecimal.ZERO); //
            mc.setParcela(BigDecimal.ZERO); //

            // ATUALIZAÇÃO: O dinheiro na conta cresce somando os juros que renderam neste mês
            saldoAtual = saldoAtual.add(juroMes); //
            mc.setSaldoFinal(saldoAtual.setScale(2, RoundingMode.HALF_UP)); // Define o saldo de fechamento do mês

            s.getMemoriaCalculo().add(mc); // Joga essa folha mensal preenchida para dentro da lista da simulação
        } // Fim do loop mensal

        // Consolida os resultados finais na simulação principal com arredondamento de duas casas decimais
        s.setValorTotalJuros(totalJuros.setScale(2, RoundingMode.HALF_UP)); // Guarda o total de juros limpos gerados
        s.setValorTotalFinal(saldoAtual.setScale(2, RoundingMode.HALF_UP)); // Guarda o montante final acumulado
    } //

    // =========================================================================
    // 🛠️ MOTOR 2: CÁLCULO DE EMPRÉSTIMO SAC (Amortização fixa, parcelas decrescentes)
    // =========================================================================
    private void calcularEmprestimoSAC(Simulacao s) {
        BigDecimal saldoDevedor = s.getValorInicial(); // O saldo devedor começa valendo o total que foi pego emprestado
        // Regra de segurança: Se não digitarem taxa para o empréstimo, adota o padrão de 2% ao mês
        BigDecimal taxaOriginal = s.getTaxaJurosMensal() != null ? s.getTaxaJurosMensal() : BigDecimal.valueOf(2); //
        BigDecimal taxaJuros = taxaOriginal.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP); // Converte a taxa para decimal
        // Regra de segurança: Se esquecerem o prazo, calcula por padrão em 12 meses
        int prazo = s.getPrazoMeses() != null ? s.getPrazoMeses() : 12; //

        // REGRA DO SAC: A amortização (o abatimento real da dívida) é FIXA todo mês.
        // Ela é calculada dividindo o Valor Total do empréstimo pelo número de meses (prazo)
        BigDecimal amortizacaoFixa = s.getValorInicial().divide(BigDecimal.valueOf(prazo), 10, RoundingMode.HALF_UP); //

        BigDecimal totalJuros = BigDecimal.ZERO; // Pote para acumular a soma de todos os juros pagos
        BigDecimal totalPago = BigDecimal.ZERO; // Pote para acumular a soma total de dinheiro desembolsada

        // LOOP: Passa calculando mês por mês do financiamento
        for (int i = 1; i <= prazo; i++) { //
            MemoriaCalculo mc = new MemoriaCalculo(); // Cria o registro do mês corrente
            mc.setMes(i); //
            mc.setSaldoInicial(saldoDevedor.setScale(2, RoundingMode.HALF_UP)); // Registra quanto estava devendo antes de pagar a parcela

            // MATEMÁTICA SAC: Os juros cobrados no mês baseiam-se sempre em cima do saldo que você ainda deve
            BigDecimal juroMes = saldoDevedor.multiply(taxaJuros); //
            mc.setJuroPeriodo(juroMes.setScale(2, RoundingMode.HALF_UP)); // Registra os juros deste boleto
            totalJuros = totalJuros.add(juroMes); // Adiciona ao contador total

            // AJUSTE FINAIS: Se for o último mês, para não sobrar diferenças de centavos por arredondamento,
            // a amortização do mês vira exatamente o saldo devedor restante. Caso contrário, usa a amortização fixa
            BigDecimal amortizacaoMes = (i == prazo) ? saldoDevedor : amortizacaoFixa; //
            mc.setAmortizacao(amortizacaoMes.setScale(2, RoundingMode.HALF_UP)); // Grava o valor abatido da dívida

            // BOLETO: A parcela total a ser paga é a soma da Amortização + os Juros daquele mês
            BigDecimal parcelaMes = amortizacaoMes.add(juroMes); //
            mc.setParcela(parcelaMes.setScale(2, RoundingMode.HALF_UP)); // Define o custo final do boleto do mês
            totalPago = totalPago.add(parcelaMes); // Acumula no total geral de saídas

            // ATUALIZAÇÃO: O saldo devedor diminui APENAS pelo valor da amortização. Os juros pagos são taxas de serviço e não abatem a dívida
            saldoDevedor = saldoDevedor.subtract(amortizacaoMes); //
            mc.setSaldoFinal(saldoDevedor.setScale(2, RoundingMode.HALF_UP)); // Se for o último mês (i == prazo), esse valor fechará em R$ 0.00

            s.getMemoriaCalculo().add(mc); // Anexa as contas deste mês no relatório geral
        } //

        // Finaliza alimentando os campos consolidados da tabela principal
        s.setValorTotalJuros(totalJuros.setScale(2, RoundingMode.HALF_UP)); // Soma total de juros perdidos
        s.setValorTotalFinal(totalPago.setScale(2, RoundingMode.HALF_UP)); // Custo total real do empréstimo
    } //

    // =========================================================================
    // 🛠️ MOTOR 3: CÁLCULO DE EMPRÉSTIMO PRICE (Prestações iguais, amortização crescente)
    // =========================================================================
    private void calcularEmprestimoPrice(Simulacao s) {
        BigDecimal saldoDevedor = s.getValorInicial(); // Começa devendo o montante total pego
        // Regra de segurança: Se não inserirem taxa, assume 2% ao mês
        BigDecimal taxaOriginal = s.getTaxaJurosMensal() != null ? s.getTaxaJurosMensal() : BigDecimal.valueOf(2); //
        BigDecimal i = taxaOriginal.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP); // Transforma a taxa em decimal (representada pela letra 'i')
        // Regra de segurança: Se não inserirem prazo, assume 12 meses (representada pela letra 'n')
        int n = s.getPrazoMeses() != null ? s.getPrazoMeses() : 12; //

        // FÓRMULA MATEMÁTICA DO SISTEMA PRICE:
        // Objetivo: Descobrir o valor exato da parcela fixa antes de começar a calcular os meses.
        // Fórmula: Parcela = ValorInicial * [ (i * (1 + i)^n) / ((1 + i)^n - 1) ]
        BigDecimal umMaisI = BigDecimal.ONE.add(i); // Calcula: (1 + i)
        BigDecimal fatorPotencia = umMaisI.pow(n); // Eleva a potência do prazo, calculando: (1 + i)^n
        BigDecimal numerador = i.multiply(fatorPotencia); // Parte de cima: i * (1 + i)^n
        BigDecimal denominador = fatorPotencia.subtract(BigDecimal.ONE); // Parte de baixo: (1 + i)^n - 1

        // Multiplica o valor inicial pelo resultado da divisão do numerador pelo denominador (com 10 casas decimais)
        BigDecimal parcelaFixa = s.getValorInicial().multiply(numerador.divide(denominador, 10, RoundingMode.HALF_UP)); //

        BigDecimal totalJuros = BigDecimal.ZERO; // Pote para acumular os juros pagos
        BigDecimal totalPago = BigDecimal.ZERO; // Pote para acumular o gasto total

        // LOOP: Executa os cálculos individuais mês por mês
        for (int j = 1; j <= n; j++) { //
            MemoriaCalculo mc = new MemoriaCalculo(); // Cria a linha do histórico do mês
            mc.setMes(j); //
            mc.setSaldoInicial(saldoDevedor.setScale(2, RoundingMode.HALF_UP)); // Anota o saldo devedor do início do ciclo

            // MATEMÁTICA PRICE: Os juros do mês são calculados sobre o saldo devedor atual
            BigDecimal juroMes = saldoDevedor.multiply(i); //
            mc.setJuroPeriodo(juroMes.setScale(2, RoundingMode.HALF_UP)); // Salva os juros cobrados no boleto atual
            totalJuros = totalJuros.add(juroMes); // Joga no acumulador

            // Como a Parcela é FIXA, a Amortização (o abatimento da dívida) é o que sobra: Parcela Fixa menos os Juros cobrados
            BigDecimal amortizacaoMes = parcelaFixa.subtract(juroMes); //

            // AJUSTE DO ÚLTIMO MÊS: Na última parcela, para zerar o saldo perfeitamente sem erros de centavos:
            if (j == n) { // Se for o último mês...
                amortizacaoMes = saldoDevedor; // Força a amortização a ser exatamente igual ao resto da dívida
                parcelaFixa = amortizacaoMes.add(juroMes); // Recalcula a última parcela somando essa amortização justa com os juros do mês
            }

            mc.setAmortizacao(amortizacaoMes.setScale(2, RoundingMode.HALF_UP)); // Registra a amortização real do mês
            mc.setParcela(parcelaFixa.setScale(2, RoundingMode.HALF_UP)); // Grava o valor da parcela (sempre padronizada)
            totalPago = totalPago.add(parcelaFixa); // Soma no acumulador financeiro total

            // ATUALIZAÇÃO: Reduz o saldo devedor subtraindo o valor amortizado da parcela
            saldoDevedor = saldoDevedor.subtract(amortizacaoMes); //
            mc.setSaldoFinal(saldoDevedor.setScale(2, RoundingMode.HALF_UP)); // Salva o saldo de fechamento

            s.getMemoriaCalculo().add(mc); // Adiciona os registros desse mês na simulação
        } //

        // Alimenta os totalizadores finais da tabela de simulação
        s.setValorTotalJuros(totalJuros.setScale(2, RoundingMode.HALF_UP)); // Total de juros pagos
        s.setValorTotalFinal(totalPago.setScale(2, RoundingMode.HALF_UP)); // Valor total de parcelas pagas acumuladas
    }
}