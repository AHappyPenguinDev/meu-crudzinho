package com.Curso.JDBC;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ProdutoDAO {
  private final Connection CONEXAO_DB;
  private DatabaseMetaData dbMetaData;

  // Construtor que inicializa a conexão com o banco de dados
  public ProdutoDAO(Connection conexao) {
    this.CONEXAO_DB = conexao;
    try {
      dbMetaData = CONEXAO_DB.getMetaData();
    } catch (SQLException e) {
      System.out.printf("Não foi possivel retornar metadados do banco de dados");
    }
  }

  // Metodo para inserir um novo produto no banco de dados
  /**
   * @param produto Produto que deve ser inserido
   * @return Retorna true se item foi inserido com sucesso e false se item
   *         não foi inserido
   */
  public boolean inserir(Produto produto) {
    String sql = "INSERT INTO produtos (nome_produto, quantidade, preco, status) VALUES(?,?,?,?)";

    try (PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)) {
      System.out.printf("Inserindo \"%s\"\n", produto.getNome());
      stmt.setString(1, produto.getNome());
      stmt.setInt(2, produto.getQuantidade());
      stmt.setDouble(3, produto.getPreco());
      stmt.setString(4, produto.getStatus());
      if (stmt.executeUpdate() == 1)
        return true;
    } catch (SQLException e) {
      System.err.printf("Erro ao inserir produto: %s\n\n", e.getMessage());
    }
    return false;
  }

  // Consultar produto pelo seu ID
  public Produto consultarPorId(int id) {
    String sql = "SELECT * FROM produtos WHERE id_produto = ?";
    try (PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)) {
      try (ResultSet rs = stmt.executeQuery()) {
        stmt.setInt(1, id);
        if (rs.next()) {
          Produto produto = new Produto();
          produto.setId(rs.getInt("id_produto"));
          produto.setNome(rs.getString("nome_produto"));
          produto.setQuantidade(rs.getInt("quantidade"));
          produto.setPreco(rs.getDouble("preco"));
          produto.setStatus(rs.getString("status"));
          return produto;
        }
      }
    } catch (SQLException e) {
      System.err.printf("Erro ao consultar produto: %s\n\n", e.getMessage());
    }
    return null;
  }

  public List<Produto> obterTodosOsProdutos() {
    List<Produto> produtos = new ArrayList<>();
    String sql = "SELECT * FROM produtos";
    try (PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) {
        Produto produto = new Produto();
        produto.setId(rs.getInt("id_produto"));
        produto.setNome(rs.getString("nome_produto"));
        produto.setQuantidade(rs.getInt("quantidade"));
        produto.setPreco(rs.getDouble("preco"));
        produto.setStatus(rs.getString("status"));
        produtos.add(produto);
      }
      return produtos;
    } catch (SQLException e) {
      System.err.printf("Erro ao listar todos os itens %s:\n\n", e.getMessage());
    }
    return null;
  }

  /**
   * @param produto Produto com novos valores para ser atualizado na DB
   * @return Retorna true se produto foi atualizado e
   *         false se não foi
   */
  public boolean atualizarProduto(Produto produto) {
    String sql = "UPDATE produtos SET nome_produto = ?, quantidade = ?, preco = ?, status = ?" +
        "WHERE id_produto = ?";
    try (PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)) {
      stmt.setString(1, produto.getNome());
      stmt.setInt(2, produto.getQuantidade());
      stmt.setDouble(3, produto.getPreco());
      stmt.setString(4, produto.getStatus());
      stmt.setInt(5, produto.getId());
      if (stmt.executeUpdate() == 1)
        return true;
    } catch (SQLException e) {
      System.err.printf("Erro ao atualizar produtos: %s\n\n", e.getMessage());
    }
    return false;
  }

  // Trying to close the scanner will result in insanity, as closing it here will
  // not allow you to take input in
  // confirmarExcluirTodos, since System.in is also closed with scanner.close()
  // public boolean confirmarExcluirPorId(int id) {
  // // get product name
  // String sql = "SELECT * FROM produtos WHERE id_produto = ?";
  // try (ResultSet resultSetMetadata = dbMetaData.getTables(null, null, null, new
  // String[] { "TABLE" });
  // PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql);) {
  // // Checa se produto existe para evitar erros
  // if (consultarPorId(id) != null)
  // stmt.setInt(1, id);
  // try (ResultSet rs = stmt.executeQuery()) {
  // String nomeProduto = rs.getString("nome_produto");
  // String tableName = resultSetMetadata.getString("TABLE_NAME");
  // Scanner scanner = new Scanner(System.in);
  // System.out.printf("Do you really want to delete %s from %s ? (Type SIM/NÃO):
  // ", nomeProduto, tableName);
  // String escolha = scanner.next();
  //
  // if (escolha.equals("NAO") || escolha.equals("NÃO"))
  // return false;
  //
  // if (escolha.equals("SIM"))
  // if (excluirPorId(id))
  // return true;
  //
  // }
  // } catch (SQLException e) {
  // System.err.printf("Erro ao limpar tabela");
  // }
  // return false;
  // }
  //

  /**
   * 
   * @param id      O id do produto que deve ser excluido
   * @param escolha Deve ser SIM para confirmar a exclusão do item, ou NÃO
   *                para
   *                recusar
   * @return Retorna <code>true</code> se item foi deletado com sucesso e
   *         <code>false</code> se não foi
   */
  public boolean confirmarExcluirPorId(int id, String escolha) {
    if (escolha.equals("NÃO")) {
      return false;
    } else if (escolha.equals("SIM")) {
      return excluirPorId(id);
    }
    return false;
  }

  private boolean excluirPorId(int id) {
    String sql = "DELETE FROM produtos WHERE id_produto = ?";
    try (PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)) {
      stmt.setInt(1, id);
      int linhasAfetadas = stmt.executeUpdate();

      if (linhasAfetadas > 0)
        return true;
    } catch (SQLException e) {
      System.err.printf("Erro ao deletar produto %d: %s\n\n", id, e.getMessage());
    }

    return false;
  }

  /**
   * 
   * @param escolha Deve ser SIM para confirmar a exclusão de TODOS os itens da
   *                tabela ou NÃO para recusar
   * @return Retorna <code>true</code> se item foi deletado com sucesso e
   *         <code>false</code> se
   *         não foi
   */

  public boolean confirmarExcluirTodos(String escolha) {
    if (escolha.equals("NÃO")) {
      return false;
    } else if (escolha.equals("SIM")) {
      return excluirTodos();
    }
    return false;
  }

  // Tenta limpar tabela e retorna se conseguiu ou nao
  private boolean excluirTodos() {
    String sql = "DELETE FROM produtos";
    try (PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)) {
      int linhasAfetadas = stmt.executeUpdate();
      System.out.printf("%d linhas afetadas.\n", linhasAfetadas);

      if (linhasAfetadas > 0)
        return true;

    } catch (SQLException e) {
      System.err.printf("Erro ao deletar produtos: %s\n\n", e.getMessage());
    }
    return false;
  }
}
