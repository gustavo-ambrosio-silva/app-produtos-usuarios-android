# ATT 1.5 — Gerenciamento de usuários e produtos (Android)

Aplicativo Android nativo (Java + XML) para cadastrar, consultar, alterar e excluir **usuários** e **produtos**. Os dados ficam em um banco SQLite local, armazenado no próprio aparelho, sem dependência de servidor ou de conexão com a internet.

## Telas

Capturas do aplicativo em execução em aparelho Android. Na consulta de usuários, o CPF e o telefone foram ocultados.

<table>
<tr>
<td align="center" valign="top"><img src="docs/capturas/tela-inicial.jpg" width="200" alt="Tela inicial"><br><sub>Tela inicial</sub></td>
<td align="center" valign="top"><img src="docs/capturas/menu.jpg" width="200" alt="Menu de navegação"><br><sub>Menu de navegação</sub></td>
<td align="center" valign="top"><img src="docs/capturas/usuarios-consulta.jpg" width="200" alt="Consulta de usuários"><br><sub>Consulta de usuários</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/capturas/usuario-cadastro.jpg" width="200" alt="Cadastro de usuário"><br><sub>Cadastro de usuário</sub></td>
<td align="center" valign="top"><img src="docs/capturas/produtos-consulta.jpg" width="200" alt="Consulta de produtos"><br><sub>Consulta de produtos</sub></td>
<td align="center" valign="top"><img src="docs/capturas/produto-cadastro.jpg" width="200" alt="Cadastro de produto"><br><sub>Cadastro de produto</sub></td>
</tr>
</table>

## Funcionalidades

- **Usuários:** nome, idade, CPF, telefone e CEP.
- **Produtos:** nome, descrição, valor, tipo e setor.
- Cadastro, edição e exclusão (com confirmação) para as duas entidades.
- Consulta com listagem completa e pesquisa por nome ou por código, enquanto o texto é digitado, sem diferenciar maiúsculas e acentos.
- Máscaras de entrada para CPF, telefone (fixo e celular), CEP e valores monetários.
- Validação de CPF (dígitos verificadores), telefone, CEP, idade e valor antes de gravar.
- Operações de banco executadas fora da thread principal (`Tarefas`), com retorno na interface.

## Tecnologias

| Item | Detalhe |
|---|---|
| Linguagem | Java 8 (código) e XML (layouts) |
| Banco de dados | SQLite (`SQLiteOpenHelper`) |
| Interface | AppCompat, Material Components, ConstraintLayout |
| Build | Gradle (Kotlin DSL), Android Gradle Plugin 8.3.2 |
| Android | minSdk 25, targetSdk 34, compileSdk 34 |
| Testes | JUnit 4 (testes unitários das funções de máscara e validação, em `UtilTest`) |

## Estrutura

```
app/src/main/java/com/example/att15/
├─ model/      entidades Usuario e Produto
├─ data/       BancoHelper (esquema SQLite), repositórios e execução assíncrona (Tarefas)
├─ adapter/    adaptadores das listas
├─ util/       máscaras, formatação e validações (Util, MascaraTextWatcher)
└─ Tela*.java  telas de cadastro e consulta de usuários e produtos
```

## Como executar

1. Abrir o Android Studio e selecionar **File > Open**, escolhendo a pasta do projeto (a que contém `settings.gradle.kts`).
2. Aguardar a sincronização do Gradle (requer internet na primeira vez). O arquivo `local.properties` é criado automaticamente pelo Android Studio.
3. Selecionar um emulador (API 25 ou superior) ou conectar um aparelho com depuração USB.
4. Executar o módulo `app`.

Testes unitários: `./gradlew test`.
