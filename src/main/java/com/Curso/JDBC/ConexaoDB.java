package com.Curso.JDBC;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB {
  private static final String URL_JDBC_PADRAO = "jdbc:sqlite:meu_banco_de_dados.db";

  // Método conectar padrão
  public static Connection conectar() {
    try {
      return DriverManager.getConnection(URL_JDBC_PADRAO);
    } catch (SQLException e) {
      System.err.printf("Erro ao conectar ao banco de dados: \t%s\n\nStack trace: \t", e.getMessage());
      e.printStackTrace();
      return null;
    }
  }

  public static Connection conectarGenerico(String url, String usuario, String senha) {
    try {
      return DriverManager.getConnection(url, usuario, senha);
    } catch (SQLException e) {
      System.err.printf("Erro ao conectar ao banco de dados: \t%s", e.getMessage());
      return null;
    }
  }
}
