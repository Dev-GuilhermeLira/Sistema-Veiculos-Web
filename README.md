# Sistema de Gestão de Veículos

Aplicação web para cadastro e gerenciamento de veículos de **passeio** e de **carga**, desenvolvida em **Java** com **Spring Boot**, **Thymeleaf** e banco de dados **MariaDB**.

O projeto nasceu de um sistema de console em Java (menu no terminal, dados em listas na memória) e foi evoluído para uma aplicação web completa, com persistência em banco de dados.

## Funcionalidades

- Cadastro de veículos de passeio e de carga
- Listagem de cada tipo de veículo
- Edição de veículos já cadastrados
- Exclusão com confirmação
- Busca por placa (aceita parte da placa e pesquisa nos dois tipos)
- Página de detalhes com os resultados dos cálculos de cada veículo
- Mensagens na tela para sucesso, avisos e erros

## Regras de negócio

- A **placa é única**: não é possível cadastrar a mesma placa em veículos de passeio e de carga.
- A velocidade máxima deve estar entre **80 e 110 km/h**. Fora desse limite, o sistema usa o valor padrão (**100 km/h** para passeio e **90 km/h** para carga) e avisa o usuário.
- As placas são salvas em maiúsculas.
- Cálculos exibidos na página de detalhes:
  - **Passeio:** velocidade em M/h e quantidade de letras em todos os atributos de texto.
  - **Carga:** velocidade em Cm/h e soma de todos os atributos numéricos.

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA) |
| Páginas | Thymeleaf + HTML + CSS |
| Persistência | JPA / Hibernate |
| Banco de dados | MariaDB |
| Build | Maven |

## Estrutura do projeto

```
src/main/java/sistemaVeiculos/
├── Veiculo.java                  # classe abstrata (@MappedSuperclass)
├── Passeio.java                  # entidade -> tabela veiculo_passeio
├── Carga.java                    # entidade -> tabela veiculo_carga
├── Motor.java                    # @Embeddable (colunas dentro da tabela do veículo)
├── Calc.java                     # interface dos cálculos
├── VeicExistException.java       # placa duplicada
├── VelocException.java           # velocidade fora do limite
├── SistemaVeiculosApplication.java
├── controller/                   # rotas web (Home, Passeio, Carga)
├── service/                      # regras de negócio
└── repository/                   # acesso ao banco (Spring Data JPA)

src/main/resources/
├── templates/                    # páginas Thymeleaf
├── static/css/estilo.css         # estilos
└── application.properties        # configuração do banco
script.sql                        # script de criação do banco
```

## Modelo de dados

O banco `sistema_veiculos` tem duas tabelas independentes. Os dados do motor ficam dentro de cada tabela.

| Coluna | `veiculo_passeio` | `veiculo_carga` |
|---|---|---|
| placa (chave primária) | VARCHAR(10) | VARCHAR(10) |
| marca, modelo, cor | VARCHAR(50) | VARCHAR(50) |
| veloc_max | FLOAT | FLOAT |
| qtd_rodas | INT | INT |
| qtd_pist, potencia (motor) | INT | INT |
| qtd_pas | INT | — |
| carga_max, tara | — | INT |

## Como executar

### Pré-requisitos

- JDK 21
- MariaDB em execução (a configuração padrão usa a porta **3307**)
- Maven (já incluso no IntelliJ IDEA) ou Maven instalado na máquina

### 1. Banco de dados

Há duas opções:

- **Automática:** ao iniciar, o projeto cria o schema `sistema_veiculos` e as tabelas sozinho.
- **Manual:** execute o arquivo [`script.sql`](script.sql) no HeidiSQL, DBeaver ou outro cliente SQL.

### 2. Configuração

Ajuste usuário, senha e porta em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3307/sistema_veiculos?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=SUA_SENHA
```

> **Atenção:** não envie senhas reais para o GitHub. Use uma senha de desenvolvimento ou variáveis de ambiente.

### 3. Executar

**Pelo IntelliJ IDEA:** abra a pasta do projeto (o `pom.xml`), aguarde o Maven baixar as dependências e execute a classe `SistemaVeiculosApplication`.

**Pelo terminal:**

```bash
mvn spring-boot:run
```

Depois, acesse: **http://localhost:8080**

## Rotas

| Método | Rota | Descrição |
|---|---|---|
| GET | `/` | Painel inicial |
| GET | `/buscar?placa=` | Busca por placa nos dois tipos |
| GET | `/passeio` · `/carga` | Listagem |
| GET | `/passeio/novo` · `/carga/novo` | Formulário de cadastro |
| POST | `/passeio/salvar` · `/carga/salvar` | Salvar novo veículo |
| GET | `/passeio/{placa}` · `/carga/{placa}` | Detalhes e resultados dos cálculos |
| GET | `/passeio/{placa}/editar` · `/carga/{placa}/editar` | Formulário de edição |
| POST | `/passeio/{placa}/atualizar` · `/carga/{placa}/atualizar` | Salvar edição |
| POST | `/passeio/{placa}/excluir` · `/carga/{placa}/excluir` | Excluir veículo |

## Possíveis melhorias

- Validação de formato de placa (padrão antigo e Mercosul)
- Paginação nas listagens
- Autenticação de usuários
- Testes automatizados

## Autor

**Guilherme Lira**

[![GitHub](https://img.shields.io/badge/GitHub-Dev--GuilhermeLira-181717?style=flat&logo=github)](https://github.com/Dev-GuilhermeLira)
