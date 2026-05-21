# Saúde+

Sistema de gerenciamento de saúde pessoal desenvolvido em Java com PostgreSQL. Permite cadastrar pacientes, tratamentos, medicações e lembretes por meio de uma interface de linha de comando.

---

## Pré-requisitos

- **Java 11** ou superior
- **Apache Maven 3.6+**
- **PostgreSQL 12+**

---

## 1. Instalando o Java

1. Acesse [https://adoptium.net](https://adoptium.net) e baixe o JDK 11 (ou superior) para o seu sistema operacional.
2. Instale e certifique-se de que a variável de ambiente `JAVA_HOME` aponta para o diretório de instalação.
3. Verifique a instalação:
   ```bash
   java -version
   ```

---

## 2. Instalando o Maven

### Windows

1. Acesse [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi) e baixe o arquivo **Binary zip archive** (ex.: `apache-maven-3.x.x-bin.zip`).
2. Extraia o conteúdo para uma pasta de sua preferência (ex.: `C:\maven`).
3. Adicione `C:\maven\bin` à variável de ambiente `PATH`:
   - Pesquise **"Variáveis de Ambiente"** no menu Iniciar.
   - Em **Variáveis do Sistema**, edite `Path` e adicione o caminho `C:\maven\bin`.
4. Verifique a instalação abrindo um novo terminal:
   ```bash
   mvn -version
   ```

### Linux / macOS

```bash
# Linux (Debian/Ubuntu)
sudo apt install maven

# macOS (Homebrew)
brew install maven

# Verificar
mvn -version
```

---

## 3. Instalando e configurando o PostgreSQL

1. Baixe e instale o PostgreSQL em [https://www.postgresql.org/download](https://www.postgresql.org/download).
2. Após a instalação, crie o banco de dados:
   ```bash
   createdb saudeplus
   ```
   Ou via `psql`:
   ```sql
   CREATE DATABASE saudeplus;
   ```
3. As tabelas são criadas automaticamente na primeira execução da aplicação.

> **Configuração da conexão:** edite as constantes `URL`, `USUARIO` e `SENHA` em  
> `src/main/java/com/saudeplus/banco/ConexaoBanco.java` conforme o seu ambiente.  
> O padrão configurado é:
> - **Host/Porta:** `localhost:5433`
> - **Banco:** `saudeplus`
> - **Usuário:** `postgres`
> - **Senha:** `123456`

---

## 4. Baixando o projeto

**Via Git:**
```bash
git clone <URL-do-repositório>
cd saude-mais
```

**Ou** baixe o ZIP pelo GitHub e extraia a pasta.

---

## 5. Executando o projeto

Na raiz do projeto (onde está o `pom.xml`), execute:

```bash
# Compila e executa diretamente
mvn compile exec:java
```

**Ou** gere um JAR executável com todas as dependências e rode-o:

```bash
# Gera o JAR em target/
mvn package

# Executa o JAR
java -jar target/saudeplus-1.0.jar
```

---

## 6. Estrutura do projeto

```
saude-mais/
├── pom.xml                  # Configuração do Maven e dependências
├── sql/
│   └── schema.sql           # Script SQL da estrutura do banco
└── src/main/java/com/saudeplus/
    ├── Main.java             # Ponto de entrada — interface de linha de comando
    ├── banco/
    │   └── ConexaoBanco.java # Configuração e conexão com o PostgreSQL
    ├── dao/                  # Acesso a dados (DAO pattern)
    │   ├── LembreteDAO.java
    │   ├── MedicacaoDAO.java
    │   ├── TratamentoDAO.java
    │   └── UsuarioDAO.java
    └── modelo/               # Entidades do domínio
        ├── Lembrete.java
        ├── LembreteConsulta.java
        ├── LembreteMedicacao.java
        ├── LembreteTratamento.java
        ├── Medicacao.java
        ├── Paciente.java
        ├── Tratamento.java
        └── Usuario.java
```

---

## 7. Dependências

| Dependência | Versão | Finalidade |
|---|---|---|
| `org.postgresql:postgresql` | 42.7.3 | Driver JDBC para PostgreSQL |
