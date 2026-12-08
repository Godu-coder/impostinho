# Impostinho
Projeto desenvolvido pelos alunos da Escola Técnica Mesquita para a disciplina de Projeto de Inovação e Tecnologia. 

# Tecnologias utilizadas 
- Java
- Spring Boot
- Spring Data JPA
- Thymeleaf
- H2 Database
- Maven

# Pré-Requisitos 
Para executar o projeto, é necessário ter instalado:
- Java JDK
- Git
- IDE Eclipse (utilizada pela equipe)

# Como executar o projeto
### 1. Clonar o repositório

   Abra o terminal e execute:
   
   git clone https://github.com/knando/impostinho.git
   
   Depois, entre na pasta do projeto:
   
   cd impostinho

### 2. Executar o projeto

 É possível executar o projeto diretamente pela IDE, iniciando a classe principal da aplicação Spring Boot.

### 3. Acesso ao Banco H2

O console do banco de dados pode ser acessado em:

http://localhost:8080/h2-console

- JDBC URL: jdbc:h2:mem:impostinho
- User Name: sa
- Password: 

As demais informações de conexão estão disponíveis no arquivo: 

src/main/resources/application.properties

  A aplicação utiliza um banco H2 em memória. Portanto, os dados cadastrados durante a execução da aplicação são perdidos quando ela é encerrada.  

### 4. Acessar a aplicação

Após iniciar o projeto, as funcionalidades podem ser acessadas pelas seguintes rotas:
- Console do H2: http://localhost:8080/h2-console
- Listar pacientes: http://localhost:8080/paciente/listar
- Cadastro de pacientes: http://localhost:8080/paciente/cadastro
- Listar médicos: http://localhost:8080/medico/listar
- Cadastro de médicos: http://localhost:8080/medico/cadastro

# Estrutura do projeto
  A aplicação segue uma organização baseada em camadas.

  Principais Camadas:
  - Model: representa as entidades utilizadas pela aplicação.
  - Repository: responsável pelo acesso aos dados através do Spring Data JPA.
  - Service: concentra as regras e serviços da aplicação.
  - Controller: recebe as requisições e direciona o fluxo da aplicação.
  - Templates: contém as páginas HTML/CSS utilizadas pelo Thymeleaf.

# Configurar projeto para execução em outras IDEs

### VIsual Studio Code: 

  Para ter a versão que precisa, instalei a extensão do Java com a versão necessária: Java Platform Extension for Visual Studio Code

  Foi assim que eu encontrei o caminho exato onde a extensão do VS Code tinha guardado o Java 25:
C:\Users\<pastaUsuario>\.vscode\extensions\redhat.java-1.58.0-win32-x64\jre\25.0.4.1-win32-x86_64 

  Isso faz que o sistema e o Maven reconhecem o Java 25 de forma nativa e automática assim que a aplicação é aberta:

  Basta entrar no menu Iniciar do Windows e digitar “Editar as variáveis de ambiente do sistema”, clicar em “Variáveis de Ambiente”, editar a variável JAVA_HOME e colar o caminho do Java 25 que eu encontrei. 

   Usei esse comando para limpar tudo e recompilar do zero: .\mvnw clean

   Com o cache limpo e o windows apontando para o Java certo, rodei de novo o projeto: .\mvnw spring-boot:run

  Para abrir e testar o sistema, foi só acessar http://localhost:8080 no navegador. 
        
### NetBeans: 
  Para executar o projeto, siga esses passos: 

  Botão direito → Properties → Build → Compile 

  Como eu já tinha definido a variável de ambiente para ter a versão JDK 25, basta selecionar 
o JDK 25 em Java Platform e definir o Target Release como 25.

  Ainda nas propriedades do projeto, fui  em Actions → Run project e alterei o campo Execute Goals para spring-boot:run, substituindo o plugin padrão (exec-maven-plugin). 

  Depois disso, executei Clean and Build para limpar e rodei o projeto (run), confirmando que o sistema funciona na porta 8080.


### Observações
Para realizar alterações no projeto, crie uma nova branch antes de modificar os arquivos. 

Após concluir as alterações, faça o commit e envie a branch para o GitHub para que ela possa ser revisada antes do merge na branch principal. 
