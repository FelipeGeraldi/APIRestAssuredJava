# language: pt
Funcionalidade: Usuários (Petstore)

  Cenário: POST /user - Criar usuário e GET /user/{username} - Buscar por nome
    Quando eu faço POST em "/user" com body:
      """
      {"username":"testuserpet","firstName":"Test","lastName":"User","email":"testuserpet@example.com","password":"pass123","phone":"11999999999","userStatus":0}
      """
    Então o status code deve ser 200
    Quando eu faço GET em "/user/testuserpet"
    Então o status code deve ser 200
    E o response deve respeitar o schema "user.json"
    E o campo "username" deve ser "testuserpet"

  Cenário: POST /user/createWithArray - Criar usuários com array
    Quando eu faço POST em "/user/createWithArray" com body:
      """
      [{"username":"userarr1","firstName":"A","lastName":"B","email":"a@b.com","password":"p1","userStatus":0},{"username":"userarr2","firstName":"C","lastName":"D","email":"c@d.com","password":"p2","userStatus":0}]
      """
    Então o status code deve ser 200 ou 201

  Cenário: POST /user/createWithList - Criar usuários com lista
    Quando eu faço POST em "/user/createWithList" com body:
      """
      [{"username":"userlist1","firstName":"X","lastName":"Y","email":"x@y.com","password":"p1","userStatus":0}]
      """
    Então o status code deve ser 200 ou 201
