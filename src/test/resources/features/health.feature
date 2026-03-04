# language: pt
Funcionalidade: Status da aplicação (Petstore)

  Cenário: Validar disponibilidade via inventário
    Quando eu faço GET em "/store/inventory"
    Então o status code deve ser 200
    E o response deve ser um objeto JSON
