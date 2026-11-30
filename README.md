# 🎵 Minha Playlist — API REST com Spring Boot e MySQL

## 1. Tema escolhido

Um "mini Spotify pessoal": uma API para cadastrar **minhas artistas favoritas**
(Rihanna, Beyoncé, Whitney Houston, Michael Jackson, Bruno Mars...), os **álbuns** delas,
as **músicas** de cada álbum e montar **playlists** com as músicas que eu mais gosto.

## 2. Entidades e relacionamentos

| Entidade   | Tabela        | Atributos principais                              |
|------------|---------------|---------------------------------------------------|
| Artista    | `artistas`    | id, nome, paisOrigem, generoPrincipal             |
| Album      | `albuns`      | id, titulo, anoLancamento, **artista_id (FK)**    |
| Musica     | `musicas`     | id, titulo, duracaoSegundos, numeroFaixa, **album_id (FK)** |
| Playlist   | `playlists`   | id, nome, descricao                               |
| (junção)   | `playlist_musicas` | playlist_id, musica_id (criada automaticamente) |

Relacionamentos:
- **Artista 1 ─── N Album** (um artista tem vários álbuns)
- **Album 1 ─── N Musica** (um álbum tem várias músicas)
- **Playlist N ─── N Musica** (uma playlist tem várias músicas e uma música pode estar em várias playlists)

### Diagrama (DER)

```mermaid
erDiagram
    ARTISTA ||--o{ ALBUM : "possui"
    ALBUM ||--o{ MUSICA : "contém"
    PLAYLIST }o--o{ MUSICA : "reúne"

    ARTISTA {
        bigint id PK
        varchar nome
        varchar pais_origem
        varchar genero_principal
    }
    ALBUM {
        bigint id PK
        varchar titulo
        int ano_lancamento
        bigint artista_id FK
    }
    MUSICA {
        bigint id PK
        varchar titulo
        int duracao_segundos
        int numero_faixa
        bigint album_id FK
    }
    PLAYLIST {
        bigint id PK
        varchar nome
        varchar descricao
    }
```

(Cole o bloco acima em https://mermaid.live para gerar a imagem do diagrama para a entrega.)

## 3. Organização em camadas

```
src/main/java/com/minhaplaylist/
  controller/   -> recebe as requisições HTTP (GET, POST, PUT, DELETE)
  service/      -> regras de negócio
  repository/   -> conversa com o banco (Spring Data JPA)
  model/        -> entidades (classes mapeadas para tabelas)
  exception/    -> tratamento de erros em JSON
```

Fluxo de uma requisição:
`Postman → Controller → Service → Repository → MySQL` e a resposta volta pelo mesmo caminho.

## 4. Como rodar (passo a passo)

### 4.1 O que instalar
1. **JDK 17 ou superior** (confira com `java -version`).
2. **MySQL Server** (e, se quiser, o MySQL Workbench para ver as tabelas).
3. Uma IDE: **IntelliJ IDEA Community** (recomendo), Eclipse/STS ou VS Code com Extension Pack for Java.
   A IDE já traz o Maven embutido, então você não precisa instalar o Maven separado.
4. **Postman** ou **Insomnia** para testar.

### 4.2 Configurar o banco
Abra `src/main/resources/application.properties` e troque `SUA_SENHA_AQUI` pela senha do seu MySQL
(e o `username`, se não for `root`).
O banco `minha_playlist` e as tabelas são **criados automaticamente** na primeira execução
(por causa de `createDatabaseIfNotExist=true` e `ddl-auto=update`).
Os dados **permanecem** salvos quando você fecha a aplicação.

### 4.3 Executar
- Abra a pasta do projeto na IDE (ela vai baixar as dependências do `pom.xml` sozinha — pode demorar na 1ª vez).
- Execute a classe `MinhaPlaylistApplication` (botão ▶ ao lado do `main`).
- Quando aparecer `Started MinhaPlaylistApplication` no console, a API está em `http://localhost:8080`.

Pelo terminal (se tiver Maven instalado): `mvn spring-boot:run`

## 5. Endpoints

| Recurso   | GET (consulta) | POST (cadastro) | PUT (atualização) | DELETE (exclusão) |
|-----------|----------------|-----------------|-------------------|-------------------|
| Artistas  | `/artistas`, `/artistas/{id}` | `/artistas` | `/artistas/{id}` | `/artistas/{id}` |
| Álbuns    | `/albuns`, `/albuns/{id}`, `/albuns/artista/{artistaId}` | `/albuns` | `/albuns/{id}` | `/albuns/{id}` |
| Músicas   | `/musicas`, `/musicas/{id}`, `/musicas/album/{albumId}` | `/musicas` | `/musicas/{id}` | `/musicas/{id}` |
| Playlists | `/playlists`, `/playlists/{id}` | `/playlists` | `/playlists/{id}` | `/playlists/{id}` |
| Músicas na playlist | — | `POST /playlists/{id}/musicas/{musicaId}` | — | `DELETE /playlists/{id}/musicas/{musicaId}` |

## 6. Roteiro de testes (siga nesta ordem — as dependências importam!)

Em todos os POST/PUT: método `POST`/`PUT`, aba **Body → raw → JSON**.

**1) Criar artista** — `POST http://localhost:8080/artistas`
```json
{ "nome": "Rihanna", "paisOrigem": "Barbados", "generoPrincipal": "Pop/R&B" }
```
Resposta (201) traz o `id` gerado (provavelmente 1). Crie também:
```json
{ "nome": "Beyoncé", "paisOrigem": "Estados Unidos", "generoPrincipal": "R&B" }
```
```json
{ "nome": "Michael Jackson", "paisOrigem": "Estados Unidos", "generoPrincipal": "Pop" }
```

**2) Criar álbum** (usa o id do artista) — `POST http://localhost:8080/albuns`
```json
{ "titulo": "Anti", "anoLancamento": 2016, "artista": { "id": 1 } }
```

**3) Criar música** (usa o id do álbum) — `POST http://localhost:8080/musicas`
```json
{ "titulo": "Needed Me", "duracaoSegundos": 191, "numeroFaixa": 4, "album": { "id": 1 } }
```

**4) Criar playlist** — `POST http://localhost:8080/playlists`
```json
{ "nome": "Treino", "descricao": "Músicas para animar a academia" }
```

**5) Colocar a música na playlist** — `POST http://localhost:8080/playlists/1/musicas/1` (sem body)

**6) Consultas (GET)**
- `GET http://localhost:8080/playlists/1` → playlist com suas músicas
- `GET http://localhost:8080/albuns/artista/1` → álbuns da Rihanna
- `GET http://localhost:8080/musicas/album/1` → faixas do álbum

**7) Atualizar (PUT)** — `PUT http://localhost:8080/artistas/1`
```json
{ "nome": "Rihanna", "paisOrigem": "Barbados", "generoPrincipal": "Pop" }
```

**8) Excluir (DELETE)**
- `DELETE http://localhost:8080/playlists/1/musicas/1` → tira a música da playlist
- `DELETE http://localhost:8080/musicas/1` → 204 (sucesso, sem conteúdo)
- `DELETE http://localhost:8080/albuns/1` → 204
- `DELETE http://localhost:8080/artistas/1` → 204

Para mostrar as regras de negócio na apresentação, tente apagar um artista que ainda tem álbum:
retorna **409 Conflict** com a mensagem explicando o motivo.

## 7. Códigos HTTP que a API devolve

| Código | Significado | Quando acontece |
|--------|-------------|-----------------|
| 200 OK | deu certo | GET e PUT |
| 201 Created | criado | POST |
| 204 No Content | removido | DELETE |
| 400 Bad Request | dados inválidos | nome vazio, falta artista/álbum, duração ≤ 0 |
| 404 Not Found | não existe | id inexistente |
| 409 Conflict | conflito | apagar item com vínculos; música repetida na playlist |

## 8. O que significa cada anotação (cola para a apresentação)

| Anotação | Explicação simples |
|----------|--------------------|
| `@SpringBootApplication` | Liga o Spring Boot; ponto de partida do projeto |
| `@Entity` | Esta classe vira uma tabela no banco |
| `@Table(name="...")` | Define o nome da tabela |
| `@Id` | Marca a chave primária |
| `@GeneratedValue(IDENTITY)` | O MySQL gera o id sozinho (auto_increment) |
| `@Column` | Configura a coluna (obrigatória, tamanho...) |
| `@ManyToOne` | Muitos para um (vários álbuns → 1 artista); cria a chave estrangeira |
| `@OneToMany(mappedBy=...)` | Um para muitos; o outro lado é quem guarda a chave estrangeira |
| `@ManyToMany` + `@JoinTable` | Muitos para muitos; cria a tabela intermediária |
| `@JsonIgnore` | Não mostra esse campo no JSON (evita loop infinito) |
| `@NotBlank` / `@Valid` | Validação: o campo não pode ser vazio |
| `@Repository` / `JpaRepository` | Acesso ao banco pronto (findAll, save, delete...) |
| `@Service` | Marca a classe de regras de negócio |
| `@RestController` | Classe que responde requisições HTTP em JSON |
| `@RequestMapping` | Prefixo da URL do controller |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | Ligam cada método HTTP a um método Java |
| `@PathVariable` | Pega o valor da URL (o `{id}`) |
| `@RequestBody` | Converte o JSON recebido em objeto Java |
| `@Transactional` | Executa tudo como uma operação só no banco (ou tudo ou nada) |
| `@RestControllerAdvice` | Captura erros de todos os controllers e devolve mensagens amigáveis |

## 9. Problemas comuns

- **`Access denied for user 'root'`** → senha errada em `application.properties`.
- **`Communications link failure`** → MySQL não está rodando; inicie o serviço.
- **`Port 8080 already in use`** → feche o que usa a porta ou adicione `server.port=8081`.
- **Erro 404 ao criar álbum/música** → o artista/álbum com aquele id não existe; confira com um GET.
- **Erro `Unsupported class file major version`** → sua IDE está usando um JDK antigo; configure o JDK 17+.
