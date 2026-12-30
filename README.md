# Estoque Spring Boot + AWS (preparado)

API REST de controle de estoque, evolução do meu projeto Java de terminal.
Projeto de estudo, com assistência de IA e revisão minha. Sem senioridade.

## O que tem
- Spring Boot 3 + Java 21, CRUD de produtos
- Entrada, saída (nunca deixa estoque negativo) e lista de estoque baixo
- H2 local para rodar sem custo; PostgreSQL no perfil `prod`
- Testes das regras, Actuator `/actuator/health`, Dockerfile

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
3. Próximo passo quando eu decidir gastar/ativar free tier: criar RDS, subir o container, apontar as variáveis e testar `/actuator/health`.

oguro
