# VotingSystem - Sistema de Votação Distribuído

Sistema de votação distribuído implementado com Spring Boot 3.2.1 e gRPC, constituído por três microsserviços: dois serviços backend gRPC e um gateway REST API com interface web.

## Estrutura do Projeto

```
VotingSystem/
├── registration-service/      # Serviço de registo de votantes (Porta 9092)
├── voting-service/            # Serviço de operações de votação (Porta 9090)
├── gateway-service/           # Gateway REST API + Interface Web (Porta 8080)
├── docker-compose.yml
├── build-all.bat              # Script de compilação (Windows)
├── build-all.sh               # Script de compilação (Linux/Mac)
└── README.md
```

## Visão Geral dos Serviços

### 1. Registration Service (Porta 9092)
Servidor gRPC que emite credenciais de voto aos eleitores.

Comportamento:
- Devolve credenciais válidas em 70% das vezes
- Devolve credenciais inválidas em 30% das vezes (para fins de teste)

Credenciais válidas:
- CRED-ABC-123
- CRED-DEF-456
- CRED-GHI-789

### 2. Voting Service (Porta 9090)
Servidor gRPC que gere operações de votação.

Funcionalidades:
- Listagem de candidatos disponíveis
- Aceitação de votos (com validação de credenciais)
- Fornecimento de resultados de votação em tempo real

Candidatos:
- Candidato A (ID: 1)
- Candidato B (ID: 2)
- Candidato C (ID: 3)

### 3. Gateway Service (Porta 8080)
REST API Gateway com interface web que fornece interação HTTP com o sistema.

Funcionalidades:
- Expõe endpoints REST para interação com o sistema
- Traduz pedidos HTTP para chamadas gRPC
- Interface web integrada para facilitar a utilização
- Facilita integração com aplicações frontend

Endpoints disponíveis:
- POST /api/register - Solicitar credencial de voto
- GET /api/candidates - Listar candidatos
- POST /api/vote - Submeter voto
- GET /api/results - Obter resultados da votação
- GET / - Interface web (acesso via browser)

## Pré-requisitos

- Java 17 ou superior (https://adoptium.net/)
- Maven 3.6+ (https://maven.apache.org/download.cgi)
- Docker e Docker Compose (opcional, para implantação em contentores)
- Spring Tool Suite (STS) Eclipse (opcional, recomendado para desenvolvimento)

---

## Instalação do Spring Tool Suite (STS) Eclipse

### Passo 1: Download do STS Eclipse

1. Aceder ao site oficial: https://spring.io/tools
2. Descarregar a versão adequada para o seu sistema operativo:
   - Windows: Spring Tools 4 for Eclipse (ficheiro .exe ou .zip)
   - macOS: Spring Tools 4 for Eclipse (.dmg ou .tar.gz)
   - Linux: Spring Tools 4 for Eclipse (.tar.gz)

### Passo 2: Instalação

Windows:
1. Executar o ficheiro .exe descarregado
2. Seguir o assistente de instalação
3. Ou, descompactar o ficheiro .zip numa pasta à escolha

macOS/Linux:
1. Descompactar o ficheiro .tar.gz ou .dmg
2. Mover a aplicação para a pasta de aplicações (macOS) ou localização desejada (Linux)

### Passo 3: Iniciar o STS Eclipse

1. Executar a aplicação SpringToolSuite4
2. Selecionar ou criar um workspace (pasta de trabalho)
3. Aguardar o carregamento completo do IDE

---

## Como Importar os Projetos para o STS Eclipse

### Método Recomendado: Importar Projetos Maven Existentes

#### Passo 1: Abrir o Assistente de Importação
1. No STS Eclipse, ir a File > Import...
2. Expandir a pasta Maven
3. Selecionar Existing Maven Projects
4. Clicar em Next

#### Passo 2: Selecionar a Pasta Raiz
1. Clicar em Browse...
2. Navegar até à pasta VotingSystem (pasta raiz do projeto)
3. Clicar em Selecionar Pasta ou OK

#### Passo 3: Selecionar os Três Projetos
O STS irá detetar automaticamente os três projetos. Deve ver:
- /registration-service/pom.xml
- /voting-service/pom.xml
- /gateway-service/pom.xml

1. Certificar-se de que todos os três estão selecionados (marcados)
2. Clicar em Finish

#### Passo 4: Aguardar a Compilação
- O STS irá importar e compilar automaticamente os projetos
- Aguardar que o Maven descarregue todas as dependências (visível na barra de progresso inferior)
- Isto pode demorar alguns minutos na primeira vez

#### Passo 5: Verificar a Importação
No Package Explorer ou Project Explorer deve ver:
- registration-service
- voting-service
- gateway-service

### Resolução de Problemas na Importação

#### Erro: "Project configuration is not up-to-date"
1. Clicar com o botão direito no projeto
2. Selecionar Maven > Update Project...
3. Marcar todos os projetos
4. Selecionar Force Update of Snapshots/Releases
5. Clicar em OK

#### Erro: Dependências não encontradas
Executar no terminal integrado do STS (para cada projeto):
```bash
mvn clean install -U
```

#### Erro: Java version incompatível
1. Clicar com o botão direito no projeto
2. Properties > Java Build Path > Libraries
3. Remover JRE incompatível
4. Add Library > JRE System Library > Selecionar Java 17+

---

## Executar os Projetos

### Opção 1: Início Rápido com Docker Compose (RECOMENDADO)

Esta é a forma mais fácil de executar os três serviços:

```bash
docker-compose up --build

# Os serviços estarão disponíveis em:
# - Registration Service: localhost:9092 (gRPC)
# - Voting Service: localhost:9090 (gRPC)
# - Gateway Service: http://localhost:8080 (REST API + Interface Web)
```

Abrir o navegador em http://localhost:8080 para utilizar o sistema de votação.

Para parar:
```bash
docker-compose down
```

### Opção 2: Executar com Maven (Linha de Comandos)

#### Compilar Todos os Serviços

Windows:
```bash
build-all.bat
```

Linux/Mac:
```bash
chmod +x build-all.sh
./build-all.sh
```

Ou manualmente:
```bash
# Registration Service
cd registration-service
mvn clean install
cd ..

# Voting Service
cd voting-service
mvn clean install
cd ..

# Gateway Service
cd gateway-service
mvn clean install
cd ..
```

#### Executar os Serviços (em terminais separados)

É importante executar os serviços pela ordem correta:

Terminal 1 - Registration Service (executar primeiro):
```bash
cd registration-service
mvn spring-boot:run
```
Aguardar até ver: Started RegistrationServiceApplication

Terminal 2 - Voting Service (executar em segundo):
```bash
cd voting-service
mvn spring-boot:run
```
Aguardar até ver: Started VotingServiceApplication

Terminal 3 - Gateway Service (executar em terceiro):
```bash
cd gateway-service
mvn spring-boot:run
```
Aguardar até ver: Started GatewayServiceApplication

Depois abrir http://localhost:8080 no navegador.

### Opção 3: Executar a partir do STS Eclipse

#### Para cada serviço (pela ordem indicada):

1. No Package Explorer, localizar o serviço
2. Expandir a pasta src/main/java
3. Localizar a classe principal com @SpringBootApplication:
   - registration-service: com.votingsystem.registration.RegistrationServiceApplication
   - voting-service: com.votingsystem.voting.VotingServiceApplication
   - gateway-service: com.votingsystem.gateway.GatewayServiceApplication
4. Clicar com o botão direito na classe principal
5. Selecionar Run As > Spring Boot App

#### Ordem de Execução Recomendada:
1. Primeiro: registration-service (porta 9092)
2. Segundo: voting-service (porta 9090)
3. Terceiro: gateway-service (porta 8080)

#### Verificar se os Serviços Estão a Executar:
- No separador Console do STS, deve ver mensagens de inicialização
- Verificar se não há erros de porta em uso
- Cada serviço deve mostrar: Started [ServiceName]Application in X seconds
- O serviço gateway estará disponível em: http://localhost:8080

---

## Testar o Sistema

### Opção 1: Testar via Interface Web (Mais Simples)

Esta é a forma mais simples e intuitiva de testar o sistema completo.

1. Certificar-se de que os três serviços estão a executar
2. Abrir o navegador em http://localhost:8080
3. Utilizar a interface web para:
   - Solicitar uma credencial de voto (insira um número de cartão de cidadão)
   - Visualizar os candidatos disponíveis
   - Submeter um voto usando a credencial obtida
   - Visualizar os resultados da votação em tempo real

### Opção 2: Testar via REST API (Gateway Service)

#### 1. Solicitar Credencial de Voto

```bash
curl -X POST http://localhost:8080/api/register -H "Content-Type: application/json" -d "{\"citizenCardNumber\": \"12345678\"}"
```

Resposta exemplo:
```json
{
  "isEligible": true,
  "votingCredential": "CRED-ABC-123"
}
```

#### 2. Listar Candidatos

```bash
curl http://localhost:8080/api/candidates
```

Resposta exemplo:
```json
[
  {"id": 1, "name": "Candidato A"},
  {"id": 2, "name": "Candidato B"},
  {"id": 3, "name": "Candidato C"}
]
```

#### 3. Submeter Voto

```bash
curl -X POST http://localhost:8080/api/vote -H "Content-Type: application/json" -d "{\"votingCredential\": \"CRED-ABC-123\", \"candidateId\": 1}"
```

Resposta exemplo:
```json
{
  "success": true,
  "message": "Voto registado com sucesso para o Candidato A."
}
```

#### 4. Obter Resultados

```bash
curl http://localhost:8080/api/results
```

Resposta exemplo:
```json
[
  {"id": 1, "name": "Candidato A", "votes": 5},
  {"id": 2, "name": "Candidato B", "votes": 3},
  {"id": 3, "name": "Candidato C", "votes": 1}
]
```

### Opção 3: Testar via gRPC Direto (grpcurl)

Para testar diretamente os serviços gRPC sem passar pelo gateway.

#### Instalar grpcurl

Windows (com Chocolatey):
```bash
choco install grpcurl
```

macOS:
```bash
brew install grpcurl
```

Linux:
```bash
# Download da release mais recente
wget https://github.com/fullstorydev/grpcurl/releases/download/v1.8.9/grpcurl_1.8.9_linux_x86_64.tar.gz
tar -xvf grpcurl_1.8.9_linux_x86_64.tar.gz
sudo mv grpcurl /usr/local/bin/
```

Ou consultar: https://github.com/fullstorydev/grpcurl

#### Testar Registration Service

```bash
# Solicitar uma credencial de voto
grpcurl -plaintext -d "{\"citizen_card_number\":\"12345678\"}" localhost:9092 voting.VoterRegistrationService/IssueVotingCredential
```

#### Testar Voting Service

```bash
# Obter lista de candidatos
grpcurl -plaintext -d {} localhost:9090 voting.VotingService/GetCandidates

# Votar num candidato (usar credencial válida obtida anteriormente)
grpcurl -plaintext -d "{\"voting_credential\":\"CRED-ABC-123\",\"candidate_id\":1}" localhost:9090 voting.VotingService/Vote

# Obter resultados da votação
grpcurl -plaintext -d {} localhost:9090 voting.VotingService/GetResults
```

### Opção 4: Interface Web para gRPC (grpcui)

Para uma interface gráfica baseada em browser:

```bash
# Instalar (requer Go)
go install github.com/fullstorydev/grpcui/cmd/grpcui@latest

# Executar para Registration Service
grpcui -plaintext localhost:9092

# Executar para Voting Service (noutra janela)
grpcui -plaintext localhost:9090
```

---

## Fluxo de Funcionamento do Sistema

### Arquitetura de Comunicação

```
+-------------+
|   Cliente   |
|  (Browser)  |
+------+------+
       | HTTP
       v
+---------------------+
|  Gateway Service    |
|   (Porta 8080)      |
|  - REST API         |
|  - Interface Web    |
+------+------+-------+
       |      | gRPC
       |      |
       v      v
+----------+ +----------+
|Registration| Voting   |
|  Service  | Service  |
|(Porta 9092)|(Porta 9090)|
+----------+ +----------+
```

### Fluxo de Votação

1. Registo: Cliente solicita credencial ao Registration Service via gateway
   - Gateway chama IssueVotingCredential no Registration Service
   - Registration Service devolve credencial (70% válida, 30% inválida)

2. Consulta: Cliente consulta candidatos disponíveis
   - Gateway chama GetCandidates no Voting Service
   - Devolve lista de 3 candidatos

3. Votação: Cliente submete voto com credencial
   - Gateway chama Vote no Voting Service
   - Voting Service valida credencial contra lista de credenciais válidas
   - Se válida, regista voto; se inválida, rejeita

4. Resultados: Cliente consulta resultados
   - Gateway chama GetResults no Voting Service
   - Devolve contagem de votos para cada candidato

### Validação de Credenciais

Ambos os serviços mantêm uma lista sincronizada de credenciais válidas:
- Registration Service: Devolve uma das três credenciais válidas ou gera uma inválida
- Voting Service: Valida credenciais recebidas contra a mesma lista

IMPORTANTE: Ao modificar credenciais válidas, atualizar em AMBOS os serviços.

---

## Detalhes Técnicos

### Tecnologias Utilizadas

- Spring Boot: 3.2.1
- Java: 17
- gRPC: 1.60.0
- Protocol Buffers: 3.25.1
- grpc-spring-boot-starter: 2.15.0 (net.devh)
- Maven: Gestão de dependências e build
- HTML/CSS/JavaScript: Interface web

### Armazenamento de Dados

- Apenas em memória: Todas as contagens de votos são armazenadas num ConcurrentHashMap
- Sem persistência: Os dados são perdidos quando o serviço reinicia
- Thread-safe: Usa coleções concorrentes para acesso simultâneo

### Configuração de Portas

Definidas em application.yml de cada serviço:
- Registration Service: grpc.server.port: 9092
- Voting Service: grpc.server.port: 9090
- Gateway Service: server.port: 8080

### Protocol Buffers

Ficheiros .proto definem contratos de serviço:
- registration-service/src/main/proto/voter.proto
- voting-service/src/main/proto/voting.proto

Para regenerar classes Java:
```bash
mvn clean compile
```

O protobuf-maven-plugin gera automaticamente:
- Classes de mensagens
- Service stubs
- Classes base de serviços gRPC

---

## Personalização do Sistema

### Adicionar Novos Candidatos

Editar voting-service/src/main/java/com/votingsystem/voting/service/VotingServiceImpl.java:

```java
private static final List<Candidate> CANDIDATES = Arrays.asList(
    Candidate.newBuilder().setId(1).setName("Candidato A").build(),
    Candidate.newBuilder().setId(2).setName("Candidato B").build(),
    Candidate.newBuilder().setId(3).setName("Candidato C").build(),
    Candidate.newBuilder().setId(4).setName("Candidato D").build()  // Novo candidato
);
```

### Adicionar Novas Credenciais Válidas

IMPORTANTE: Atualizar em AMBOS os serviços!

registration-service/.../VoterRegistrationServiceImpl.java:
```java
private static final String[] VALID_CREDENTIALS = {
    "CRED-ABC-123",
    "CRED-DEF-456",
    "CRED-GHI-789",
    "CRED-NEW-000"  // Nova credencial
};
```

voting-service/.../VotingServiceImpl.java:
```java
private static final Set<String> VALID_CREDENTIALS = new HashSet<>(Arrays.asList(
    "CRED-ABC-123",
    "CRED-DEF-456",
    "CRED-GHI-789",
    "CRED-NEW-000"  // Nova credencial
));
```

### Alterar Portas dos Serviços

Editar src/main/resources/application.yml no serviço respetivo:

```yaml
# Para serviços gRPC
grpc:
  server:
    port: 9092  # Alterar número de porta

# Para gateway service
server:
  port: 8080  # Alterar número de porta
```

---

## Resolução de Problemas

### Porta já em uso

Windows:
```bash
# Encontrar processo a usar a porta
netstat -ano | findstr :9090

# Terminar o processo (substituir <PID> pelo ID do processo)
taskkill /PID <PID> /F
```

Linux/Mac:
```bash
# Encontrar processo a usar a porta
lsof -i :9090

# Terminar o processo
kill -9 <PID>
```

### Erro: "Cannot resolve symbol" no STS Eclipse

1. Clicar com botão direito no projeto > Maven > Update Project...
2. Marcar Force Update of Snapshots/Releases
3. Executar no terminal: mvn clean compile
4. Project > Clean... > Selecionar todos os projetos

### Falha na compilação Maven

```bash
# Limpar e recompilar
mvn clean install -U

# Saltar testes (se necessário)
mvn clean package -DskipTests
```

### Erro de JRE no STS Eclipse

1. Window > Preferences > Java > Installed JREs
2. Clicar em Add... > Standard VM
3. Navegar até à instalação do JDK 17+
4. Marcar como JRE predefinido

### Gateway não consegue conectar aos serviços gRPC

1. Verificar se os serviços Registration e Voting estão a executar
2. Confirmar que as portas 9090 e 9092 estão acessíveis
3. Verificar configuração em gateway-service/src/main/resources/application.yml:

```yaml
grpc:
  client:
    registration-service:
      address: 'static://localhost:9092'
    voting-service:
      address: 'static://localhost:9090'
```

### Problemas com Docker

```bash
# Remover contentores e imagens antigas
docker-compose down
docker system prune -a

# Recompilar do zero
docker-compose up --build --force-recreate
```

### Interface web não carrega no browser

1. Verificar se o gateway-service está a executar corretamente
2. Confirmar que a porta 8080 não está em uso
3. Verificar logs do gateway-service para erros
4. Tentar aceder a http://localhost:8080/index.html diretamente
5. Limpar cache do browser e tentar novamente

---

## Documentação Adicional

- Ficheiros .proto para definições de serviços e mensagens
- Código-fonte de cada serviço para lógica de negócio

## Licença

Projeto educacional para estudos de integração de sistemas distribuídos.
