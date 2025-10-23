package com.Curso.JDBC;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CriadorTabela {
  public static void main(String[] args) {
    try (Connection conexao = ConexaoDB.conectar();
        Statement stmt = conexao.createStatement()) {

      // Definindo comando SQL para criar tabela
      String comandoSql = "CREATE TABLE produtos (" +
          "id_produto INTEGER PRIMARY KEY," +
          "nome_produto TEXT NOT NULL," +
          "quantidade INTEGER," +
          "preco REAL," +
          "status TEXT" +
          ");";

      System.out.println(comandoSql);

      // Executando SQL Statement
      stmt.execute(comandoSql);

      System.out.println("Tabela \"Produtos\" criada com sucesso!");
    } catch (SQLException e) {
      System.err.printf("Erro ao criar a tabela: %s\n\n", e.getMessage());
      e.printStackTrace();
    }
  }
}
