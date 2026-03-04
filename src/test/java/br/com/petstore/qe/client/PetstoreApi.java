package br.com.petstore.qe.client;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public final class PetstoreApi {
  public Response get(String path) {
    return given()
        .accept(ContentType.JSON)
        .when()
        .get(path)
        .andReturn();
  }

  public Response getWithBearer(String path, String token) {
    return given()
        .accept(ContentType.JSON)
        .header("Authorization", "Bearer " + token)
        .when()
        .get(path)
        .andReturn();
  }

  public Response getWithApiKey(String path, String apiKey) {
    return given()
        .accept(ContentType.JSON)
        .header("api_key", apiKey)
        .when()
        .get(path)
        .andReturn();
  }

  public Response postJson(String path, Object body) {
    return given()
        .contentType(ContentType.JSON)
        .accept(ContentType.JSON)
        .body(body)
        .when()
        .post(path)
        .andReturn();
  }

  public Response putJson(String path, Object body) {
    return given()
        .contentType(ContentType.JSON)
        .accept(ContentType.JSON)
        .body(body)
        .when()
        .put(path)
        .andReturn();
  }

  public Response postForm(String path, java.util.Map<String, String> formParams) {
    return given()
        .contentType(ContentType.URLENC)
        .accept(ContentType.JSON)
        .formParams(formParams)
        .when()
        .post(path)
        .andReturn();
  }

  public Response postMultipart(String path, String additionalMetadata, byte[] fileContent, String fileName) {
    return given()
        .accept(ContentType.JSON)
        .multiPart("additionalMetadata", additionalMetadata != null ? additionalMetadata : "")
        .multiPart("file", fileName != null ? fileName : "file.txt", fileContent != null ? fileContent : "conteudo".getBytes(java.nio.charset.StandardCharsets.UTF_8))
        .when()
        .post(path)
        .andReturn();
  }
}
