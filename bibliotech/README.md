# BiblioTech
​
Sistema de emprestimo de livros para a biblioteca do campus.
​
## 1. O projeto
​
O cliente é a biblioteca do campus. O sistema resolve o problema de organizar livros, leitores, empréstimos e devoluções, facilitando o trabalho das bibliotecárias e dos leitores.

## 2. Historias de usuario
​
| # | Historia de usuario |
|---|---|
| HU01 | Como leitor, quero consultar a disponibilidade de um livro, para saber se posso pega-lo emprestado sem ir ate o balcao. |
| HU02 | Como leitor, quero devolver um livro, para nao ficar com pendencia na biblioteca. |
| HU03 | Como bibliotecaria, quero registrar um emprestimo, para saber quem esta com cada exemplar. |
| HU04 | Como bibliotecaria, quero cadastrar um livro novo, para que ele possa ser encontrado no sistema. |
| HU05 | Como bibliotecaria, quero ver os emprestimos atrasados, para cobrar a devolucao. |

## 3. Requisitos
​
### Requisitos funcionais
​
| # | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecaria cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que a bibliotecaria cadastre um leitor. | regra de acesso: so quem tem cadastro leva livro |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que a bibliotecaria registre a devolucao de um livro. | HU02 |
| RF05 | O sistema deve permitir que a bibliotecaria registre o emprestimo de um livro. | HU03 |
| RF06 | O sistema deve permitir que a bibliotecária consulte os livros atualmente emprestados. | HU05 |
​
### Requisitos nao funcionais
​
| # | Requisito nao funcional |
|---|---|
| RNF01 | A consulta de disponibilidade deve responder em menos de 3 segundos. |
| RNF02 | Somente usuarios identificados como bibliotecarios podem alterar o acervo. |

## 5. O que o codigo devolveu ao diagrama (Aula 37)

- Livro ganhou o atributo disponivel: Boolean, porque estaDisponivel()prescisa guardar o estado.
- Leitor ganhou livrosEmMaos: int, porque podePegarEmprestado() compara com o limite.

## 6. Persistência de Dados

- O banco de dados utilizado foi o mariaDB que é uma banco de dados relacional que armazena as informações de cada livro.

- A classe Conexao é responsável por conectar o sistema ao banco de dados, utilizando as variáveis de ambiente DB_USER e DB_PASSWORD para obter o usuário e a senha de acesso.

- A classe LivroDAO cuida das operações com os livros no banco de dados, como cadastrar, consultar, atualizar e excluir registros.

- Os testes são realizados executando a classe de teste de conexão e, depois, os testes de persistência, verificando se os dados são salvos e manipulados corretamente.

- Antes de executar os testes, é necessário configurar as variáveis de ambiente e garantir que o banco de dados esteja funcionando.



## Banco de dados: como recriar

A estrutura está definida no arquivo `banco.sql`. No Codespace, dentro da pasta `bibliotech`

```
sudo service mariadb start
sudo mariadb < banco.sql
```

O arquivo cria o banco `bibliotech` e a tabela `livros`, ja com a coluna `capa`. O usuario `bibliotech` e a senha dele não estão no arquivo: crie como na AUla 42 e informe pelas variavies `DB_USER` e `DB_PASSWORD`.

## Correções da Aula 47

| **#** | **Sintoma** | **Causa** | **Onde corrigi** | **Como verifico** |
|---|---|---|---|---|
| P1 | Alguns livros apareciam como emprestados mesmo quando deveriam estar disponíveis. | O construtor responsável por receber o ID do livro não estava definindo corretamente sua disponibilidade. | `Livro.java` — construtor com ID. | Consultar um livro cadastrado e verificar se ele aparece como disponível. |
| P2 | Ao tentar executar um `ALTER TABLE`, o banco apresentava o erro 1142. | O usuário `bibliotech` não tinha permissão para fazer alterações na estrutura da tabela. | Permissões do MariaDB. | Executar novamente o comando `ALTER TABLE` e verificar se funciona. |
| P3 | O cadastro de livros apresentava erros de compilação depois da implementação da validação. | A chamada do método estava passando parâmetros diferentes dos que ele esperava receber. | `Biblioteca.java` e chamada do cadastro. | Compilar o projeto e testar o cadastro com informações corretas e incorretas. |
| P4 | Ao tentar pesquisar um livro com o banco desligado, o sistema informava que ele não havia sido encontrado. | O DAO não diferenciava uma falha de conexão de uma pesquisa sem resultados. | `LivroDAO.java`, `PersistenciaException.java` e `TelaLivros.java`. | Desligar o MariaDB, realizar uma pesquisa e verificar se o sistema mostra uma mensagem informando o problema de conexão. |


## Leitores (Aula 48)

O cadastro de leitores passou a morar no banco. O caminho de um leitor, da tabela ate a janela:

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `leitores`) | guarda nome, matricula (sem repeticao) e limite de emprestimos |
| classe | `Leitor.java` | o leitor em Java, agora com o `id` que o banco deu |
| DAO | `LeitorDAO.java` | cadastra, busca por matricula, lista e exclui |
| regras | `ValidadorLeitor.java` | nome e matricula obrigatorios, limite de 1 a 5 |
| janela | `TelaLeitores.java` | formulario de cadastro e tabela dos leitores |
| teste | `TesteLeitores.java` | 7 verificacoes do RF02 contra o banco |

Para conferir:

```
sudo mariadb < banco.sql
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteLeitores
java -cp ".:lib/*" TelaLeitores
```

O que ainda falta: registrar emprestimo e devolucao no banco (hoje eles so existem na memoria, na `TelaBiblioteca`) e os relatorios

## Emprestimos (Aula 49)

O emprestimo e a devolucao passaram a morar no banco. Um livro esta disponivel quando nao existe emprestimo dele sem data de devolucao: a disponibilidade deixou de ser um atributo e virou uma pergunta ao banco.

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `emprestimos`) | liga um livro a um leitor, com a data da retirada, o prazo e a data da devolucao; duas chaves estrangeiras |
| regras | `EmprestimoDAO.registrarEmprestimo()` | recusa, com o motivo: livro que nao existe, leitor que nao existe, livro ja emprestado, leitor no limite |
| DAO | `EmprestimoDAO.java` | registra emprestimo e devolucao, responde se um livro esta disponivel, lista os emprestados agora |
| janela | `TelaEmprestimos.java` | o balcao: emprestar, devolver e ver quem esta com cada livro |
| teste | `TesteEmprestimos.java` | 15 verificacoes de RF03, RF04 e RF05 contra o banco |

O prazo de devolucao e de 7 dias (`EmprestimoDAO.PRAZO_DIAS`).

Para conferir:

```
sudo mariadb < banco.sql
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteEmprestimos
java -cp ".:lib/*" TelaEmprestimos
```

O que ainda falta: os relatorios (quem esta atrasado, a situacao do acervo) e uma tela que junte as janelas. A `TelaBiblioteca` da Aula 40 continua no projeto, mas trabalha so na memoria.

## O BiblioTech completo (Aula 50)

As secoes 6 a 8, acima, descrevem a primeira versao do sistema (Aula 41), que trabalhava so na memoria. Esta secao descreve o sistema como ele e hoje, com banco de dados.

### Como executar

No Codespace, dentro da pasta `bibliotech`:

```
sudo service mariadb start
sudo mariadb < banco.sql
export DB_USER=bibliotech
read -rs -p "Senha do banco: " DB_PASSWORD; echo; export DB_PASSWORD
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TelaPrincipal
```

A `TelaPrincipal` abre na area de trabalho do Codespace (porta 6080) e tem um botao para cada janela: Livros, Leitores, Emprestimos e Relatorios.

### Requisitos, onde estao e como verifico

| # | O que o sistema faz | Onde esta | Como verifico |
|---|---|---|---|
| RF01 | cadastrar um livro | `LivroDAO`, `TelaCadastroLivro` | `TesteCorrecoes` |
| RF02 | cadastrar um leitor | `LeitorDAO`, `TelaLeitores` | `TesteLeitores` |
| RF03 | consultar a disponibilidade de um livro | `EmprestimoDAO.livroDisponivel()`; relatorio Acervo e situacao | `TesteEmprestimos`, `TesteRelatorios` |
| RF04 | registrar a devolucao | `EmprestimoDAO.registrarDevolucao()`, `TelaEmprestimos` | `TesteEmprestimos` |
| RF05 | registrar o emprestimo | `EmprestimoDAO.registrarEmprestimo()`, `TelaEmprestimos` | `TesteEmprestimos` |
| HU05 | ver os emprestimos atrasados | `RelatorioDAO.emprestimosAtrasados()`, `TelaRelatorios` | `TesteRelatorios` |

Os quatro relatorios: Acervo e situacao, Emprestados agora, Atrasados e Por leitor.

Para rodar todos os testes:

```
java -cp ".:lib/*" TesteCorrecoes
java -cp ".:lib/*" TesteLeitores
java -cp ".:lib/*" TesteEmprestimos
java -cp ".:lib/*" TesteRelatorios
java TesteRequisitos
```

### O que o BiblioTech ainda nao faz

- RNF02: nao ha login. Qualquer pessoa que abre o sistema pode cadastrar, emprestar e devolver.
- Dois balcoes ao mesmo tempo: o emprestimo pergunta e depois grava, sem transacao.
- Renovar emprestimo, cobrar multa e excluir leitor pela janela.
- A `TelaBiblioteca` da Aula 40 continua no projeto como registro da primeira versao; ela nao usa o banco.
