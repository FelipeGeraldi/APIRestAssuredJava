package br.com.petstore.qe.steps;

import br.com.petstore.qe.config.TestConfig;
import io.cucumber.java.Before;
import io.restassured.RestAssured;

public class Hooks {
  @Before
  public void setup() {
    RestAssured.baseURI = TestConfig.baseUrl();
    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }
}
