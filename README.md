# Estoque Spring Boot + AWS (preparado)

API REST de controle de estoque, evolução do meu projeto Java de terminal.
Projeto de estudo, com assistência de IA e revisão minha. Sem senioridade.

## O que tem
- Spring Boot 3 + Java 21, CRUD de produtos
- Entrada, saída e lista de estoque baixo
- Histórico de movimentos (entrada/saída) gravado junto com o saldo
- H2 local para rodar sem custo; PostgreSQL no perfil `prod`
- Testes das regras, Actuator `/actuator/health`, Dockerfile

## Decisão: concorrência (revisão de comentários no LinkedIn, 30/12/2026)
Problema apontado: duas saídas simultâneas podiam ler o mesmo saldo,
as duas passarem na conferência e o estoque ficar negativo.

Correção aplicada:
- Saída é um UPDATE atômico no banco:
  `UPDATE produto SET quantidade = quantidade - ? WHERE id = ? AND quantidade >= ?`
  O banco confere e subtrai numa operação só; não existe leitura prévia do saldo.
- Se o UPDATE altera 0 linhas, a API responde **409 Conflict**
  ("Estoque insuficiente") e **não grava movimento** no histórico.
  Produto inexistente continua **404**.
- Saldo e histórico mudam na mesma transação: ou os dois, ou nenhum.
- Entrada usa o mesmo desenho: UPDATE atômico somando, sem ler antes.
- Teste de concorrência com `CountDownLatch`: 20 saídas simultâneas de 10
  sobre saldo 100. O teste não fixa quantas passam; exige as invariantes:
  saldo final >= 0, toda recusa é 409 e
  saldo final + saídas do histórico = saldo inicial.

Validação e segurança na borda:
- Entradas validadas (nome até 100 caracteres, quantidades em faixa,
  movimento sempre positivo); id da rota precisa ser positivo.
- Erro para o cliente é genérico (status + mensagem curta), sem stack,
  sem SQL e sem nome de tabela; detalhe só no log do servidor.
- Consultas parametrizadas (sem montar SQL com texto do usuário),
  segredos só por variável de ambiente e Actuator expondo só `health`.

Próximo passo de validação, antes de qualquer nuvem: rodar contra
PostgreSQL em container local (Testcontainers) para provar o mesmo
comportamento fora do H2. Só depois pensar em RDS.

## Rodar local
Requer JDK 21 e Maven.
```bash
mvn spring-boot:run
# ou: mvn package && java -jar target/estoque-spring-aws-0.1.0.jar
```
Testes: `mvn test`

Exemplos:
```bash
curl -X POST localhost:8080/api/produtos -H "Content-Type: application/json" -d '{"nome":"Parafuso","quantidade":100,"estoqueMinimo":20}'
curl localhost:8080/api/produtos
curl -X POST localhost:8080/api/produtos/1/saida -H "Content-Type: application/json" -d '{"quantidade":8}'
curl localhost:8080/api/produtos/estoque-baixo
```

## AWS — preparação honesta
**Ainda não fiz deploy na AWS.** O projeto está preparado:
1. `Dockerfile` pronto para EC2, Elastic Beanstalk ou ECS.
2. Perfil `prod` lê `DB_URL`, `DB_USER`, `DB_PASSWORD` de variáveis de ambiente (modelo em `.env.example`), pensado para RDS PostgreSQL.
3. Nuvem cobra pelo tempo ligado: validar local primeiro, subir uma vez
   para provar, documentar e desligar. Nada de deixar rodando esquecido.

oguro
