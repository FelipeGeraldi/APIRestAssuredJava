# language: pt
Funcionalidade: Pets (Petstore)

  Cenário: GET /pet/findByStatus - Buscar pets por status available
    Quando eu faço GET em "/pet/findByStatus?status=available"
    Então o status code deve ser 200
    E o response deve respeitar o schema "pets.json"
    E a lista "$" deve ter ao menos 1 item

  Cenário: GET /pet/findByStatus - Buscar pets por status pending
    Quando eu faço GET em "/pet/findByStatus?status=pending"
    Então o status code deve ser 200
    E o response deve respeitar o schema "pets.json"

  Cenário: GET /pet/findByStatus - Buscar pets por status sold
    Quando eu faço GET em "/pet/findByStatus?status=sold"
    Então o status code deve ser 200
    E o response deve respeitar o schema "pets.json"

  Cenário: GET /pet/findByTags - Buscar pets por tags
    Quando eu faço GET em "/pet/findByTags?tags=tag1,tag2"
    Então o status code deve ser 200
    E o response deve respeitar o schema "pets.json"

  Cenário: GET /pet/{petId} - Buscar pet por id existente
    Quando eu faço GET em "/pet/1"
    Então o status code deve ser 200
    E o response deve respeitar o schema "pet.json"
    E o campo "id" deve ser "1"

  Cenário: GET /pet/{petId} - Buscar pet por id inexistente
    Quando eu faço GET em "/pet/999999"
    Então o status code deve ser 404

  Cenário: POST /pet - Criar pet
    Quando eu faço POST em "/pet" com body:
      """
      {"name":"doggie","photoUrls":["https://example.com/photo.jpg"],"status":"available"}
      """
    Então o status code deve ser 200
    E o response deve respeitar o schema "pet.json"
    E o campo "id" deve existir

  Cenário: PUT /pet - Atualizar pet
    Quando eu faço PUT em "/pet" com body:
      """
      {"id":1,"name":"doggie-updated","photoUrls":["https://example.com/photo.jpg"],"status":"available"}
      """
    Então o status code deve ser 200
    E o response deve respeitar o schema "pet.json"
    E o campo "name" deve ser "doggie-updated"

  Cenário: POST /pet/{petId} - Atualizar pet com form
    Quando eu faço POST em "/pet/1" com form name "Rex" e status "pending"
    Então o status code deve ser 200 ou 405

  Cenário: POST /pet/{petId}/uploadImage - Upload de imagem
    Quando eu faço POST em "/pet/1/uploadImage" com multipart metadata "test-metadata"
    Então o status code deve ser 200
    E o response deve respeitar o schema "api-response.json"
