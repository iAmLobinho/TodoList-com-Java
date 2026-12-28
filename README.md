# ✅ Minhas Tarefas

Gerenciador de tarefas (todo list) em Java, com interface gráfica em Swing e sem bibliotecas externas.

## Modo Temas 
<table>
  <tr>
    <td align="center">
      <img src="assets/white.png" alt="Versão Branca" width="300">
    </td>
    <td align="center">
      <img src="assets/black.png" alt="Versão Preta" width="300">
    </td>
    <td align="center">
      <img src="assets/white+blue.png" alt="Versão White&Blue" width="300">
    </td>
  </tr>
  <tr>
    <td align="center"><sub>Branca</sub></td>
    <td align="center"><sub>Preta</sub></td>
    <td align="center"><sub>White & Blue</sub></td>
  </tr>
</table>



## Funcionalidades

- Adicionar, editar, concluir e excluir tarefas
- Filtros: todas, pendentes e concluídas
- Barra de progresso e contador de concluídas
- Três temas: colorido, branco e preto
- Salvamento automático em arquivo local

## Como executar

Pré-requisito: [JDK 17 ou superior](https://adoptium.net).

Baixe ou clone este repositório, abra o terminal na pasta do projeto e rode:

```bash
javac -encoding UTF-8 TodoApp.java
java TodoApp
```

## Como usar

| Ação | Como fazer |
|---|---|
| Adicionar | Digite a tarefa e aperte Enter |
| Concluir ou reabrir | Clique no círculo, ou selecione e aperte Espaço |
| Editar | Duplo clique, ou selecione e aperte Enter |
| Excluir | Clique no ×, ou selecione e aperte Delete |
| Trocar o tema | Botão no canto superior direito |

## Estrutura

- `TodoApp.java`: versão com interface gráfica
- `TodoList.java`: versão para terminal

As tarefas ficam em `tarefas.txt`, criado na pasta onde o programa é executado.

## Tecnologias

Java 17 e Swing.
