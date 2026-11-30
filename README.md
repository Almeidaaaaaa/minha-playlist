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



