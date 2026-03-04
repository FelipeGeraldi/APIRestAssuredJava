package br.com.petstore.qe.steps;

import io.restassured.response.Response;

public class ScenarioState {
  private Response lastResponse;
  private String accessToken;
  private Long lastOrderId;

  public Response lastResponse() {
    return lastResponse;
  }

  public void setLastResponse(Response lastResponse) {
    this.lastResponse = lastResponse;
  }

  public String accessToken() {
    return accessToken;
  }

  public void setAccessToken(String accessToken) {
    this.accessToken = accessToken;
  }

  public Long getLastOrderId() {
    return lastOrderId;
  }

  public void setLastOrderId(Long lastOrderId) {
    this.lastOrderId = lastOrderId;
  }
}
