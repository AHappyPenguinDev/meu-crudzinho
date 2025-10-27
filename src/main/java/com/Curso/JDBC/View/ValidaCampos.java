package com.Curso.JDBC.View;

import java.util.Map;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class ValidaCampos {
  Map<String, Node> nodesMap;

  /**
   * Valida se campo está vazio e se o conteúdo é do tipo esperado
   * 
   * @param nodesMap Um mapa com os nodes no pane
   */

  public ValidaCampos(Map<String, Node> nodesMap) {
    this.nodesMap = nodesMap;
  }

  // Usa hashmap para validar cada node, isso é bom porque posso adicionar mais
  // nodes no futuro tendo apenas que atualizar o nodekeys e o hashmap (Se o node
  // for textfield ou combobox)
  //

  /**
   * Valida todos os nodes e da feedback com css
   *
   * @return Retorna <code>true</code> se input for valido (contém valores certos
   *         e não é
   *         vazio) e <code>false</code> se não for
   */
  public boolean validarCampos() {
    String[] nodeKeys = { "produto", "quantidade", "preco", "status" };

    // Percorre todos os nodes
    int err = 0; // gambiarra para saber se deu erro e não ter que retornar antes de checar todos
    for (String key : nodeKeys) {
      Node node = nodesMap.get(key);
      // nodes

      System.out.println(node);
      // Valida campos de texto
      if (node instanceof TextField) {
        TextField field = (TextField) node;
        // Valida se todos os campos foram preenchidos
        if (field.getText().isBlank()) {
          addInvalid(node);
          err++;
        } else {
          addValid(node);
        }

        // Checa se numeros são validos
        if (key.equals("quantidade") || key.equals("preco"))
          // (Troca virgula por ponto)
          if (!isParsable(field.getText().replace(",", "."))) {
            System.out.printf("Numero não é parsable");
            addInvalid(node);
            err++;
          } else {
            System.out.printf("Numero é parsable");
            addValid(node);
          }
      }

      if (node instanceof ComboBox) {
        @SuppressWarnings("unchecked")
        ComboBox<String> box = (ComboBox<String>) node;
        // Valida se status foi selecionado
        if (box.getValue() == null) {
          System.out.println(box.getValue());
          addInvalid(node);
          err++;
        } else {
          addValid(node);

        }
      }

    }
    if (err > 0)
      return false;

    return true;
  }

  // Valida campos de texto
  // public boolean validarCampoTexto(TextField field) {
  //
  // // Valida se todos os campos foram preenchidos
  // if (field.getText().isBlank()) {
  // addInvalid(field);
  // return false;
  // } else {
  // addValid(field);
  // }
  //
  // // Checa se numeros são validos
  // String fieldName = field.getClass().getName();
  // System.out.printf("%nField Name: %s%n", fieldName);
  // if (fieldName.equals("quantidade") || fieldName.equals("preco"))
  // if (!isParsable(field.getText())) {
  // addInvalid(field);
  // return false;
  // } else {
  // addValid(field);
  // }
  //
  // return true;
  // }

  // valida se string é número valido
  private boolean isParsable(String str) {
    if (str.isEmpty())
      return false;

    if (str.charAt(str.length() - 1) == '.')
      return false;

    if (str.charAt(0) == '-') {
      if (str.length() == 1) {
        return false;
      }
      return withDecimalsParsing(str, 1);
    }
    return withDecimalsParsing(str, 0);
  }

  private static boolean withDecimalsParsing(final String str, final int beginIdx) {
    int decimalPoints = 0;
    for (int i = beginIdx; i < str.length(); i++) {
      final char ch = str.charAt(i);
      final boolean isDecimalPoint = ch == '.';
      if (isDecimalPoint) {
        decimalPoints++;
      }
      if (decimalPoints > 1) {
        return false;
      }
      if (!isDecimalPoint && !Character.isDigit(ch)) {
        return false;
      }
    }
    return true;
  }

  private void addValid(Node node) {
    node.getStyleClass().remove("invalid-field");
    node.getStyleClass().add("valid-field");
  }

  private void addInvalid(Node node) {
    node.getStyleClass().remove("valid-field");
    node.getStyleClass().add("invalid-field");
  }
}
