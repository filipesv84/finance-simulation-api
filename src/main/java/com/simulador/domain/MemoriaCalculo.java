package com.simulador.domain; // Diz que este arquivo está na pasta domain (domínio do projeto)

// Importações: Traz ferramentas prontas do Java e do Jacarta para nos ajudar
import jakarta.persistence.*; // Traz as ferramentas que ajudam a salvar os dados no banco de dados
import java.math.BigDecimal; // Importa o tipo de dado ideal para trabalhar com dinheiro (evita erros de centavos)

@Entity // Avisa ao Java que esta classe representa uma tabela que será criada no Banco de Dados
public class MemoriaCalculo {

    @Id // Diz que o atributo abaixo (id) é a chave primária (o número único) de cada linha na tabela
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Faz o banco de dados gerar o ID automaticamente (1, 2, 3...)
    private Long id; // Guarda o número de identificação único desta linha

    private Integer mes; // Guarda o número do mês daquela parcela (ex: Mês 1, Mês 2, Mês 3...)

    private BigDecimal saldoInicial; // Guarda o valor que você estava devendo (ou tinha guardado) no começo daquele mês

    private BigDecimal juroPeriodo; // Guarda o valor cobrado (ou rendido) de juros exclusivamente naquele mês

    private BigDecimal amortizacao; // Guarda a parte da parcela que serve para diminuir a sua dívida real

    private BigDecimal parcela; // Guarda o valor total da parcela cobrada no mês (Amortização + Juros)

    private BigDecimal saldoFinal; // Guarda o valor que sobrou para o mês seguinte após pagar a parcela

    // Construtor padrão: É uma exigência do banco de dados para conseguir criar a classe na memória
    public MemoriaCalculo() {}

    // --- GETTERS E SETTERS ---
    // Pense neles como "portões de acesso":
    // O "Get" serve para ler/pegar o valor. O "Set" serve para colocar/alterar o valor.

    public Long getId() { return id; } // Devolve o ID
    public void setId(Long id) { this.id = id; } // Modifica o ID

    public Integer getMes() { return mes; } // Devolve o mês
    public void setMes(Integer mes) { this.mes = mes; } // Modifica o mês

    public BigDecimal getSaldoInicial() { return saldoInicial; } // Devolve o saldo inicial
    public void setSaldoInicial(BigDecimal saldoInicial) { this.saldoInicial = saldoInicial; } // Modifica o saldo inicial

    public BigDecimal getJuroPeriodo() { return juroPeriodo; } // Devolve o juro do mês
    public void setJuroPeriodo(BigDecimal juroPeriodo) { this.juroPeriodo = juroPeriodo; } // Modifica o juro do mês

    public BigDecimal getAmortizacao() { return amortizacao; } // Devolve a amortização
    public void setAmortizacao(BigDecimal amortizacao) { this.amortizacao = amortizacao; } // Modifica a amortização

    public BigDecimal getParcela() { return parcela; } // Devolve o valor total da parcela
    public void setParcela(BigDecimal parcela) { this.parcela = parcela; } // Modifica o valor total da parcela

    public BigDecimal getSaldoFinal() { return saldoFinal; } // Devolve o saldo final que sobrou
    public void setSaldoFinal(BigDecimal saldoFinal) { this.saldoFinal = saldoFinal; } // Modifica o saldo final
}