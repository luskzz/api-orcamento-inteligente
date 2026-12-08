# Validação do projeto — 08/12/2026

- Compilação Maven: sucesso.
- Empacotamento da API: sucesso.
- JUnit: 8 testes, 0 falhas, 0 erros.
- Teste HTTP com API executando: receita de R$ 2.500,00 e despesa de R$ 150,50 produziram saldo de R$ 2.349,50.
- Teste de persistência: o mesmo saldo foi recuperado depois de encerrar e reiniciar a aplicação.
- Teste de IA: o Spring AI utilizou um servidor HTTP simulado para executar transcrição, Tool Calling (com gravação real no H2), resposta e síntese de voz.

Ambiente de validação: Java 21 e Maven 3.9.11. Para compilar no ambiente de teste limitado, foi necessário desativar a verificação de release e usar source/target 17. Em um JDK completo, execute normalmente mvn test.

A integração com a OpenAI real ainda precisa ser validada com uma chave de API habilitada. Nenhuma chamada paga foi feita durante os testes. Use dados fictícios para a demonstração.
