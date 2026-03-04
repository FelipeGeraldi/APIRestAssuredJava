# Swagger UI (local)

Este diretório contém uma página estática (`index.html`) que abre o **Swagger UI** e carrega a especificação do arquivo `openapi.yaml`.

## Como abrir

Por segurança do navegador, é recomendado servir os arquivos via HTTP (não abrir direto com `file://`).

1) Na raiz do projeto, suba um servidor estático (exemplo com Python):

```bash
python -m http.server 8080
```

2) Abra no navegador:

- `http://localhost:8080/swagger-ui/`

