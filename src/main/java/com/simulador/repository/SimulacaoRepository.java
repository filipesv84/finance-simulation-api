package com.simulador.repository;

import com.simulador.domain.Simulacao;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped // Diz ao Quarkus que esta classe fica viva na aplicação para ser usada quando necessário
public class SimulacaoRepository implements PanacheRepository<Simulacao> {
    // Graças ao PanacheRepository, não precisamos digitar código SQL!
    // Ele já nos dá os métodos de graça: persist() para salvar, findById() para buscar, etc.
}