package br.com.petstore.qe.report;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.anchorlink.AnchorLinkExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ReadmePdfGenerator {
  private ReadmePdfGenerator() {}

  public static void main(String[] args) throws Exception {
    if (args.length < 2) {
      System.err.println("Usage: ReadmePdfGenerator <README.md> <README.pdf>");
      System.exit(2);
    }

    Path mdPath = Path.of(args[0]).toAbsolutePath().normalize();
    Path pdfPath = Path.of(args[1]).toAbsolutePath().normalize();

    if (!Files.exists(mdPath)) {
      System.err.println("README.md não encontrado: " + mdPath);
      System.exit(3);
    }

    String markdown = Files.readString(mdPath, StandardCharsets.UTF_8);
    String htmlBody = markdownToHtml(markdown);

    String ts = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss xxx"));
    String html = wrapHtml(htmlBody, ts);

    Files.createDirectories(pdfPath.getParent());
    try (OutputStream os = Files.newOutputStream(pdfPath)) {
      PdfRendererBuilder builder = new PdfRendererBuilder();
      builder.useFastMode();
      builder.withHtmlContent(html, mdPath.getParent().toUri().toString());
      builder.toStream(os);
      builder.run();
    }

    System.out.println("README.pdf gerado em: " + pdfPath);
  }

  private static String markdownToHtml(String markdown) {
    MutableDataSet options = new MutableDataSet();
    options.set(Parser.EXTENSIONS, List.of(
        TablesExtension.create(),
        StrikethroughExtension.create(),
        AutolinkExtension.create(),
        AnchorLinkExtension.create()
    ));

    Parser parser = Parser.builder(options).build();
    HtmlRenderer renderer = HtmlRenderer.builder(options).build();
    return renderer.render(parser.parse(markdown));
  }

  private static String wrapHtml(String body, String generatedAt) {
    // openhtmltopdf parseia melhor XHTML válido do que HTML "solto".
    return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
        + "<!DOCTYPE html>\n"
        + "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"pt-BR\">\n"
        + "<head>\n"
        + "  <meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\" />\n"
        + "  <title>README</title>\n"
        + "  <style type=\"text/css\">\n"
        + css()
        + "  </style>\n"
        + "</head>\n"
        + "<body>\n"
        + "  <div class=\"top\">\n"
        + "    <div class=\"h1\">README</div>\n"
        + "    <div class=\"sub\">Gerado em " + escape(generatedAt) + "</div>\n"
        + "  </div>\n"
        + "  <div class=\"doc\">\n"
        + body
        + "  </div>\n"
        + "</body>\n"
        + "</html>\n";
  }

  private static String css() {
    return ""
        + "@page { size: A4; margin: 22mm 18mm; }\n"
        + "body { font-family: -apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, Arial, sans-serif; color: #111827; }\n"
        + ".top { padding-bottom: 10px; border-bottom: 1px solid #e5e7eb; margin-bottom: 16px; }\n"
        + ".h1 { font-size: 20px; font-weight: 800; letter-spacing: .2px; }\n"
        + ".sub { margin-top: 4px; font-size: 11px; color: #6b7280; }\n"
        + ".doc { font-size: 12px; line-height: 1.55; }\n"
        + "h1, h2, h3 { margin: 18px 0 8px; line-height: 1.25; }\n"
        + "h1 { font-size: 18px; }\n"
        + "h2 { font-size: 15px; border-bottom: 1px solid #f3f4f6; padding-bottom: 4px; }\n"
        + "h3 { font-size: 13px; }\n"
        + "p { margin: 8px 0; }\n"
        + "ul { margin: 6px 0 10px 18px; padding: 0; }\n"
        + "li { margin: 3px 0; }\n"
        + "code { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, \"Liberation Mono\", monospace; font-size: 11px; background: #f3f4f6; padding: 1px 4px; border-radius: 4px; }\n"
        + "pre { background: #0b1220; color: #e5e7eb; padding: 10px 12px; border-radius: 10px; overflow: hidden; }\n"
        + "pre code { background: transparent; color: inherit; padding: 0; }\n"
        + "a { color: #2563eb; text-decoration: none; }\n"
        + "a:hover { text-decoration: underline; }\n"
        + "table { width: 100%; border-collapse: collapse; margin: 10px 0 14px; }\n"
        + "th, td { border: 1px solid #e5e7eb; padding: 6px 8px; vertical-align: top; }\n"
        + "th { background: #f9fafb; font-weight: 700; }\n"
        + "blockquote { margin: 10px 0; padding: 8px 10px; border-left: 3px solid #e5e7eb; color: #374151; background: #fafafa; }\n";
  }

  private static String escape(String s) {
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }
}
