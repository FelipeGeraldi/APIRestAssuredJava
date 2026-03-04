# language: pt
Funcionalidade: Autenticação (User - Petstore)

  Cenário: GET /user/login - Realizar login e obter token
    Quando eu faço GET em "/user/login?username=user1&password=user1pass"
    Então o status code deve ser 200
    E o response deve respeitar o schema "login.json"

  Cenário: GET /user/logout - Encerrar sessão
    Quando eu faço GET em "/user/logout"
    Então o status code deve ser 200 ou 204
