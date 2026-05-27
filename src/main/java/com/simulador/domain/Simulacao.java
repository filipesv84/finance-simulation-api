package com.simulador.domain; // Indica que este arquivo pertence à pasta domain (regras de negócio)

// Importações de ferramentas para banco de dados e coleções do Java
import jakarta.persistence.*; // Ferramentas para mapear e salvar a classe no banco de dados
import java.math.BigDecimal; // Tipo de dado seguro para trabalhar com dinheiro
import java.util.ArrayList; // Estrutura usada para criar listas dinâmicas
import java.util.List; // Interface para representar coleções/listas de objetos

@Entity // Avisa ao Java que esta classe se tornará uma tabela principal no banco de dados
public class Simulacao {

    @Id // Define o atributo abaixo (id) como a chave primária (identificador único) da tabela
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco de dados gera o ID sozinho (1, 2, 3...)
    private Long id; // Guarda o número identificador desta simulação específica

    private BigDecimal valorInicial; // Guarda o dinheiro pedido emprestado ou o valor investido no começo
    private BigDecimal taxaJurosMensal; // Guarda a porcentagem de juros cobrada ou rendida por mês
    private Integer prazoMeses; // Guarda a quantidade de meses que vai durar a simulação

    @Enumerated(EnumType.STRING) // Diz ao banco de dados para salvar o texto exato da opção (ex: "INVESTIMENTO")
    private TipoSimulacao tipo; // Guarda se é do tipo INVESTIMENTO ou EMPRESTIMO

    @Enumerated(EnumType.STRING) // Salva o texto exato do sistema escolhido (ex: "SAC" ou "PRICE")
    private SistemaAmortizacao sistemaAmortizacao; // Guarda a regra matemática usada no cálculo

    private BigDecimal valorTotalFinal; // Guarda o resultado final de tudo (tudo o que foi pago ou acumulado)
    private BigDecimal valorTotalJuros; // Guarda a soma de todos os juros gerados ao longo dos meses

    // RELACIONAMENTO ENTRE TABELAS:
    // @OneToMany: Diz que UMA Simulação tem MUITAS linhas de MemoriaCalculo (uma lista de meses)
    // cascade = CascadeType.ALL: Se você apagar ou salvar uma Simulação, o Java faz o mesmo com os meses dela automaticamente
    // fetch = FetchType.EAGER: Faz o Java carregar os meses da tabela junto com a simulação de uma vez só
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "simulacao_id") // Cria uma coluna de ligação na tabela de MemoriaCalculo para saber a qual simulação ela pertence
    private List<MemoriaCalculo> memoriaCalculo = new ArrayList<>(); // A lista física que guarda as linhas com cada mês calculado

    // Construtor padrão necessário para o banco de dados inicializar a classe
    public Simulacao() {}

    // --- GETTERS E SETTERS ---
    // Métodos públicos para permitir ler (get) ou modificar (set) as variáveis privadas com segurança

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getValorInicial() { return valorInicial; }
    public void setValorInicial(BigDecimal valorInicial) { this.valorInicial = valorInicial; }

    public BigDecimal getTaxaJurosMensal() { return taxaJurosMensal; }
    public void setTaxaJurosMensal(BigDecimal taxaJurosMensal) { this.taxaJurosMensal = taxaJurosMensal; }

    public Integer getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(Integer prazoMeses) { this.prazoMeses = prazoMeses; }

    public TipoSimulacao getTipo() { return tipo; }
    public void setTipo(TipoSimulacao tipo) { this.tipo = tipo; }

    public SistemaAmortizacao getSistemaAmortizacao() { return sistemaAmortizacao; }
    public void setSistemaAmortizacao(SistemaAmortizacao sistemaAmortizacao) { this.sistemaAmortizacao = sistemaAmortizacao; }

    public BigDecimal getValorTotalFinal() { return valorTotalFinal; }
    public void setValorTotalFinal(BigDecimal valorTotalFinal) { this.valorTotalFinal = valorTotalFinal; }

    public BigDecimal getValorTotalJuros() { return valorTotalJuros; }
    public void setValorTotalJuros(BigDecimal valorTotalJuros) { this.valorTotalJuros = valorTotalJuros; }

    // Lê a lista com todos os meses calculados
    public List<MemoriaCalculo> getMemoriaCalculo() { return memoriaCalculo; }

    // Substitui ou insere a lista completa de meses calculados dentro desta simulação
    public void setMemoriaCalculo(List<MemoriaCalculo> memoriaCalculo) { this.memoriaCalculo = memoriaCalculo; }
}