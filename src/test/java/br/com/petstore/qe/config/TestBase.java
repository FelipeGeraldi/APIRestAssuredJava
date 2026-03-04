package br.com.petstore.qe.config;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

public abstract class TestBase {
  @BeforeAll
  static void globalSetup() {
    RestAssured.baseURI = TestConfig.baseUrl();
    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
  }
}
