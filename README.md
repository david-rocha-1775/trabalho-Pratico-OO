# Trabalho Prático de Orientação a Objetos

Aplicação de console para controle financeiro, conforme o [enunciado](enunciado.md).

## Compilação e execução

No Windows, a partir da raiz do projeto:

```powershell
New-Item -ItemType Directory -Force out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp out controlegastos.app.Main
```

O projeto usa somente a biblioteca padrão do Java 17 ou superior.

## Estrutura

- `src/controlegastos/modelo`: entidades e regras do domínio.
- `src/controlegastos/excecoes`: hierarquia de exceções da aplicação.
- `src/controlegastos/repositorio`: interface genérica `Repositorio` e armazenamento das transações.
- `src/controlegastos/servico`: validação e utilitários.
- `src/controlegastos/app`: ponto de entrada e menu interativo.
- `docs`: documentação e roteiro inicial de testes.

O diagrama completo está em [`docs/diagrama-classes.md`](docs/diagrama-classes.md).

Ao iniciar, o programa executa a demonstração do enunciado, incluindo as
exceções E1 a E7 e a conferência do saldo de R$ 2.499,60. Em seguida, o menu
interativo continua usando a mesma conta demonstrada. Ele permite registrar,
atualizar e remover transações, consultar o saldo, exibir o extrato e criar uma
nova conta pela opção 6. A nova conta começa com saldo zero e passa a ser a
conta ativa; os dados da conta anterior deixam de ficar acessíveis nesta sessão.
Durante a demonstração, pressione Enter para avançar cada passo.
Valores podem ser informados com vírgula ou ponto decimal (por exemplo,
`125,50`); datas devem usar o formato `dd/MM/aaaa`.
