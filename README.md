# 💾 Pokédex Full Stack — React + Spring Boot + MongoDB

Atividade 04 de Desenvolvimento e Integração de Aplicações Web.

A Pokédex da **Atividade 03** (React + Vite) deixou de ler o arquivo `pokedex-data.json` e passou a
consumir uma **API REST em Spring Boot**, com os dados do `Script_Pokedex.sql` guardados no **MongoDB**.

```text
Script_Pokedex.sql
        ↓  (importado automaticamente na 1ª execução)
     MongoDB  (coleções pokemons, types e trainers)
        ↓
Spring Boot REST API  (http://localhost:8080/api)
        ↓
   React + Vite  (http://localhost:5173)
```

## 📁 Organização do repositório

```text
PokeDex/
├── README.md                     ← este arquivo
├── back/                         ← backend Spring Boot
│   ├── README.md                 ← detalhes da API, modelagem e MongoDB
│   └── pokedex/
│       ├── pom.xml
│       ├── .env.example          ← modelo da configuração do MongoDB
│       └── src/main/
│           ├── java/com/example/pokedex/   (model, repository, service, controller...)
│           └── resources/
│               ├── application.yaml
│               └── Script_Pokedex.sql      ← fonte dos dados
└── front/                        ← frontend React + Vite (Atividade 03 integrada)
    ├── README.md                 ← detalhes da interface
    └── pokedex/
        ├── package.json
        └── src/services/api.js   ← chamadas à API
```

O `Script_Pokedex.sql` está em [`back/pokedex/src/main/resources/Script_Pokedex.sql`](back/pokedex/src/main/resources/Script_Pokedex.sql).

## ✅ Requisitos atendidos

| Requisito | Onde |
| --- | --- |
| Reutilizar a Pokédex da Atividade 03 | [`front/`](front): a mesma interface, com busca, filtro por tipo, detalhes e atributos |
| Usar o `Script_Pokedex.sql` como fonte dos dados | O `DataSeeder` lê o script e popula o MongoDB na primeira execução |
| Backend com Spring Boot (Web + Data MongoDB) | [`back/pokedex`](back/pokedex) |
| Controller, Service, Repository e Model | Pacotes `controller`, `service`, `repository` e `model` |
| Coleção `pokemons` (+ `types` e `trainers`) | Veja a modelagem abaixo |
| Endpoints `GET`, `GET /{id}`, `POST`, `PUT`, `DELETE` em `/api/pokemons` | `PokemonController` |
| React consumindo a API em vez do JSON | `front/pokedex/src/services/api.js` e `App.jsx` (o `pokedex-data.json` foi removido) |
| Cadastrar, editar e excluir pela interface | Botão **+ Novo Pokémon** e botões **Editar** / **Excluir** na Pokédex aberta |
| Credenciais fora do GitHub | Variável `MONGODB_URI` / arquivo `.env` (no `.gitignore`) |

**Desafios opcionais feitos:**
- 🧬 consulta por tipo: `/api/pokemons?type=Fire` e `/api/types/Fire/pokemons`
- 🔎 busca por nome: `/api/pokemons?name=char`
- 🧑‍🚀 treinadores persistidos no MongoDB
- 🔗 relação entre treinadores e Pokémon: `/api/trainers/{id}/pokemons`. Ao excluir um Pokémon, ele também sai dos times.

## 🗄️ Modelagem no MongoDB

As 5 tabelas do script viram 3 coleções:

| SQL | MongoDB |
| --- | --- |
| `Types` | `types` |
| `Pokemon` + `Rel_Pokemon_Type` | `pokemons`, com os tipos **embutidos** no documento |
| `Trainers` + `Rel_Trainer_Pokemon` | `trainers`, com a lista de IDs dos Pokémon (**referência**) |

```json
{
  "_id": 25,
  "name": "Pikachu",
  "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
  "types": [ { "id": 5, "name": "Electric" } ]
}
```

O porquê de cada escolha está no [README do backend](back/README.md#modelagem-de-sql-para-mongodb).

## 🔐 1. Configurar o MongoDB

Pré-requisito: um cluster gratuito no **MongoDB Atlas**. Passo a passo resumido:

1. Crie a conta em <https://www.mongodb.com/cloud/atlas> e um cluster **M0 (Free)**.
2. **Database Access**: crie um usuário e uma senha (de preferência só com letras e números).
3. **Network Access**: libere o seu IP, ou `0.0.0.0/0` para testes.
4. **Connect → Drivers**: copie a connection string.
5. Crie o arquivo `back/pokedex/.env` a partir do modelo:

   ```bash
   cd back/pokedex
   cp .env.example .env      # no Windows: copy .env.example .env
   ```

   ```properties
   MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/pokedex?retryWrites=true&w=majority
   MONGODB_DATABASE=pokedex
   ```

O `.env` está no `.gitignore`, então **as credenciais não vão para o GitHub**.

> Sem o `.env`, a API usa um MongoDB local em `mongodb://localhost:27017/pokedex`.

## ☕ 2. Rodar o backend

Pré-requisito: **JDK 25 ou mais novo**. O Maven não precisa ser instalado, porque o projeto usa o wrapper `mvnw`.

```bash
cd back/pokedex
./mvnw spring-boot:run       # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run     # Windows (cmd / PowerShell)
```

Na primeira execução o banco é populado a partir do script, e o log mostra:

```text
Script_Pokedex.sql importado: 18 tipos, 151 Pokémon, 12 treinadores
```

Teste em <http://localhost:8080/api/pokemons>.

## ⚛️ 3. Rodar o frontend

Pré-requisito: **Node.js 20.19+ ou 22.12+**. Com o backend rodando, em outro terminal:

```bash
cd front/pokedex
npm install
npm run dev
```

Abra <http://localhost:5173>.

## 🌐 Endpoints

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/api/pokemons` | Lista todos os Pokémon (aceita `?name=` e `?type=`) |
| `GET` | `/api/pokemons/{id}` | Busca um Pokémon pelo ID |
| `POST` | `/api/pokemons` | Cadastra um Pokémon |
| `PUT` | `/api/pokemons/{id}` | Atualiza um Pokémon |
| `DELETE` | `/api/pokemons/{id}` | Remove um Pokémon |
| `GET` | `/api/types` | Lista os tipos |
| `GET` | `/api/types/{tipo}/pokemons` | Pokémon de um tipo |
| `GET` | `/api/trainers` | Lista os treinadores |
| `GET` | `/api/trainers/{id}` | Busca um treinador |
| `GET` | `/api/trainers/{id}/pokemons` | Time do treinador |
| `GET` | `/api/pokedex` | Tipos, Pokémon e treinadores de uma vez (usado pelo front) |

Exemplo de corpo para `POST` / `PUT`:

```json
{
  "name": "Chikorita",
  "stats": { "hp": 45, "attack": 49, "defense": 65, "specialAttack": 49, "specialDefense": 65, "speed": 45 },
  "types": [ { "name": "Grass" } ]
}
```

Os códigos de resposta, as validações e os exemplos com curl estão no [README do backend](back/README.md#-endpoints).
Os endpoints podem ser testados com Postman, Insomnia, Thunder Client ou curl.

## 👥 Integrantes

- Gabriel Mota Valério
- Leonardo Martins
