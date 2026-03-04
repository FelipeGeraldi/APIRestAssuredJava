package br.com.petstore.qe.config;

public final class TestConfig {
  private static final String DEFAULT_BASE_URL = "https://petstore.swagger.io/v2";

  private TestConfig() {}

  public static String baseUrl() {
    String sysProp = System.getProperty("baseUrl");
    if (sysProp != null && !sysProp.isBlank()) {
      return sysProp.trim();
    }

    String env = System.getenv("BASE_URL");
    if (env != null && !env.isBlank()) {
      return env.trim();
    }

    return DEFAULT_BASE_URL;
  }
}
