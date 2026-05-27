package com.simulador.resource; // Indica que o arquivo de teste está na pasta resource (camada de API)

// Importações do ecossistema de testes do Quarkus e JUnit
import io.quarkus.test.junit.QuarkusTest; // Diz ao Java que este teste roda dentro do ambiente controlado do Quarkus
import io.restassured.http.ContentType; // Ferramenta para definir o formato dos dados (como JSON)
import org.junit.jupiter.api.Test; // Marca os métodos comuns como cenários reais de testes automáticos

// Importações estáticas (repare no 'static'): Permitem escrever comandos curtos e diretos do RestAssured e Hamcrest
import static io.restassured.RestAssured.given; // Ferramenta padrão do Quarkus para disparar requisições HTTP
import static org.hamcrest.CoreMatchers.is; // Ferramenta de validação para checar se dois valores são iguais
import static org.hamcrest.CoreMatchers.notNullValue; // Ferramenta de validação para conferir se um campo não veio vazio (nulo)

@QuarkusTest // Ativa o "modo de teste" do Quarkus. Ele sobe o banco de dados e a API na memória antes de testar
public class SimulacaoResourceTest {

    @Test // TESTE 1: Garante que o cálculo e o salvamento de investimentos via web funcionam perfeitamente
    public void testSimulacaoInvestimentoSucesso() {
        // Criamos o texto cru no formato JSON (payload) exatamente como o usuário digitaria no frontend
        String payload = """
        {
          "valorInicial": 1000.00,
          "taxaJurosMensal": 1.0,
          "prazoMeses": 10,
          "tipo": "INVESTIMENTO",
          "sistemaAmortizacao": "NENHUM"
        }
        """;

        // FLUXO DO TESTE: Dado que (given) -> Quando (when) -> Então (then)
        given()
                .contentType(ContentType.JSON) // 1. Configura a requisição avisando: "Estou te mandando um JSON"
                .body(payload) // 2. Coloca o texto do JSON lá dentro como o corpo da mensagem
                .when()
                .post("/api/simulacoes") // 3. Dispara fisicamente um comando HTTP POST para o endereço indicado
                .then()
                .statusCode(201) // 4. Valida se a API respondeu com Status 201 Created (Criado com sucesso!)
                .body("id", notNullValue()) // 5. Valida se o banco gerou um número de ID válido para a simulação
                .body("valorTotalFinal", is(1104.62F)) // 6. Checa se o motor calculou o dinheiro total acumulado correto
                .body("valorTotalJuros", is(104.62F)); // 7. Checa se a soma final de rendimentos de juros bateu certinho
    }

    @Test // TESTE 2: Garante que a lógica do financiamento imobiliário/veicular SAC responde corretamente via API
    public void testSimulacaoEmprestimoSACSucesso() {
        String payload = """
        {
          "valorInicial": 12000.00,
          "taxaJurosMensal": 2.0,
          "prazoMeses": 12,
          "tipo": "EMPRESTIMO",
          "sistemaAmortizacao": "SAC"
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(201) // Espera sucesso (Criado)
                .body("id", notNullValue()) // O ID não pode ser nulo
                .body("valorTotalFinal", is(13560.00F)) // Verifica se o total pago no SAC bateu com R$ 13.560,00
                .body("valorTotalJuros", is(1560.00F)); // Verifica se a taxa de juros acumulada deu R$ 1.560,00
    }

    @Test // TESTE 3: Garante que o sistema barra dados errados e não deixa salvar lixo no banco de dados
    public void testSimulacaoBadRequest() {
        // Enviamos um valor inicial NEGATIVO (-100.00), violando as nossas regras do Service
        String payload = """
        {
          "valorInicial": -100.00,
          "taxaJurosMensal": 2.0,
          "prazoMeses": 12,
          "tipo": "INVESTIMENTO",
          "sistemaAmortizacao": "NENHUM"
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(400); // Valida se a API respondeu com Status 400 Bad Request (Requisição Inválida)
        // Isso prova que a barreira de segurança que criamos no Service funcionou!
    }

    @Test
    public void testConsultarSimulacaoExistenteComSucesso() {
        // Primeiro, fazemos um POST para garantir que existe um dado ID 1 no banco H2 embutido
        String payload = """
        {
          "valorInicial": 5000.00,
          "taxaJurosMensal": 1.5,
          "prazoMeses": 6,
          "tipo": "INVESTIMENTO",
          "sistemaAmortizacao": "NENHUM"
        }
        """;

        int idGerado = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/simulacoes")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Agora, testamos o requisito 3.2: Consultar o ID gerado usando o método GET
        given()
                .when()
                .get("/api/simulacoes/" + idGerado)
                .then()
                .statusCode(200) // 200 OK significa que a consulta deu certo!
                .body("id", is(idGerado))
                .body("valorInicial", is(5000.00F))
                .body("memoriaCalculo", notNullValue()); // Garante que a lista detalhada veio junto
    }

    @Test
    public void testConsultarSimulacaoNaoEncontrada() {
        // Testa o caso de borda do edital: ID inexistente deve retornar 404 Not Found
        given()
                .when()
                .get("/api/simulacoes/999999")
                .then()
                .statusCode(404);
    }
}