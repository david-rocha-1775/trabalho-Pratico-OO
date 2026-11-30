# Roteiro de testes

| Caso | Operação | Resultado esperado |
|---|---|---|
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
