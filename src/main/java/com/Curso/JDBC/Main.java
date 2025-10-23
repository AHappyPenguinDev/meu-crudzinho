package com.Curso.JDBC;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Main {
  public static void main(String[] args) {
    try (Connection conexao = ConexaoDB.conectar()) {
      ProdutoDAO produtoDAO = new ProdutoDAO(conexao);

      // Lista todos os produtos (vazio neste ponto)
      mostrarProdutos(produtoDAO);

      Produto novoProduto1 = new Produto("Notebook", 10, 1999.99, "Em estoque");
      Produto novoProduto2 = new Produto("Smartphone", 11, 1999.99, "Em estoque");
      Produto novoProduto3 = new Produto("Tablet", 12, 1999.99, "Em estoque");

      System.out.printf("\nInserindo produtos...\n\n");

      produtoDAO.inserir(novoProduto1);
      produtoDAO.inserir(novoProduto2);
      produtoDAO.inserir(novoProduto3);

      // Lista produtos após inserção
      mostrarProdutos(produtoDAO);
      //
      // Consulta por id
      int id = 5;
      Produto produtoConsultado = produtoDAO.consultarPorId(id);
      if (produtoConsultado != null) {
        System.out.printf("Produto encontrado: %s\n", produtoConsultado.getNome());
      } else {
        System.out.printf("Item número %d não existe\n", id);
      }

      // Excluir por id
      // boolean resultado = produtoDAO.confirmarExcluirPorId(id);
      // System.out.printf("%s %s\n", resultado ?
      // produtoDAO.consultarPorId(id).getNome() : "Produto",
      // resultado ? "excluido com sucesso" : "não pôde ser removido");
      //
      // // Excluir todos
      // resultado = produtoDAO.confirmarExcluirTodos();
      // System.out.printf("%s\n",
      // resultado ? "Produtos excluidos com sucesso" : "Produtos não foram
      // excluidos");

    } catch (SQLException e) {
      System.err.printf("Erro ao consultar produto: %s\n", e.getMessage());
    }
  }

  private static void mostrarProdutos(ProdutoDAO produtoDAO) {
    List<Produto> todosProdutos = produtoDAO.obterTodosOsProdutos();
    int productCount = 0;
    System.out.println("\nListando todos os produtos:");
    if (todosProdutos.isEmpty()) {
      System.out.println("Nenhum produto encontrado");
    } else {
      for (Produto produto : todosProdutos) {
        productCount++;
        System.out.printf("%-12s%-5d%-5.2f%13s\n",
            produto.getNome(), produto.getQuantidade(), produto.getPreco(), produto.getStatus());
      }

      System.out.printf("\t%d produtos encontrados\n\n", productCount);
    }

  }
}
