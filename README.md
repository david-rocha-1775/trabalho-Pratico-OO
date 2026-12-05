# Trabalho Prático de Orientação a Objetos

Aplicação de console para controle financeiro, conforme o [enunciado](enunciado.md).

## Compilação e execução

No Windows, a partir da raiz do projeto:

```powershell
New-Item -ItemType Directory -Force out
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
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

Ao iniciar, informe o nome do titular. O menu permite registrar, atualizar e
remover transações, consultar o saldo e exibir o extrato. Valores podem ser
informados com vírgula ou ponto decimal (por exemplo, `125,50`); datas devem
usar o formato `dd/MM/aaaa`.
