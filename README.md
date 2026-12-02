# 🌾 SpringValley — Simulador de Fazenda

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)

## 📖 Visão Geral do Sistema

O **SpringValley** é um simulador de fazenda via console (terminal) inspirado no jogo *Stardew Valley*, desenvolvido em **Java** com **Spring Boot**, **Spring Data JPA** e banco de dados **PostgreSQL**.

O objetivo do sistema é permitir que o usuário administre uma fazenda e um rancho por meio de menus interativos no terminal — realizando atividades de agricultura, criação de animais, compra de sementes e ferramentas, coleta de produtos e evolução da propriedade. Tudo isso respeitando regras de passagem de tempo, estações do ano e economia básica, com persistência completa dos dados no PostgreSQL.

---

## 🏗️ Arquitetura do Projeto

O projeto é estruturado em três camadas principais para garantir separação de responsabilidades e manutenibilidade:

* **`controller` (Interface de Console):** Responsável pelos menus de interação no terminal, leitura de comandos do usuário, exibição do status da fazenda/rancho/jogador e comunicação com os serviços da camada de negócio.
* **`business` (Regras de Negócio):** Concentra os serviços e mecânicas centrais do jogo: plantio, validação de estações, avanço de dias, colheita, evolução da fazenda, transações na loja, manejo de animais, uso de ferramentas e verificação de aquecimento no inverno.
* **`infrastructure` (Persistência e Dados):** Gerencia as entidades JPA, os repositórios Spring Data JPA e a integração com o PostgreSQL para salvar e carregar o progresso do jogador.

---

## ⚙️ Funcionalidades do Sistema

### 🌱 Agricultura e Fazenda
* Criação e gerenciamento de uma fazenda com expansão por níveis.
* Evolução do nível da propriedade para aumentar a capacidade de espaços de plantio.
* Cultivo de diferentes tipos de plantas em lotes limitados do terreno.
* Respeito às restrições climáticas e estações do ano para cada semente.
* Acompanhamento do ciclo de crescimento ao longo dos dias simulados e colheita no ponto de maturação.

### 🐄 Rancho e Criação de Animais
* Aquisição de itens e ferramentas do rancho na loja interna (**balde**, **tesoura** e **aquecedor**).
* Coleta de recursos de vacas utilizando o balde *(ex.: leite)*.
* Coleta de recursos de ovelhas utilizando a tesoura *(ex.: lã)*.
* Instalação de aquecedor para manter os animais aquecidos durante o inverno, garantindo a continuidade da produção.

### 💰 Economia e Tempo
* Loja interna integrada para compra de sementes, ferramentas e itens do rancho.
* Venda de colheitas e produtos animais para geração de receita.
* Sistema de progressão temporal com avanço de dias e alternância dinâmica entre as estações do ano.

---

## 📋 Regras de Negócio

| Categoria | Regra Aplicada |
| :--- | :--- |
| **Cultivo** | Cada planta possui um tempo de crescimento específico medido em dias. |
| **Sazonalidade** | Determinadas sementes só podem ser plantadas em estações específicas (*Primavera, Verão, Outono e Inverno*). |
| **Capacidade** | O nível atual da fazenda define o limite máximo de espaços disponíveis para plantio. |
| **Economia** | O jogador inicia com um saldo base; os valores de compra e venda de itens, sementes e produtos são fixos. |
| **Ferramentas** | A coleta de recursos exige o equipamento correspondente (*balde* para vacas; *tesoura* para ovelhas). |
| **Clima (Inverno)** | Durante o inverno, os animais interrompem a produção de recursos caso o rancho não possua um aquecedor ativo. |

---

## 🗄️ Modelo de Dados Persistidos (PostgreSQL / JPA)

As seguintes entidades e estados são armazenados e gerenciados no banco de dados:

* **Jogador:** Saldo financeiro, inventário de sementes, produtos colhidos, recursos animais e ferramentas adquiridas (*balde, tesoura*).
* **Tipos de Plantas:** Nome, estação permitida, tempo de maturação (em dias) e valores de compra/venda.
* **Espaços de Plantio:** Estado atual (*vazio, plantado ou pronto para colheita*), planta cultivada e dias acumulados.
* **Fazenda:** Nível atual da propriedade e capacidade máxima de terrenos disponíveis.
* **Rancho e Animais:** Registro de vacas e ovelhas, status de produção e estado de instalação do aquecedor.
* **Tempo do Sistema:** Contagem do dia atual e estação do ano vigente.

---

## 👥 Autores

* **Gabriel de Oliveira** - [![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/gabones-biggest) | [![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/dev-gabones)
* **Leandra Gornicki Bordin** - [![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/LeandraBordin) | [![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/leandragornickibordin)
