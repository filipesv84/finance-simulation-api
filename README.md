Este é o meu projeto de simulador financeiro feito em Java com Quarkus.
Serve para simular tanto investimentos (com juros compostos) quanto empréstimos (financiamentos), usando os dois sistemas mais usados no Brasil: SAC e Tabela Price.
O que eu usei no projeto

Java 25
Quarkus
BigDecimal (para fazer contas de dinheiro de forma precisa, sem erro de vírgula)
Hibernate Panache (para salvar os dados no banco de forma mais fácil)
Banco H2 (um banco de dados que roda na memória)
JUnit 5 + Rest-Assured (para testar)
Jacoco (para ver o quanto do código está coberto por testes)

O que tem de novo na Versão 2
Agora a API consegue identificar automaticamente o tipo de simulação através de um campo chamado "tipo":

INVESTIMENTO → Simula aplicações com juros compostos
EMPRESTIMO → Simula financiamentos usando dois sistemas:
SAC (Sistema de Amortização Constante)
As parcelas vão diminuindo com o tempo.
PRICE (Tabela Price / Sistema Francês)
As parcelas ficam sempre com o mesmo valor.


Como rodar o projeto
Modo de Desenvolvimento (recomendado)
É o jeito mais fácil para quem está desenvolvendo:
./mvnw quarkus:dev
Esse comando:

Compila o projeto
Inicia a aplicação
Ativa o Live Reload (quando você salva o código, ele atualiza automaticamente)

Exemplos de simulação que podem ser solicitadas:

Para simular investimento
{
"valorInicial": 1000.00,
"taxaJurosMensal": 1.0,
"prazoMeses": 10,
"tipo": "INVESTIMENTO",
"sistemaAmortizacao": "NENHUM"
}

    
Para simular empréstimo tabela SAC
{
"valorInicial": 12000.00,
"taxaJurosMensal": 2.0,
"prazoMeses": 12,
"tipo": "EMPRESTIMO",
"sistemaAmortizacao": "SAC"
}


Para simular empréstimo tabela PRICE
{
"valorInicial": 12000.00,
"taxaJurosMensal": 2.0,
"prazoMeses": 12,
"tipo": "EMPRESTIMO",
"sistemaAmortizacao": "PRICE"
}