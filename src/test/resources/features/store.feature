# language: pt
Funcionalidade: Store (Petstore)

  Cenário: GET /store/inventory - Obter inventário
    Quando eu faço GET em "/store/inventory"
    Então o status code deve ser 200
    E o response deve ser um objeto JSON

  Cenário: POST /store/order - Criar pedido
    Quando eu faço POST em "/store/order" com body:
      """
      {"petId":1,"quantity":1,"shipDate":"2025-03-04T12:00:00.000Z","status":"placed","complete":false}
      """
    Então o status code deve ser 200
    E o response deve respeitar o schema "order.json"
    E o campo "id" deve existir

  Cenário: GET /store/order/{orderId} - Criar pedido e buscar pelo id
    Quando eu faço POST em "/store/order" com body:
      """
      {"petId":1,"quantity":1,"shipDate":"2025-03-04T12:00:00.000Z","status":"placed","complete":false}
      """
    Então o status code deve ser 200
    E guardo o campo "id" como orderId
    Quando eu faço GET do pedido guardado
    Então o status code deve ser 200
    E o response deve respeitar o schema "order.json"
