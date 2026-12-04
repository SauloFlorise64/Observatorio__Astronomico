# 🔭 Diário de Observatórios Astronômicos

Aplicação Java de console para registrar **observatórios** e as **observações do céu** feitas em cada um deles.
Projeto da disciplina de POO — pacote raiz `br.edu.poo.m0020`.

## Funcionalidades

- **CRUD completo de 2 entidades relacionadas (1:N)**
  - `Observatorio` (nome, cidade, país, latitude, longitude, altitude)
  - `Observacao` (objeto, tipo, data, magnitude, notas, nuvens, temperatura) — pertence a um observatório
- **Banco de dados MySQL** com JDBC puro (`PreparedStatement`, conexões abertas e fechadas com *try-with-resources*).
  O banco e as tabelas são criados automaticamente na primeira execução.
- **Menu interativo** com `Scanner`, entrada validada (campos obrigatórios, faixas numéricas, datas `dd/mm/aaaa`, tipos) e tratamento de erros — o programa nunca cai por causa de uma digitação errada.
- **API externa: [Open-Meteo](https://open-meteo.com/)** (pública, **sem chave de acesso**)
  - *Geocoding*: ao cadastrar um observatório, busca latitude, longitude e altitude pelo nome da cidade.
  - *Forecast*: mostra as condições do céu agora (nuvens, temperatura, umidade, vento) e pode gravá-las na observação do dia.
- **Configuração em `.env`** (banco e URLs da API), sem dados sensíveis no código.

## Modelo de dados

```
observatorio (1) ───────< (N) observacao
  id PK                       id PK
  nome                        observatorio_id FK  (ON DELETE CASCADE)
  cidade                      objeto
  pais                        tipo
  latitude                    data_observacao
  longitude                   magnitude
  altitude_m                  notas
                              cobertura_nuvens
                              temperatura_c
```

Excluir um observatório também exclui as observações dele (o programa avisa e pede confirmação).

## Pré-requisitos

| Item | Versão |
|------|--------|
| JDK | 17 ou superior |
| Maven | 3.8 ou superior |
| MySQL Server | 8.0 ou superior, **em execução** |
| Internet | necessária para baixar as dependências do Maven e para a API |

## Instalação e execução

1. **Ligue o MySQL** e confirme usuário e senha de acesso.
2. **Confira o arquivo `.env`** na raiz do projeto (já vem pronto, copiado de `.env.example`):

   ```
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=observatorio_db
   DB_USER=root
   DB_PASSWORD=root
   API_GEOCODING_URL=https://geocoding-api.open-meteo.com/v1/search
   API_WEATHER_URL=https://api.open-meteo.com/v1/forecast
   ```

   Ajuste `DB_USER` e `DB_PASSWORD` para os do **seu** MySQL (no XAMPP, por exemplo, a senha do `root` é vazia: deixe `DB_PASSWORD=`).
   Se o `.env` não existir, o programa usa o `.env.example`.
3. **Execute** (a partir da pasta do projeto, onde está o `pom.xml`):

   ```bash
   mvn compile exec:java
   ```

   Ou gere um jar único e rode:

   ```bash
   mvn clean package
   java -jar target/observatorio-astronomico.jar
   ```

> Execute sempre da raiz do projeto, para que o programa encontre o arquivo `.env`.
> Não é preciso criar o banco nem as tabelas: a aplicação faz isso sozinha. O arquivo `sql/schema.sql` existe só como referência.

## Dependências (declaradas no `pom.xml`)

- `com.mysql:mysql-connector-j:9.1.0` — driver JDBC do MySQL
- `com.google.code.gson:gson:2.11.0` — leitura do JSON da API
- Plugins: `maven-compiler-plugin`, `exec-maven-plugin`, `maven-shade-plugin`

O consumo da API usa apenas o `java.net.http.HttpClient` do próprio JDK.

## Como usar o programa

```
MENU PRINCIPAL
 1) Observatórios   -> cadastrar, listar, buscar por ID, atualizar, excluir, ver condições do céu agora (API)
 2) Observações     -> registrar, listar todas, listar por observatório, buscar por ID, atualizar, excluir
 0) Sair
```

Roteiro rápido de teste:

1. `1 > 1` cadastre um observatório; responda `s` para buscar as coordenadas da cidade pela API.
2. `2 > 1` registre uma observação nele (se a data for hoje, o programa oferece gravar as condições do céu pela API).
3. `2 > 3` liste as observações daquele observatório.
4. `1 > 4` / `2 > 5` atualizem registros (Enter mantém o valor atual).
5. `1 > 5` exclua o observatório e veja as observações sendo removidas junto.

### Regras de validação

| Campo | Regra |
|-------|-------|
| Nome do observatório | obrigatório, 3 a 100 caracteres (único por cidade) |
| Cidade / País | obrigatórios |
| Latitude / Longitude | -90 a 90 / -180 a 180 |
| Altitude | -500 a 9000 m |
| Objeto observado | obrigatório, 2 a 100 caracteres |
| Data | `dd/mm/aaaa`, entre 01/01/1900 e hoje |
| Magnitude | -30 a 30 |
| Nuvens | 0 a 100 % (opcional) |
| Notas | até 500 caracteres (opcional) |

## Estrutura do projeto

```
observatorio-astronomico/
├── .env / .env.example
├── pom.xml
├── sql/schema.sql
└── src/main/java/br/edu/poo/m0020/
    ├── Main.java
    ├── config/      Env.java, Database.java
    ├── model/       Observatorio, Observacao, TipoObjeto
    ├── dao/         ObservatorioDAO, ObservacaoDAO
    ├── service/     ObservatorioService, ObservacaoService, ClimaService (API)
    ├── ui/          MenuPrincipal, MenuObservatorios, MenuObservacoes, Entrada, Acoes
    ├── util/        Validador
    └── exception/   ValidacaoException, DaoException, ApiException, EntradaEncerradaException
```

## Problemas comuns

| Mensagem / sintoma | Solução |
|--------------------|---------|
| "Não foi possível conectar ao MySQL" | Inicie o servidor MySQL e confira `DB_HOST` e `DB_PORT`. |
| "Acesso negado ao MySQL" | Corrija `DB_USER` / `DB_PASSWORD` no `.env`. |
| "Não foi possível acessar a API" | Verifique a internet. Sem a API, o programa continua funcionando: basta digitar os dados manualmente. |
| Acentos estranhos no Windows | Rode `chcp 65001` no terminal antes de executar. |
| `.env` não encontrado | Execute o comando na pasta onde está o `pom.xml`. |
