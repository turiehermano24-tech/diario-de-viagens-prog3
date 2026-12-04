# 📔 Diário de Viagens

Aplicativo Android desenvolvido em **Java** para a disciplina de **Programação III** da **UEMG — Passos**.

O app permite registrar os lugares visitados, guardando **foto**, **localização GPS**, **data** e **observações** de cada viagem.

> 🚧 Projeto em desenvolvimento — cada etapa é commitada separadamente.

---

## ✨ Funcionalidades planejadas

- [x] Tela inicial com estado vazio
- [x] Banco **SQLite** com `Model` + `DAO` (salvar, alterar, deletar, listar e buscar)
- [x] Listagem das viagens na tela inicial com adapter customizado
- [x] Formulário de cadastro/edição com validação e `DatePickerDialog`
- [x] Foto tirada pela **câmera** do aparelho (`FileProvider`)
- [x] Captura da **localização atual** com `LocationManager`
- [x] Mapa com marcadores usando **osmdroid** e internet
- [x] Tela de detalhes com foto, data, local e observações
- [x] Edição e exclusão de viagens com confirmação

## 🛠️ Tecnologias

| Item | Versão |
|---|---|
| Linguagem | Java 11 |
| Android mínimo | API 23 (Android 6.0) |
| Compile / Target SDK | 36 |
| Interface | AppCompat + Material 3 |
| Banco local | SQLite (`SQLiteOpenHelper` + DAO) |
| Mapa | osmdroid 6.1.10 |
| Build | Gradle 9.6.0 + AGP 9.5.1 |

> ℹ️ O SDK e a versão do Android seguem os projetos da disciplina (`compileSdk 36`, `minSdk 23`, `targetSdk 36`). O AGP/Gradle foram atualizados apenas para serem compatíveis com o Android Studio 2026.2 instalado no ambiente.

## ▶️ Como executar

1. Abra a pasta do projeto no **Android Studio**.
2. Aguarde o *Gradle Sync*.
3. Selecione um emulador ou celular com depuração USB.
4. Clique em **Run** (`Shift + F10`).

Ou pela linha de comando:

```bash
./gradlew assembleDebug
```

## 🔐 Permissões

| Permissão | Uso |
|---|---|
| `CAMERA` | Tirar a foto da viagem |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Obter a localização atual |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Baixar os tiles do mapa osmdroid |

As fotos são salvas em `getExternalFilesDir("midias")` e compartilhadas com a câmera via `FileProvider`.

## 🗺️ Mapa

O botão **Ver mapa** abre a `MapActivity`, que usa osmdroid com os tiles do OpenStreetMap. Cada viagem com latitude/longitude cadastrada vira um marcador; ao tocar no marcador aparecem título, local e data. O mapa enquadra automaticamente todos os pontos e exige conexão com a internet na primeira carga (depois os tiles ficam em cache).

## 📄 Detalhes, edição e exclusão

Tocar em uma viagem da lista abre a `DetalhesActivity`, com foto, título, local, data, coordenadas e observações. O botão **Editar** reutiliza a `ViagemActivity` no modo de edição; o botão **Excluir** pede confirmação em um `AlertDialog` e remove o registro do SQLite e a foto do armazenamento. Ao voltar para a lista, ela é recarregada automaticamente.

## 🗃️ Banco de dados

Banco `diariodeviagens`, tabela `viagens`:

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | INTEGER PK AUTOINCREMENT | Identificador |
| `titulo` | TEXT NOT NULL | Título da viagem |
| `local` | TEXT | Nome do lugar |
| `data` | TEXT NOT NULL | Data da visita |
| `observacoes` | TEXT | Anotações livres |
| `latitude` | REAL NOT NULL DEFAULT 0 | Latitude do GPS |
| `longitude` | REAL NOT NULL DEFAULT 0 | Longitude do GPS |
| `caminho_foto` | TEXT | Caminho da foto salva |

## 📦 Estrutura

```
app/src/main/
├── java/br/edu/uemg/diariodeviagens/
│   ├── MainActivity.java
│   ├── ViagemActivity.java
│   ├── DetalhesActivity.java
│   ├── MapActivity.java
│   ├── Adapter/ViagemAdapter.java
│   ├── Model/Viagem.java
│   └── DAO/ViagemDAO.java
└── res/
    ├── layout/activity_main.xml
    ├── layout/activity_viagem.xml
    ├── layout/activity_detalhes.xml
    ├── layout/activity_mapa.xml
    ├── layout/item_viagem.xml
    ├── values/...
    └── ...
```

## 👤 Autor

Projeto individual — **Turie** · Sistemas de Informação · UEMG Passos.
