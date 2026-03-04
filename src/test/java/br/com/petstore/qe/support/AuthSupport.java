package br.com.petstore.qe.support;

import br.com.petstore.qe.client.PetstoreApi;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public final class AuthSupport {
  private final PetstoreApi api;

  public AuthSupport(PetstoreApi api) {
    this.api = api;
  }

  public String loginAndGetToken(String username, String password) {
    String path = "/user/login?username=" + username + "&password=" + password;
    Response response = api.get(path);

    assertThat(response.statusCode()).isEqualTo(200);
    response.then().assertThat().body(matchesJsonSchemaInClasspath("schemas/login.json"));
    String token = response.body().asString();
    if (token != null && token.startsWith("\"") && token.endsWith("\"")) {
      token = token.substring(1, token.length() - 1);
    }
    assertThat(token).as("token").isNotBlank();
    return token;
  }
}
