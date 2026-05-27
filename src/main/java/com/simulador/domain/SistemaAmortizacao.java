package com.simulador.domain;

public enum SistemaAmortizacao {
    SAC,    // Sistema de Amortização Constante (parcelas decrescentes)
    PRICE,  // Sistema Francês (todas as parcelas iguais)
    NENHUM  // Usado quando for um Investimento (pois investimento não se amortiza)
}