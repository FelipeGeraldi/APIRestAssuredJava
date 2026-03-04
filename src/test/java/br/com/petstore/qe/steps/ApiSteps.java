package br.com.petstore.qe.steps;

import br.com.petstore.qe.client.PetstoreApi;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import io.restassured.response.Response;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

public class ApiSteps {
  private final PetstoreApi api = new PetstoreApi();
  private final ScenarioState state = new ScenarioState();

  @Dado("que eu tenho um token válido")
  public void que_eu_tenho_um_token_valido() {
    Response response = api.get("/user/login?username=user1&password=user1pass");
    assertThat(response.statusCode()).isEqualTo(200);
    response.then().assertThat().body(matchesJsonSchemaInClasspath("schemas/login.json"));
    String token = response.jsonPath().getString("message");
    if (token == null || token.isBlank()) {
      token = response.body().asString();
      if (token != null && token.startsWith("\"") && token.endsWith("\"")) {
        token = token.substring(1, token.length() - 1);
      }
    }
    assertThat(token).as("token de login").isNotBlank();
    state.setAccessToken(token);
  }

  @Quando("eu faço GET em {string}")
  public void eu_faco_get_em(String path) {
    state.setLastResponse(api.get(path));
  }

  @Quando("eu faço GET em {string} com token inválido")
  public void eu_faco_get_em_com_token_invalido(String path) {
    state.setLastResponse(api.getWithBearer(path, "INVALID_TOKEN"));
  }

  @Quando("eu faço GET em {string} com token válido")
  public void eu_faco_get_em_com_token_valido(String path) {
    assertThat(state.accessToken()).as("token previamente obtido").isNotBlank();
    state.setLastResponse(api.getWithBearer(path, state.accessToken()));
  }

  @Quando("eu faço POST em {string} com body:")
  public void eu_faco_post_em_com_body(String path, String bodyJson) {
    state.setLastResponse(
        io.restassured.RestAssured.given()
            .contentType(io.restassured.http.ContentType.JSON)
            .accept(io.restassured.http.ContentType.JSON)
            .body(bodyJson)
            .when()
            .post(path)
            .andReturn()
    );
  }

  @Quando("eu faço PUT em {string} com body:")
  public void eu_faco_put_em_com_body(String path, String bodyJson) {
    state.setLastResponse(api.putJson(path, bodyJson));
  }

  @Quando("eu faço POST em {string} com form name {string} e status {string}")
  public void eu_faco_post_form_em(String path, String name, String status) {
    state.setLastResponse(api.postForm(path, java.util.Map.of("name", name, "status", status)));
  }

  @Quando("eu faço POST em {string} com multipart metadata {string}")
  public void eu_faco_post_multipart_em(String path, String metadata) {
    state.setLastResponse(api.postMultipart(path, metadata, "conteudo do arquivo".getBytes(java.nio.charset.StandardCharsets.UTF_8), "file.txt"));
  }

  @Entao("o status code deve ser {int}")
  public void o_status_code_deve_ser(Integer statusCode) {
    assertThat(state.lastResponse()).isNotNull();
    assertThat(state.lastResponse().statusCode()).isEqualTo(statusCode);
  }

  @Entao("o status code deve ser {int} ou {int}")
  public void o_status_code_deve_ser_ou(Integer code1, Integer code2) {
    assertThat(state.lastResponse()).isNotNull();
    int actual = state.lastResponse().statusCode();
    assertThat(actual).isIn(code1, code2);
  }

  @Entao("o response deve respeitar o schema {string}")
  public void o_response_deve_respeitar_o_schema(String schemaPath) {
    assertThat(state.lastResponse()).isNotNull();
    state.lastResponse().then().assertThat().body(matchesJsonSchemaInClasspath("schemas/" + schemaPath));
  }

  @Entao("o campo {string} deve ser {string}")
  public void o_campo_deve_ser(String jsonPath, String expected) {
    String actual = state.lastResponse().jsonPath().getString(jsonPath);
    assertThat(actual).isEqualTo(expected);
  }

  @Entao("o campo {string} deve ser maior que {int}")
  public void o_campo_deve_ser_maior_que(String jsonPath, Integer minExclusive) {
    Integer actual = state.lastResponse().jsonPath().getInt(jsonPath);
    assertThat(actual).isGreaterThan(minExclusive);
  }

  @Entao("o campo {string} deve existir")
  public void o_campo_deve_existir(String jsonPath) {
    Object value = state.lastResponse().jsonPath().get(jsonPath);
    assertThat(value).as("campo " + jsonPath).isNotNull();
  }

  @Entao("guardo o campo {string} como orderId")
  public void guardo_o_campo_como_orderId(String jsonPath) {
    Object value = state.lastResponse().jsonPath().get(jsonPath);
    assertThat(value).as("campo " + jsonPath).isNotNull();
    if (value instanceof Number) {
      state.setLastOrderId(((Number) value).longValue());
    } else {
      state.setLastOrderId(Long.parseLong(String.valueOf(value)));
    }
  }

  @Quando("eu faço GET do pedido guardado")
  public void eu_faco_get_do_pedido_guardado() {
    assertThat(state.getLastOrderId()).as("orderId guardado").isNotNull();
    state.setLastResponse(api.get("/store/order/" + state.getLastOrderId()));
  }

  @Entao("a lista {string} deve ter ao menos 1 item")
  public void a_lista_deve_ter_ao_menos_1_item(String jsonPath) {
    var list = state.lastResponse().jsonPath().getList(jsonPath);
    assertThat(list).isNotNull();
    assertThat(list.size()).isGreaterThan(0);
  }

  @Entao("o response deve ser um objeto JSON")
  public void o_response_deve_ser_um_objeto_json() {
    assertThat(state.lastResponse()).isNotNull();
    Object body = state.lastResponse().jsonPath().getMap("$");
    assertThat(body).isNotNull().as("response deve ser um objeto JSON");
  }
}
