# Roteiro de testes

| Caso | Operação | Resultado esperado |
|---|---|---|
| D1 | Iniciar o programa e pressionar Enter em cada pausa | Demonstração executa cada etapa somente após a confirmação e exibe o primeiro extrato |
| D2 | Atualização e remoção demonstrativas | Transação 3 passa a R$ 700,00; transação 4 é removida; extrato mostra saldo final esperado |
| D3 | Avançar pelos passos E1 a E7 | Cada pausa descreve a ação e a exceção esperada; a captura mostra sua mensagem e saldo/lista permanecem inalterados |
| D4 | Conferir saldo e continuar no menu | Saldo confirmado em R$ 2.499,60; menu interativo continua na mesma conta |
| M3 | Selecionar “Usar nova conta” e informar um titular | Nova conta torna-se ativa, inicia com saldo zero e extrato vazio |
| V1 | Inserir receita válida | Receita registrada e saldo atualizado |
| V2 | Inserir despesa válida | Despesa registrada e saldo atualizado |
| V3 | Exibir extrato com receita e despesa | Uma linha por lançamento, saldo acumulado correto e saldo final |
| M1 | Registrar, atualizar, consultar e remover pelo menu | Operações concluídas e saldo consistente |
| M2 | Informar opção, valor ou data em formato inválido | Mensagem de validação e nova solicitação sem encerrar o menu |
| E1 | Despesa maior que o saldo | `SaldoInsuficienteException`, sem alteração |
| E2 | Valor zero ou negativo | `ValorInvalidoException`, sem alteração |
| E3 | Nome ou descrição vazios | `NomeInvalidoOuNuloException`, sem alteração |
| E4 | Categoria ausente | `CategoriaNaoDefinidaException`, sem alteração |
| E5 | Categoria incompatível | `CategoriaNaoDefinidaException`, sem alteração |
| E6 | Remoção que negativaria o saldo | `SaldoInsuficienteException`, sem alteração |
| E7 | Atualização que negativaria o saldo | `SaldoInsuficienteException`, sem alteração |
