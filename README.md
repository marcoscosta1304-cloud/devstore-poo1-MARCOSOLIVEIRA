# DevStore — Sistema de Gestão de Estoque e Vendas

**Aluno:** preencher com o nome completo  
**Matrícula:** preencher antes de entregar

Projeto individual da N2 de Programação Orientada a Objetos I, desenvolvido em Java puro. A interface usa `JOptionPane`; o mapa do galpão também pode ser visto no console do VS Code.

## Requisitos

- JDK 8 ou superior.
- Visual Studio Code com o Extension Pack for Java (recomendado).
- Não usa bibliotecas externas nem banco de dados.

## Executar no VS Code

1. Abra esta pasta no VS Code.
2. Abra `src/main/java/br/com/devstore/Main.java`.
3. Execute `Main.java` com **Run Java**.
4. Para consultar o mapa do galpão, mantenha o terminal/console do VS Code visível.

O estoque é carregado automaticamente de `estoque_devstore.txt` na inicialização. O arquivo é criado ou atualizado após cadastro, venda, entrada e remoção de produto.

## Compilar e executar no PowerShell

Na raiz do projeto:

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
java -cp out br.com.devstore.Main
```

## Executar os testes

Os testes automatizados usam apenas recursos padrão do Java:

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src\main\java,src\test\java | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
java -cp out br.com.devstore.DevStoreTest
```

## Módulos do projeto

| Módulo | Aula | Conteúdo aplicado |
|---|---:|---|
| 1 | 10 | Subclasse `Vestuario`, busca linear e menu `JOptionPane` |
| 2 | 11 | Matriz `Produto[][]` em `GalpaoEstoque` e mapa de posições livres/ocupadas |
| 3 | 12 | Bubble Sort por preço e Selection Sort por nome |
| 4 | 13 | Sobrescrita de `calcularPrecoFinal()`, vetor polimórfico e `instanceof` com downcasting |
| 5 | 14 | Classe abstrata `Produto`, interfaces `Vendavel` e `Promocional` e notas fiscais por subtipo |
| 6 | 15 | `ArrayList<Produto>`, busca, contagem e remoção por código |
| 7 | 16 | Exceções checadas `EstoqueEsgotadoException` e `CodigoInvalidoException` |
| 8 | 17 | Leitura e gravação em `estoque_devstore.txt` com `BufferedReader`, `BufferedWriter` e try-with-resources |
| 9 | 18 | Integração, testes e documentação |

Regras de preço demonstradas: eletrônicos recebem uma taxa de importação de 15% e vestuários aplicam o desconto promocional definido no cadastro. Se o professor fornecer percentuais diferentes, ajuste essas regras antes da entrega.

## Progresso e versionamento

O código-fonte cobre os requisitos listados no manual da N2. Para atender à avaliação formativa, associe cada módulo ao conteúdo efetivamente desenvolvido em aula, registre ao menos um commit claro no GitHub ao término de cada encontro e envie o link do repositório no AVA. Não crie commits retroativos para aulas que não correspondam ao trabalho realizado.

Sugestões de mensagens Conventional Commits, a usar somente quando cada módulo for realmente trabalhado:

```text
feat: adiciona produtos e busca linear por código
feat: mapeia produtos na matriz do galpão
feat: ordena estoque com bubble sort e selection sort
feat: aplica polimorfismo aos preços dos produtos
refactor: define produto abstrato e contratos de venda
refactor: migra estoque para ArrayList
feat: trata código inválido e estoque esgotado
feat: persiste estoque em arquivo texto
docs: integra módulos e documenta execução do DevStore
```

> Antes de entregar, confirme o nome/repositório GitHub exigido pelo professor, substitua a matrícula pelo seu dado real e inclua capturas de tela da execução, conforme o roteiro da N2.
