package com.Curso.JDBC.View;

import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.Curso.JDBC.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * VisualizadorDB
 */
public class VisualizadorDB extends Application {
  private GridPane pane;
  private Scene cena;
  private Label produtoLabel, quantidadeLabel, precoLabel, statusLabel;
  private TextField produtoTextField, quantidadeTextField, precoTextField;
  private ComboBox<String> statusComboBox;
  private HBox produtoHBox;
  private HBox quantidadeHbox;
  private HBox precoHBox;
  private HBox statusHBox;
  private HBox buttonHbox;
  private Button adicionarButton, atualizarButton, excluirButton, limparButton, recarregarButton;

  private TableView<Produto> tableView;

  @Override
  public void start(Stage palco) {

    Connection conexaoDB = ConexaoDB.conectar();
    ProdutoDAO produtoDAO = new ProdutoDAO(conexaoDB);

    // Carrega todos os produtos do banco de dados
    ObservableList<Produto> produtos = FXCollections.observableArrayList(produtoDAO.obterTodosOsProdutos());
    pane = new GridPane();

    pane.setPadding(new Insets(8, 8, 8, 8));
    pane.setVgap(8);
    pane.setHgap(8);

    produtoLabel = new Label("Produto");
    quantidadeLabel = new Label("Quantidade");
    precoLabel = new Label("Preço");
    statusLabel = new Label("Status");
    produtoTextField = new TextField();
    quantidadeTextField = new TextField();
    precoTextField = new TextField();
    statusComboBox = new ComboBox<String>();
    statusComboBox.getItems().addAll("Estoque normal", "Estoque baixo");

    adicionarButton = new Button("Adicionar");
    atualizarButton = new Button("Atualizar");
    excluirButton = new Button("Excluir");
    limparButton = new Button("Excluir todos");
    recarregarButton = new Button();

    // Desligados por padrão
    atualizarButton.setDisable(true);
    excluirButton.setDisable(true);

    // configura icone para botao recarregar
    String refreshImgPath = "com/Curso/JDBC/View/resources/refresh-16.gif";
    Image refreshImg = new Image(refreshImgPath);
    ImageView refreshImgView = new ImageView();
    refreshImgView.setRotate(90); // deixa icone horizontal
    refreshImgView.setImage(refreshImg);
    recarregarButton.setGraphic(refreshImgView);

    // Configura Hboxes da area de input

    produtoHBox = new HBox(8, produtoLabel, produtoTextField);
    quantidadeHbox = new HBox(8, quantidadeLabel, quantidadeTextField);
    precoHBox = new HBox(8, precoLabel, precoTextField);
    statusHBox = new HBox(8, statusLabel, statusComboBox);
    buttonHbox = new HBox(8, adicionarButton, atualizarButton, excluirButton, limparButton, recarregarButton);

    produtoHBox.setSpacing(35);
    quantidadeHbox.setSpacing(35);
    precoHBox.setSpacing(35);
    statusHBox.setSpacing(35);
    buttonHbox.setSpacing(35);

    Map<String, Node> nodesMap = new HashMap<>();
    nodesMap.put("produto", produtoTextField);
    nodesMap.put("quantidade", quantidadeTextField);
    nodesMap.put("preco", precoTextField);
    nodesMap.put("status", statusComboBox);

    // Eventos para os botoes
    adicionarButton.setOnAction(e -> {

      if (validaCampos(nodesMap)) {
        String preco = precoTextField.getText().replace(",", ".");
        Produto produto = new Produto();
        produto.setNome(produtoTextField.getText());
        produto.setStatus(statusComboBox.getValue());

        try {

        } catch (NumberFormatException numEx) {

        }

        if (produtoDAO.inserir(produto)) {
          String mensagem = produto.getNome() + " adicionado com sucesso";
          Alert alert = new Alert(AlertType.INFORMATION, mensagem, ButtonType.OK);
          alert.show();
          // atualiza tabela
          produtos.setAll(produtoDAO.obterTodosOsProdutos());
          limparCampos();
        } else {
          String mensagem = "Erro ao inserir" + produto.getNome();
          Alert alert = new Alert(AlertType.ERROR, mensagem, ButtonType.CLOSE);
          alert.show();
        }

      } else {
        String mensagem = "Por favor preencha todos os campos";
        Alert alert = new Alert(AlertType.ERROR, mensagem, ButtonType.CLOSE);
        alert.show();
      }
    });

    atualizarButton.setOnAction(e -> {
      Produto produtoSelecionado = tableView.getSelectionModel().getSelectedItem();
      if (produtoSelecionado != null) {
        if (validaCampos(nodesMap))
          produtoSelecionado.setNome(produtoTextField.getText());
        produtoSelecionado.setQuantidade(Integer.parseInt(quantidadeTextField.getText()));
        produtoSelecionado.setPreco(Double.parseDouble(precoTextField.getText()));
        produtoSelecionado.setStatus(statusComboBox.getValue());
        if (produtoDAO.atualizarProduto(produtoSelecionado)) {
          String mensagem = produtoSelecionado.getNome() + " atualizado com sucesso";
          Alert alert = new Alert(AlertType.INFORMATION, mensagem, ButtonType.OK);
          alert.show();
          // atualiza tabela
          produtos.setAll(produtoDAO.obterTodosOsProdutos());
          limparCampos();
        }
        limparCampos();
      } else if (produtoSelecionado == null) {
        Alert alert = new Alert(AlertType.ERROR, "Por favor selecione um produto primeiro", ButtonType.CLOSE);
        alert.show();
      }
    });

    excluirButton.setOnAction(e -> {
      Produto produtoSelecionado = tableView.getSelectionModel().getSelectedItem();

      // Prompta usuario se quer mesmo deletar produto atraves de alerts
      if (produtoSelecionado != null) {
        String mensagemDeletar = "Você tem certeza que quer deletar " + produtoSelecionado.getNome() + "?";
        Alert alert = new Alert(AlertType.WARNING, mensagemDeletar, new ButtonType("SIM"), new ButtonType("NÃO"));
        alert.showAndWait().ifPresent(a -> {
          String escolha = a.getText();
          if (escolha.equals("SIM")) {
            String mensagemAposDeletar = produtoSelecionado.getNome() + " deletado com sucesso";
            produtoDAO.confirmarExcluirPorId(produtoSelecionado.getId(), escolha);
            Alert produtoDeletadoAlert = new Alert(AlertType.INFORMATION, mensagemAposDeletar, ButtonType.OK);
            produtoDeletadoAlert.show();
          } else if (escolha.equals("NÃO"))
            produtoDAO.confirmarExcluirPorId(produtoSelecionado.getId(), escolha);
        });
        // atualiza tabela
        produtos.setAll(produtoDAO.obterTodosOsProdutos());
        limparCampos();
      } else if (produtoSelecionado == null) {
        Alert alert = new Alert(AlertType.ERROR, "Por favor selecione um item primeiro", ButtonType.CLOSE);
        alert.show();
      }
    });

    limparButton.setOnAction(e -> {
      String mensagemDeletar = "Você tem certeza que quer deletar TODOS os produtos?";
      Alert alert = new Alert(AlertType.WARNING, mensagemDeletar, new ButtonType("SIM"), new ButtonType("NÃO"));
      alert.showAndWait().ifPresent(a -> {
        String escolha = a.getText();
        if (escolha.equals("SIM")) {
          produtoDAO.confirmarExcluirTodos(escolha);
        } else if (escolha.equals("NÃO"))
          produtoDAO.confirmarExcluirTodos(escolha);
      });
      // atualiza tabela
      produtos.setAll(produtoDAO.obterTodosOsProdutos());
      limparCampos();

    });

    recarregarButton.setOnAction(e -> {
      produtos.setAll(produtoDAO.obterTodosOsProdutos());
    });

    // Cria tabela
    tableView = new TableView<>();
    tableView.setItems(produtos);
    tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    List<TableColumn<Produto, ?>> columns = List.of(
        criarColuna("ID", "id"),
        criarColuna("Produto", "nome"),
        criarColuna("Quantidade", "quantidade"),
        criarColuna("Preço", "preco"),
        criarColuna("Status", "status"));
    tableView.getColumns().addAll(columns);

    // Event handler para tabela
    tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
      if (newValue != null) {
        // Quando tabela é clicada, atualiza campos de texto
        produtoTextField.setText(newValue.getNome());
        quantidadeTextField.setText(String.valueOf(newValue.getQuantidade()));
        precoTextField.setText(String.valueOf(newValue.getPreco()));
        statusComboBox.setValue(newValue.getStatus());

        // Liga botões quando item é selecionado
        atualizarButton.setDisable(false);
        excluirButton.setDisable(false);
      }

      // Quando usuario deseleciona campo, desabilita botões e limpa campos de texto
      if (newValue == null) {
        atualizarButton.setDisable(true);
        excluirButton.setDisable(true);
        limparCampos();
      }

      System.out.printf("%nNew value is: %s%n", newValue);
    });

    // // Labels
    // pane.add(produtoLabel, 0, 0);
    // pane.add(quantidadeLabel, 0, 1);
    // pane.add(precoLabel, 0, 2);
    // pane.add(statusLabel, 0, 3);

    // Hboxes area input
    pane.add(produtoHBox, 0, 1);
    pane.add(quantidadeHbox, 0, 2);
    pane.add(precoHBox, 0, 3);
    pane.add(statusHBox, 0, 4);

    // Hbox botões
    pane.add(buttonHbox, 0, 4);

    // Tabela
    pane.add(tableView, 0, 5);

    // Cria lista com textfields para validar input do usuario
    // List<Node> paneChildren = pane.getChildren();
    // for (int i = 0; i < paneChildren.size(); i++) {
    // List<TextField> textFieldList = new ArrayList<TextField>();
    // if (paneChildren.get(i) instanceof TextField)
    // textFieldList.add((TextField) paneChildren.get(i));
    // }

    cena = new Scene(pane, 600, 300);
    palco.setTitle("Visualizador DB");
    palco.setScene(cena);
    palco.show();
  }

  /**
   * 
   * @param nodesMap Um mapa com os nodes no pane
   * @return Retorna true se input for valido (contém valores certos e não é
   *         vazio)
   */

  // Usa hashmap para validar cada node, isso é bom porque posso adicionar mais
  // nodes no futuro tendo apenas que atualizar o nodekeys e o hashmap (Se o node
  // for textfield ou combobox)
  private boolean validaCampos(Map<String, Node> nodesMap) {
    String[] nodeKeys = { "produto", "quantidade", "preco", "status" };

    // Percorre todos os nodes
    for (String key : nodeKeys) {
      Node node = nodesMap.get(key);

      // Valida campos de texto
      if (node instanceof TextField) {
        TextField field = (TextField) node;
        // Valida se todos os campos foram preenchidos
        if (field.getText().isBlank())
          return false;

        // Checa se numeros são validos
        if (key.equals("quantidade") || key.equals("preco"))
          if (!isParsable(field.getText())) {
            field.getStylesheets().add("invalid-field");
          }
      }

      if (node instanceof ComboBox) {
        @SuppressWarnings("unchecked")
        ComboBox<String> box = (ComboBox<String>) node;
        // Valida se status foi selecionado
        if (box.getValue() == null)
          return false;
      }

    }
    return true;
  }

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

  private void limparCampos() {
    produtoTextField.clear();
    quantidadeTextField.clear();
    precoTextField.clear();
    statusComboBox.setValue(null);
  }

  /**
   * Cria uma coluna para a TableView.
   * 
   * @param title    O título da coluna que será exibido no cabeçalho.
   * @param property A propriedade do objeto Produto que esta coluna deve exibir.
   * @return A coluna configurada para a TableView.
   */
  private TableColumn<Produto, String> criarColuna(String title, String property) {
    TableColumn<Produto, String> col = new TableColumn<>(title);
    col.setCellValueFactory(new PropertyValueFactory<>(property)); // Define a propriedade da coluna
    return col;
  }

  public static void main(String[] args) {
    Application.launch(args);
  }
}
