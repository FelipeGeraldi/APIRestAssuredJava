package br.com.petstore.qe.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CleanDarkReportGenerator {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  public static void main(String[] args) throws IOException {
    if (args.length < 2) {
      System.err.println("Usage: CleanDarkReportGenerator <cucumber-json> <output-html>");
      System.exit(2);
    }

    Path input = Path.of(args[0]);
    Path output = Path.of(args[1]);

    if (!Files.exists(input)) {
      System.err.println("Cucumber JSON not found: " + input);
      System.exit(3);
    }

    JsonNode root = MAPPER.readTree(Files.readString(input, StandardCharsets.UTF_8));
    if (!root.isArray()) {
      System.err.println("Unexpected cucumber json format (expected array).");
      System.exit(4);
    }

    Report report = buildReport(root);
    String html = render(report);

    Files.createDirectories(output.getParent());
    Files.writeString(output, html, StandardCharsets.UTF_8);
    System.out.println("Clean dark report generated at: " + output);
  }

  private static Report buildReport(JsonNode root) {
    List<Feature> features = new ArrayList<>();

    int totalScenarios = 0;
    int passedScenarios = 0;
    int failedScenarios = 0;
    int skippedScenarios = 0;
    int totalSteps = 0;
    int passedSteps = 0;
    int failedSteps = 0;
    int skippedSteps = 0;
    long totalDurationNs = 0;

    for (JsonNode featureNode : root) {
      String featureName = text(featureNode, "name", "(sem nome)");
      String uri = text(featureNode, "uri", "");

      List<Scenario> scenarios = new ArrayList<>();

      JsonNode elements = featureNode.get("elements");
      if (elements != null && elements.isArray()) {
        for (JsonNode scenarioNode : elements) {
          if (!"scenario".equalsIgnoreCase(text(scenarioNode, "type", ""))) {
            continue;
          }

          String scenarioName = text(scenarioNode, "name", "(sem nome)");
          List<Step> steps = new ArrayList<>();

          boolean hasFailed = false;
          boolean hasSkipped = false;

          JsonNode stepsNode = scenarioNode.get("steps");
          if (stepsNode != null && stepsNode.isArray()) {
            for (JsonNode stepNode : stepsNode) {
              String keyword = text(stepNode, "keyword", "");
              String stepName = text(stepNode, "name", "");

              JsonNode resultNode = stepNode.get("result");
              String status = resultNode == null ? "unknown" : text(resultNode, "status", "unknown");
              long duration = resultNode == null ? 0 : longValue(resultNode, "duration", 0);
              String errorMessage = resultNode == null ? null : textOrNull(resultNode, "error_message");

              totalSteps++;
              totalDurationNs += duration;

              switch (status.toLowerCase()) {
                case "passed":
                  passedSteps++;
                  break;
                case "failed":
                  failedSteps++;
                  hasFailed = true;
                  break;
                case "skipped":
                  skippedSteps++;
                  hasSkipped = true;
                  break;
                default:
                  hasSkipped = true;
                  break;
              }

              steps.add(new Step(keyword, stepName, status, duration, errorMessage));
            }
          }

          String scenarioStatus;
          if (hasFailed) {
            scenarioStatus = "failed";
          } else if (hasSkipped) {
            scenarioStatus = "skipped";
          } else {
            scenarioStatus = "passed";
          }

          totalScenarios++;
          if ("passed".equals(scenarioStatus)) passedScenarios++;
          if ("failed".equals(scenarioStatus)) failedScenarios++;
          if ("skipped".equals(scenarioStatus)) skippedScenarios++;

          scenarios.add(new Scenario(scenarioName, scenarioStatus, steps));
        }
      }

      scenarios.sort(Comparator.comparing(s -> s.name.toLowerCase()));

      String featureStatus = scenarios.stream().anyMatch(s -> "failed".equals(s.status))
          ? "failed"
          : (scenarios.stream().anyMatch(s -> "skipped".equals(s.status)) ? "skipped" : "passed");

      features.add(new Feature(featureName, featureStatus, uri, scenarios));
    }

    features.sort(Comparator.comparing(f -> f.name.toLowerCase()));

    return new Report(
        features,
        totalScenarios,
        passedScenarios,
        failedScenarios,
        skippedScenarios,
        totalSteps,
        passedSteps,
        failedSteps,
        skippedSteps,
        totalDurationNs
    );
  }

  private static String render(Report report) {
    String ts = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xxx"));

    StringBuilder sb = new StringBuilder(64_000);
    sb.append("<!doctype html><html lang=\"pt-BR\"><head>")
        .append("<meta charset=\"utf-8\"/>")
        .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>")
        .append("<title>Relatório de Testes (Clean Dark)</title>")
        .append("<style>").append(CSS).append("</style>")
        .append("</head><body>")
        .append("<header class=\"top\">")
        .append("<div class=\"title\">Relatório de Testes</div>")
        .append("<div class=\"sub\">Cucumber (Gherkin) • ").append(escape(ts)).append("</div>")
        .append("</header>");

    sb.append("<main class=\"wrap\">");

    sb.append("<section class=\"cards\">")
        .append(card("Cenários", String.valueOf(report.totalScenarios)))
        .append(card("Passou", String.valueOf(report.passedScenarios), "ok"))
        .append(card("Falhou", String.valueOf(report.failedScenarios), report.failedScenarios > 0 ? "bad" : "muted"))
        .append(card("Pulou", String.valueOf(report.skippedScenarios), report.skippedScenarios > 0 ? "warn" : "muted"))
        .append(card("Steps", String.valueOf(report.totalSteps)))
        .append(card("Duração", humanDuration(report.totalDurationNs)))
        .append("</section>");

    sb.append("<section class=\"panel\">")
        .append("<div class=\"panel-head\">")
        .append("<input id=\"q\" class=\"search\" placeholder=\"Filtrar (feature/cenário/step)\"/>")
        .append("<div class=\"hint\">Clique para expandir</div>")
        .append("</div>");

    sb.append("<div id=\"content\" class=\"content\">");
    for (Feature f : report.features) {
      sb.append("<details class=\"feature ").append(statusClass(f.status)).append("\">")
          .append("<summary>")
          .append("<span class=\"badge ").append(statusClass(f.status)).append("\">").append(statusLabel(f.status)).append("</span>")
          .append("<span class=\"name\">").append(escape(f.name)).append("</span>")
          .append("</summary>");

      if (f.uri != null && !f.uri.isBlank()) {
        sb.append("<div class=\"meta\">").append(escape(f.uri)).append("</div>");
      }

      for (Scenario s : f.scenarios) {
        sb.append("<details class=\"scenario ").append(statusClass(s.status)).append("\">")
            .append("<summary>")
            .append("<span class=\"badge ").append(statusClass(s.status)).append("\">").append(statusLabel(s.status)).append("</span>")
            .append("<span class=\"name\">").append(escape(s.name)).append("</span>")
            .append("</summary>");

        sb.append("<ul class=\"steps\">");
        for (Step step : s.steps) {
          sb.append("<li class=\"step ").append(statusClass(step.status)).append("\">")
              .append("<span class=\"dot ").append(statusClass(step.status)).append("\"></span>")
              .append("<span class=\"text\">").append(escape(step.keyword)).append(escape(step.name)).append("</span>")
              .append("<span class=\"dur\">").append(humanDuration(step.durationNs)).append("</span>")
              .append("</li>");
          if (step.errorMessage != null && !step.errorMessage.isBlank()) {
            sb.append("<li class=\"err\"><pre>").append(escape(step.errorMessage)).append("</pre></li>");
          }
        }
        sb.append("</ul>");
        sb.append("</details>");
      }

      sb.append("</details>");
    }
    sb.append("</div></section></main>");

    sb.append("<script>").append(JS).append("</script>");
    sb.append("</body></html>");
    return sb.toString();
  }

  private static String card(String label, String value) {
    return card(label, value, null);
  }

  private static String card(String label, String value, String tone) {
    String cls = "card" + (tone == null ? "" : (" " + tone));
    return "<div class=\"" + cls + "\"><div class=\"k\">" + escape(label) + "</div><div class=\"v\">" + escape(value) + "</div></div>";
  }

  private static String statusClass(String status) {
    if (status == null) return "muted";
    switch (status.toLowerCase()) {
      case "passed":
        return "ok";
      case "failed":
        return "bad";
      case "skipped":
        return "warn";
      default:
        return "muted";
    }
  }

  private static String statusLabel(String status) {
    if (status == null) return "N/A";
    switch (status.toLowerCase()) {
      case "passed":
        return "PASSOU";
      case "failed":
        return "FALHOU";
      case "skipped":
        return "PULOU";
      default:
        return status.toUpperCase();
    }
  }

  private static String humanDuration(long ns) {
    if (ns <= 0) return "0ms";
    long ms = ns / 1_000_000;
    if (ms < 1000) return ms + "ms";
    long s = ms / 1000;
    long remMs = ms % 1000;
    if (s < 60) return s + "s " + remMs + "ms";
    long m = s / 60;
    long remS = s % 60;
    return m + "m " + remS + "s";
  }

  private static String text(JsonNode node, String field, String def) {
    JsonNode v = node.get(field);
    if (v == null || v.isNull()) return def;
    String s = v.asText();
    return (s == null || s.isBlank()) ? def : s;
  }

  private static String textOrNull(JsonNode node, String field) {
    JsonNode v = node.get(field);
    if (v == null || v.isNull()) return null;
    String s = v.asText();
    return (s == null || s.isBlank()) ? null : s;
  }

  private static long longValue(JsonNode node, String field, long def) {
    JsonNode v = node.get(field);
    if (v == null || v.isNull()) return def;
    return v.asLong(def);
  }

  private static String escape(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }

  private static final class Report {
    final List<Feature> features;
    final int totalScenarios;
    final int passedScenarios;
    final int failedScenarios;
    final int skippedScenarios;
    final int totalSteps;
    final int passedSteps;
    final int failedSteps;
    final int skippedSteps;
    final long totalDurationNs;

    Report(
        List<Feature> features,
        int totalScenarios,
        int passedScenarios,
        int failedScenarios,
        int skippedScenarios,
        int totalSteps,
        int passedSteps,
        int failedSteps,
        int skippedSteps,
        long totalDurationNs
    ) {
      this.features = features;
      this.totalScenarios = totalScenarios;
      this.passedScenarios = passedScenarios;
      this.failedScenarios = failedScenarios;
      this.skippedScenarios = skippedScenarios;
      this.totalSteps = totalSteps;
      this.passedSteps = passedSteps;
      this.failedSteps = failedSteps;
      this.skippedSteps = skippedSteps;
      this.totalDurationNs = totalDurationNs;
    }
  }

  private static final class Feature {
    final String name;
    final String status;
    final String uri;
    final List<Scenario> scenarios;

    Feature(String name, String status, String uri, List<Scenario> scenarios) {
      this.name = name;
      this.status = status;
      this.uri = uri;
      this.scenarios = scenarios;
    }
  }

  private static final class Scenario {
    final String name;
    final String status;
    final List<Step> steps;

    Scenario(String name, String status, List<Step> steps) {
      this.name = name;
      this.status = status;
      this.steps = steps;
    }
  }

  private static final class Step {
    final String keyword;
    final String name;
    final String status;
    final long durationNs;
    final String errorMessage;

    Step(String keyword, String name, String status, long durationNs, String errorMessage) {
      this.keyword = keyword;
      this.name = name;
      this.status = status;
      this.durationNs = durationNs;
      this.errorMessage = errorMessage;
    }
  }

  private static final String CSS =
      ":root{--bg:#0b1220;--panel:#0f172a;--panel2:#111c33;--line:#22304f;--txt:#e5e7eb;--mut:#9aa4b2;--ok:#22c55e;--bad:#ef4444;--warn:#f59e0b;--chip:#1f2a44;}" +
      "*{box-sizing:border-box}body{margin:0;font-family:ui-sans-serif,system-ui,-apple-system,Segoe UI,Roboto,Arial; background:var(--bg); color:var(--txt)}" +
      "a{color:inherit}" +
      ".top{padding:18px 18px 14px;border-bottom:1px solid var(--line);background:linear-gradient(180deg,var(--panel),transparent)}" +
      ".title{font-size:18px;font-weight:700;letter-spacing:.2px}" +
      ".sub{margin-top:4px;color:var(--mut);font-size:12px}" +
      ".wrap{max-width:1100px;margin:0 auto;padding:18px}" +
      ".cards{display:grid;grid-template-columns:repeat(6,minmax(0,1fr));gap:10px;margin-bottom:14px}" +
      ".card{background:var(--panel);border:1px solid var(--line);border-radius:12px;padding:10px 12px;min-height:58px}" +
      ".card .k{font-size:11px;color:var(--mut)}.card .v{font-size:18px;font-weight:800;margin-top:4px}" +
      ".card.ok{border-color:rgba(34,197,94,.35)}.card.bad{border-color:rgba(239,68,68,.35)}.card.warn{border-color:rgba(245,158,11,.35)}.card.muted{opacity:.9}" +
      ".panel{background:var(--panel);border:1px solid var(--line);border-radius:14px;overflow:hidden}" +
      ".panel-head{display:flex;gap:10px;align-items:center;justify-content:space-between;padding:12px;border-bottom:1px solid var(--line);background:var(--panel2)}" +
      ".search{width:100%;max-width:520px;background:#0b1326;border:1px solid var(--line);border-radius:10px;padding:10px 12px;color:var(--txt);outline:none}" +
      ".hint{color:var(--mut);font-size:12px;white-space:nowrap}" +
      ".content{padding:12px}" +
      "details{border:1px solid var(--line);border-radius:12px;background:#0b1326;margin-bottom:10px;overflow:hidden}" +
      "details>summary{list-style:none;cursor:pointer;display:flex;gap:10px;align-items:center;padding:10px 12px}" +
      "details>summary::-webkit-details-marker{display:none}" +
      ".feature>summary .name{font-weight:700}.scenario>summary .name{font-weight:600}" +
      ".badge{font-size:10px;letter-spacing:.6px;padding:5px 8px;border-radius:999px;background:var(--chip);border:1px solid var(--line);color:var(--mut)}" +
      ".badge.ok{color:#bbf7d0;border-color:rgba(34,197,94,.35)}.badge.bad{color:#fecaca;border-color:rgba(239,68,68,.35)}.badge.warn{color:#fde68a;border-color:rgba(245,158,11,.35)}" +
      ".meta{padding:0 12px 10px;color:var(--mut);font-size:12px;border-top:1px solid rgba(34,48,79,.35)}" +
      ".steps{margin:0;padding:8px 12px 12px;list-style:none;border-top:1px solid rgba(34,48,79,.35)}" +
      ".step{display:flex;gap:10px;align-items:flex-start;padding:7px 0;border-bottom:1px dashed rgba(34,48,79,.35)}" +
      ".step:last-child{border-bottom:none}" +
      ".dot{width:10px;height:10px;border-radius:999px;margin-top:4px;background:var(--mut)}" +
      ".dot.ok{background:var(--ok)}.dot.bad{background:var(--bad)}.dot.warn{background:var(--warn)}" +
      ".text{flex:1;color:var(--txt);font-size:13px;line-height:1.35}" +
      ".dur{color:var(--mut);font-size:12px;white-space:nowrap;margin-left:8px}" +
      ".err{padding:8px 0 0;margin:0}" +
      "pre{margin:0;padding:10px 12px;background:#070c18;border:1px solid rgba(239,68,68,.25);border-radius:10px;overflow:auto;color:#fecaca;font-size:12px;line-height:1.35}" +
      "@media (max-width:980px){.cards{grid-template-columns:repeat(3,minmax(0,1fr))}.hint{display:none}}";

  private static final String JS =
      "const q=document.getElementById('q');const root=document.getElementById('content');" +
      "function norm(s){return (s||'').toLowerCase();}" +
      "q.addEventListener('input',()=>{const term=norm(q.value).trim();" +
      "for(const el of root.querySelectorAll('details')){" +
      "  const txt=norm(el.textContent);" +
      "  const show=!term||txt.includes(term);" +
      "  el.style.display=show?'':'none';" +
      "}" +
      "});";
}
