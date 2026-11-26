# 💾 Atividade 04 - Pokédex com Spring Boot + MongoDB

Pokédex Full Stack desenvolvida para a disciplina **Desenvolvimento e Integração de Aplicações Web (DIAW)** — PUC Minas.

O frontend em **React + Vite** deixou de usar o `pokedex-data.json` e passou a consumir uma **API REST em Spring Boot**, que guarda os dados no **MongoDB**. Os dados vêm do `Script_Pokedex.sql`, convertidos do modelo relacional para documentos.

```text
Script_Pokedex.sql  →  MongoDB  →  Spring Boot REST API  →  React + Vite
```

## 👥 Dupla

- Lucas Silva Borges
- Arthur Monserrat

---

## 📁 Estrutura

```text
Atividade 4/
├── backend/                         # API REST (Spring Boot + Spring Data MongoDB)
│   ├── src/main/java/br/pucminas/diaw/pokedex/
│   │   ├── controller/              # PokemonController, PokemonTypeController, TrainerController
│   │   ├── service/                 # Regras de negócio
│   │   ├── repository/              # Interfaces MongoRepository
│   │   ├── model/                   # Documentos: Pokemon, PokemonType, Trainer
│   │   ├── dto/                     # Respostas da API (treinador com Pokémon, erros)
│   │   ├── exception/               # Tratamento global de erros (404, 409, 400)
│   │   └── config/                  # CORS + carga inicial a partir do Script_Pokedex.sql
│   ├── src/main/resources/application.properties
│   ├── src/test/                    # Testes da API com MongoDB em memória
│   ├── .env.example                 # Modelo das variáveis de ambiente
│   └── pom.xml
│
├── frontend/                        # Pokédex em React + Vite
│   ├── src/
│   │   ├── components/              # Header, SearchBar, Filters, PokemonList, PokemonCard,
│   │   │                            # PokemonDetails, PokemonForm, TrainerList, ...
│   │   ├── css/                     # Estilos de cada componente
│   │   ├── hooks/usePokedex.js      # Estado + chamadas de CRUD
│   │   ├── services/api.js          # Comunicação com a API (fetch)
│   │   ├── utils/pokemon.js         # Cores dos tipos, atributos, imagens
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── .env.example
│   └── package.json
│
├── Script_Pokedex.sql               # Fonte dos dados
└── README.md
```

---

## 🗄️ Modelagem no MongoDB

O script SQL tem 5 tabelas. No MongoDB elas viraram 3 coleções:

| Modelo relacional (SQL) | MongoDB | Como ficou |
| --- | --- | --- |
| `Pokemon` + `Rel_Pokemon_Type` + `Types` | `pokemons` | Os tipos ficam **embutidos** no documento, como lista de nomes |
| `Types` | `types` | Lista de tipos válidos (usada para validar e para o filtro) |
| `Trainers` + `Rel_Trainer_Pokemon` | `trainers` | Cada treinador guarda uma lista de **referências** (`pokemonIds`) |

**pokemons**
```json
{
  "_id": 25,
  "name": "Pikachu",
  "hp": 35,
  "attack": 55,
  "defense": 30,
  "specialAttack": 50,
  "specialDefense": 40,
  "speed": 90,
  "types": ["Electric"]
}
```

**trainers**
```json
{ "_id": 1, "name": "Ash", "badges": 9, "pokemonIds": [25, 3, 6, 9, 131, 143] }
```

**types**
```json
{ "_id": 5, "name": "Electric" }
```

Por que essa modelagem:
- Os tipos são **embutidos** porque sempre aparecem junto com o Pokémon e são poucos (no máximo 2). Assim, uma única leitura já traz tudo, sem precisar de JOIN.
- Os treinadores **referenciam** os Pokémon pelo ID porque um mesmo Pokémon pode estar em vários treinadores e pode ser editado. Se ficasse uma cópia dentro do treinador, ela ficaria desatualizada.

### Carga dos dados (Script_Pokedex.sql → MongoDB)

Não precisa de MySQL. Quando o backend inicia, a classe `DataSeeder` lê os `INSERT INTO` do `Script_Pokedex.sql` (com o `SqlScriptReader`), faz a conversão acima e grava no MongoDB.

- A carga só acontece nas coleções que estiverem **vazias**. Se você reiniciar a API, seus cadastros e edições continuam lá.
- Para recarregar os dados originais, apague as coleções no Atlas e reinicie o backend.
- O Mew (#151) não tem tipo no script. Por isso ele recebeu o tipo `Typeless`, que existe na tabela `Types`.

---

## 🌐 Endpoints da API

URL base: `http://localhost:8080/api`

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/api/pokemons` | Lista todos os Pokémon |
| `GET` | `/api/pokemons?name=pika` | Busca por nome (parcial, sem diferenciar maiúsculas) ⭐ |
| `GET` | `/api/pokemons?type=Fire` | Filtra por tipo ⭐ |
| `GET` | `/api/pokemons/{id}` | Busca um Pokémon pelo ID |
| `POST` | `/api/pokemons` | Cadastra um Pokémon |
| `PUT` | `/api/pokemons/{id}` | Atualiza um Pokémon |
| `DELETE` | `/api/pokemons/{id}` | Remove um Pokémon (e tira ele das equipes dos treinadores) |
| `GET` | `/api/types` | Lista os tipos ⭐ |
| `GET` | `/api/types/{nome}/pokemons` | Pokémon de um tipo ⭐ |
| `GET` | `/api/trainers` | Lista os treinadores com seus Pokémon ⭐ |
| `GET` | `/api/trainers/{id}` | Busca um treinador ⭐ |

⭐ = desafio opcional

### Exemplo de cadastro (POST `/api/pokemons`)

```json
{
  "name": "Pucmon",
  "hp": 60,
  "attack": 70,
  "defense": 55,
  "specialAttack": 80,
  "specialDefense": 60,
  "speed": 95,
  "types": ["Electric", "Steel"]
}
```

- O `id` é opcional. Sem ele, a API usa o próximo número livre (152, 153, ...).
- Os tipos precisam existir na coleção `types`. Maiúsculas e minúsculas não importam (`"fire"` vira `"Fire"`).
- Respostas de erro: `400` para dados inválidos (mostra o erro de cada campo), `404` quando o Pokémon não existe e `409` para ID ou nome repetido.

---

## 🔐 Configurando o MongoDB Atlas

1. Crie uma conta em <https://www.mongodb.com/cloud/atlas> e crie um cluster gratuito (**M0**).
2. Em **Database Access**, crie um usuário do banco com senha.
3. Em **Network Access**, clique em **Add IP Address** e libere o seu IP. Para facilitar nos testes, dá para usar `0.0.0.0/0`.
4. Em **Database → Connect → Drivers**, copie a *connection string*. Ela tem este formato:
   ```
   mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority
   ```
5. Na pasta `backend`, copie o `.env.example` para `.env` e cole a sua string. Coloque `/pokedex` antes do `?`:
   ```properties
   MONGODB_URI=mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/pokedex?retryWrites=true&w=majority
   MONGODB_DATABASE=pokedex
   ```

> ⚠️ O arquivo `.env` está no `.gitignore`, então **as credenciais não vão para o GitHub**. Só o `.env.example`, sem senha, é versionado.

Também dá para definir `MONGODB_URI` como variável de ambiente do sistema (ou nas *Run Configurations* da IDE) em vez de usar o `.env`. Sem nenhuma configuração, a API tenta usar um MongoDB local em `mongodb://localhost:27017/pokedex`.

---

## ▶️ Como executar

### Pré-requisitos
- Java 17 ou superior
- Node.js 20 ou superior
- MongoDB Atlas configurado (veja acima) ou MongoDB local

### 1. Backend (Spring Boot)

```bash
cd backend
./mvnw spring-boot:run        # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run      # Windows (CMD / PowerShell)
```

A API sobe em **http://localhost:8080**. Na primeira execução, o log mostra:

```
Coleção 'pokemons' populada com 151 documentos.
```

Para testar: <http://localhost:8080/api/pokemons/25>

> 💡 Rode o comando **dentro da pasta `backend`**, porque é lá que o `.env` é lido.

### 2. Frontend (React + Vite)

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Abra **http://localhost:5173** no navegador.

Se a API estiver em outro endereço, crie `frontend/.env` com:
```properties
VITE_API_URL=http://localhost:8080/api
```

### 3. Testes automatizados do backend (opcional)

```bash
cd backend
./mvnw test
```

Os testes sobem um MongoDB **em memória** (mongo-java-server). Eles não precisam do Atlas e testam a carga do script, as buscas e o CRUD completo.

---

## ⚛️ Funcionalidades do frontend

- 🔎 Pesquisa por **nome ou número** (atualiza enquanto você digita)
- 🧬 Filtro por **tipo** (botões com a cor de cada tipo)
- 📄 **Detalhes** em modal, com barras de atributos, total, treinadores que possuem o Pokémon e navegação ‹ ›
- ➕ **Cadastrar**, ✏️ **editar** e 🗑️ **excluir** Pokémon (formulário com validação; tudo salvo no MongoDB pela API)
- 🧑‍🚀 Aba de **Treinadores**, com insígnias e equipe
- 📊 Ordenação por número, nome, atributos ou total
- 🎲 Pokémon aleatório
- 🌙 Tema escuro e claro
- 📱 Layout responsivo (desktop, tablet e celular)
- ⚠️ Mensagens de carregamento, de erro de conexão com a API e de "nenhum Pokémon encontrado"

### 🖼️ Imagens

As imagens dos 151 Pokémon vêm do repositório público da **PokéAPI**:
`https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/{id}.png`

Pokémon cadastrados pelo usuário (ou imagens que não carregarem) aparecem com uma Pokébola.

---

## 🛠️ Tecnologias

- **Backend:** Java 17, Spring Boot 3.5, Spring Web, Spring Data MongoDB, Bean Validation
- **Banco:** MongoDB (Atlas)
- **Frontend:** React 19, Vite
- **Testes:** JUnit 5, MockMvc, mongo-java-server
