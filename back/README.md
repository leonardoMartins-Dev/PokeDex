# Pokédex API — Spring Boot + MongoDB

Backend da Atividade 04. Substitui o `pokedex-data.json` da Atividade 03 por uma API REST
em Spring Boot, com os dados guardados no MongoDB.

```text
Script_Pokedex.sql  →  MongoDB  →  Spring Boot REST API  →  React + Vite
```

## Tecnologias

- Java 25+ (testado com JDK 27)
- Spring Boot 4.2 (Spring Web MVC, Spring Data MongoDB, Validation)
- MongoDB (Atlas ou local)
- Maven (o projeto já vem com o wrapper `mvnw`)

## Estrutura

```text
back/
├── README.md
└── pokedex/
    ├── pom.xml
    ├── .env.example                      ← modelo das variáveis de ambiente
    └── src/main/
        ├── resources/
        │   ├── application.yaml
        │   └── Script_Pokedex.sql        ← fonte dos dados
        └── java/com/example/pokedex/
            ├── model/        Pokemon, Stats, PokemonType, Type, Trainer
            ├── repository/   PokemonRepository, TypeRepository, TrainerRepository
            ├── service/      PokemonService, TypeService, TrainerService, PokedexService
            ├── controller/   PokemonController, TypeController, TrainerController, PokedexController
            ├── dto/          PokemonRequest, TypeRef, PokedexResponse
            ├── exception/    tratamento de erros (404, 400, 409)
            ├── config/       CORS para o front-end
            └── seed/         SqlScriptParser + DataSeeder (importação do script)
```

## Modelagem: de SQL para MongoDB

O `Script_Pokedex.sql` tem 5 tabelas. No MongoDB elas viram 3 coleções:

| SQL | MongoDB |
| --- | --- |
| `Types` | coleção `types` |
| `Pokemon` + `Rel_Pokemon_Type` | coleção `pokemons`, com os tipos **embutidos** em cada documento |
| `Trainers` + `Rel_Trainer_Pokemon` | coleção `trainers`, com a lista de IDs dos Pokémon do time (**referência**) |

Os tipos ficam embutidos no Pokémon porque são poucos, quase nunca mudam e sempre aparecem junto
com ele: um único documento já tem tudo o que a tela precisa, sem "JOIN". Já o time do treinador
guarda só os IDs, porque o Pokémon existe por conta própria e pode ser editado ou excluído
(ao excluir um Pokémon, ele também sai dos times).

O formato dos documentos é o mesmo do `pokedex-data.json` da Atividade 03:

```json
// pokemons
{
  "_id": 25,
  "name": "Pikachu",
  "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
  "types": [ { "id": 5, "name": "Electric" } ]
}

// types
{ "_id": 5, "name": "Electric" }

// trainers
{ "_id": 1, "name": "Ash", "badges": 9, "pokemonIds": [25, 3, 6, 9, 131, 143] }
```

### Importação automática

Ao iniciar, o `DataSeeder` lê o `Script_Pokedex.sql`, converte os `INSERT`s em documentos e grava
nas 3 coleções. A importação só acontece quando a coleção `pokemons` está vazia, para não apagar
o que foi cadastrado ou editado pela API. Para importar tudo de novo, inicie com
`POKEDEX_SEED_RESET=true` (veja abaixo).

Não é preciso MySQL nem rodar o script em outro banco.

## 🔐 Configurando o MongoDB

As credenciais **não** ficam no código. A aplicação lê a variável de ambiente `MONGODB_URI`
(ou um arquivo `.env`, que está no `.gitignore`).

### Opção 1: MongoDB Atlas (recomendado)

1. Crie uma conta em <https://www.mongodb.com/cloud/atlas> e um cluster gratuito (M0).
2. Em **Database Access**, crie um usuário e uma senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a connection string, algo como
   `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/`.
5. Na pasta `back/pokedex`, copie o modelo e preencha:

   ```bash
   cp .env.example .env
   ```

   ```properties
   MONGODB_URI=mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/pokedex?retryWrites=true&w=majority
   MONGODB_DATABASE=pokedex
   ```

   Se a senha tiver caracteres especiais (`@`, `:`, `/`, `#`...), use a versão codificada para URL
   (ex.: `@` → `%40`).

### Opção 2: MongoDB local

Com o MongoDB rodando em `localhost:27017`, não é preciso configurar nada: sem `MONGODB_URI`
a aplicação usa `mongodb://localhost:27017/pokedex`.

### Variáveis disponíveis

| Variável | Padrão | Para que serve |
| --- | --- | --- |
| `MONGODB_URI` | `mongodb://localhost:27017/pokedex` | conexão com o MongoDB |
| `MONGODB_DATABASE` | `pokedex` | nome do banco |
| `PORT` | `8080` | porta da API |
| `POKEDEX_SEED_RESET` | `false` | `true` apaga as coleções e importa o script de novo |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | endereços do front que podem chamar a API |

Em vez do `.env`, também dá para definir as variáveis no terminal:

```powershell
# PowerShell
$env:MONGODB_URI = "mongodb+srv://..."
```

```bash
# Bash
export MONGODB_URI="mongodb+srv://..."
```

## ▶️ Executando o backend

```bash
cd back/pokedex
./mvnw spring-boot:run        # Linux/macOS/Git Bash
mvnw.cmd spring-boot:run      # Windows (cmd/PowerShell)
```

A API sobe em <http://localhost:8080>. Na primeira execução aparece no log:

```text
Script_Pokedex.sql importado: 18 tipos, 151 Pokémon, 12 treinadores
```

Para rodar os testes: `./mvnw test`.

## ▶️ Executando o frontend

```bash
cd front/pokedex
npm install
npm run dev
```

O front roda em <http://localhost:5173>, que já está liberado no CORS da API.

## 🌐 Endpoints

### Pokémon (obrigatórios)

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/api/pokemons` | Lista todos os Pokémon |
| `GET` | `/api/pokemons/{id}` | Busca um Pokémon pelo ID |
| `POST` | `/api/pokemons` | Cadastra um Pokémon |
| `PUT` | `/api/pokemons/{id}` | Atualiza um Pokémon |
| `DELETE` | `/api/pokemons/{id}` | Remove um Pokémon (e o tira dos times dos treinadores) |

### Extras (desafio opcional)

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/api/pokemons?name=char` | Busca por nome (parte do nome, sem diferenciar maiúsculas) |
| `GET` | `/api/pokemons?type=Fire` | Filtro por tipo (nome ou ID, ex.: `type=2`) |
| `GET` | `/api/pokemons?name=char&type=Fire` | Nome e tipo juntos |
| `GET` | `/api/types` | Lista os tipos |
| `GET` | `/api/types/{tipo}/pokemons` | Pokémon de um tipo (ex.: `/api/types/Water/pokemons`) |
| `GET` | `/api/trainers` | Lista os treinadores |
| `GET` | `/api/trainers/{id}` | Busca um treinador |
| `GET` | `/api/trainers/{id}/pokemons` | Time completo do treinador |
| `GET` | `/api/pokedex` | Tudo de uma vez (`types`, `pokemon`, `trainers`), no formato do antigo `pokedex-data.json` |

### Corpo do POST / PUT

```json
{
  "id": 152,
  "name": "Chikorita",
  "stats": { "hp": 45, "attack": 49, "defense": 65, "specialAttack": 49, "specialDefense": 65, "speed": 45 },
  "types": [ { "name": "Grass" } ]
}
```

- `id` é opcional no POST: sem ele, a API usa o maior ID + 1. No PUT o ID vem da URL.
- Os tipos podem ser enviados por nome (`{ "name": "Grass" }`) ou por ID (`{ "id": 4 }`); a API
  completa com os dados da coleção `types`. Máximo de 2 tipos; a lista pode ser vazia.
- Atributos: inteiros de 1 a 255, todos obrigatórios.

### Respostas

| Situação | Status |
| --- | --- |
| Sucesso (GET/PUT) | `200 OK` |
| Cadastrado (POST) | `201 Created` (com header `Location`) |
| Excluído (DELETE) | `204 No Content` |
| Dados inválidos / tipo inexistente | `400 Bad Request` |
| Pokémon, tipo ou treinador não encontrado | `404 Not Found` |
| POST com ID que já existe | `409 Conflict` |

Exemplo de erro:

```json
{
  "timestamp": "2026-11-26T21:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Dados inválidos",
  "fields": { "stats.hp": "deve ser maior que ou igual à 1" }
}
```

(O texto das mensagens de validação segue o idioma do sistema.)

### Testando com curl

```bash
# Listar e buscar
curl http://localhost:8080/api/pokemons
curl http://localhost:8080/api/pokemons/25
curl "http://localhost:8080/api/pokemons?name=saur&type=Grass"

# Cadastrar
curl -X POST http://localhost:8080/api/pokemons -H "Content-Type: application/json" \
  -d '{"name":"Chikorita","stats":{"hp":45,"attack":49,"defense":65,"specialAttack":49,"specialDefense":65,"speed":45},"types":[{"name":"Grass"}]}'

# Editar
curl -X PUT http://localhost:8080/api/pokemons/152 -H "Content-Type: application/json" \
  -d '{"name":"Chikorita","stats":{"hp":50,"attack":49,"defense":65,"specialAttack":49,"specialDefense":65,"speed":45},"types":[{"id":4}]}'

# Excluir
curl -X DELETE http://localhost:8080/api/pokemons/152
```

## Integração com o front-end

A API devolve os dados no mesmo formato do antigo `pokedex-data.json`, então o front
([`../front/pokedex`](../front/pokedex)) trocou o `import` do JSON por chamadas à API, em
`src/services/api.js`:

| Ação no site | Requisição |
| --- | --- |
| Abrir a página | `GET /api/pokedex` (tipos, Pokémon e treinadores) |
| Abrir a Pokédex de um Pokémon | `GET /api/pokemons/{id}` |
| **+ Novo Pokémon** → Cadastrar | `POST /api/pokemons` |
| **Editar** → Salvar alterações | `PUT /api/pokemons/{id}` |
| **Excluir** → confirmar | `DELETE /api/pokemons/{id}` |
