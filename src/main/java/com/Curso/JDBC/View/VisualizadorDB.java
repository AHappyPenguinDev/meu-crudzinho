package com.Curso.JDBC.View;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.Curso.JDBC.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.scene.input.KeyCode;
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
    statusComboBox.setPromptText("Estoque...");
    statusComboBox.getItems().addAll("Estoque normal", "Estoque baixo");

    adicionarButton = new Button("Adicionar");
    atualizarButton = new Button("Atualizar");
    excluirButton = new Button("Excluir");
    limparButton = new Button("Excluir todos");
    recarregarButton = new Button();

    // Desligados por padrão
    atualizarButton.setDisable(true);
    excluirButton.setDisable(true);

    buttonHbox = new HBox(8, adicionarButton, atualizarButton, excluirButton, limparButton, recarregarButton);
    buttonHbox.setPadding(new Insets(8, 0, 0, 0));

    // configura icone para botao recarregar
    String refreshImgPath = "com/Curso/JDBC/View/resources/refresh-16.gif";
    Image refreshImg = new Image(refreshImgPath);
    ImageView refreshImgView = new ImageView();
    refreshImgView.setRotate(90); // deixa icone horizontal
    refreshImgView.setImage(refreshImg);

    // Eu tava tentando deixar o botao do mesmo tamanho que os outro. Arruma a
    // validacao agr
    refreshImgView.setScaleX(1);
    refreshImgView.setScaleY(1);
    recarregarButton.setGraphic(refreshImgView);
    recarregarButton.setMinHeight(buttonHbox.getPrefHeight());
    recarregarButton.setPrefHeight(buttonHbox.getPrefHeight());

    // Cria hashmap para iterar pelos campos de texto
    Map<String, Node> nodesMap = new HashMap<>();
    nodesMap.put("produto", produtoTextField);
    nodesMap.put("quantidade", quantidadeTextField);
    nodesMap.put("preco", precoTextField);
    nodesMap.put("status", statusComboBox);

    // Possibiilita usar enter para selecionar a statusComboBox e seus elementos
    statusComboBox.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.ENTER) {
        if (!statusComboBox.isShowing()) {
          statusComboBox.show();
        } else {
          String selected = statusComboBox.getEditor().getText();
          for (String item : statusComboBox.getItems()) {
            if (item.equals(selected)) {
              statusComboBox.getSelectionModel().select(item);
              break;
            }
          }
        }
        event.consume();
      }
    });

    // Objeto validaCampos usado para validar campos e dar o feedback adequado
    ValidaCampos v = new ValidaCampos(nodesMap);

    // Seria usado para validar o campo cada vez que o usuario escreve
    // List<TextField> fieldList = new ArrayList<>();
    // fieldList.add(produtoTextField);
    // fieldList.add(quantidadeTextField);
    // fieldList.add(precoTextField);
    // for (TextField field : fieldList) {
    // field.setOnKeyPressed(e -> {
    // v.validarCampoTexto(field);
    // });
    // }

    // Eventos para os botoes
    adicionarButton.setOnAction(e -> {

      if (v.validarCampos()) {
        String preco = precoTextField.getText().replace(",", ".");
        Produto produto = new Produto();
        produto.setNome(produtoTextField.getText());
        produto.setStatus(statusComboBox.getValue());

        if (produtoDAO.inserir(produto)) {
          String mensagem = produto.getNome() + " adicionado com sucesso";
          System.out.println(mensagem);
          // Alert alert = new Alert(AlertType.INFORMATION, mensagem, ButtonType.OK);
          // alert.show();
          // atualiza tabela
          produtos.setAll(produtoDAO.obterTodosOsProdutos());
          limparCampos();
        } else {
          String mensagem = "Erro ao inserir" + produto.getNome();
          Alert alert = new Alert(AlertType.ERROR, mensagem, ButtonType.CLOSE);
          alert.show();
        }

        quantidadeTextField.getStyleClass().remove("invalid-field");

      } else {
        String mensagem = "Por favor preencha todos os campos";
        System.out.println(mensagem);
        // Alert alert = new Alert(AlertType.ERROR, mensagem, ButtonType.CLOSE);
        // alert.show();
      }
    });

    atualizarButton.setOnAction(e -> {
      Produto produtoSelecionado = tableView.getSelectionModel().getSelectedItem();
      if (produtoSelecionado != null) {
        if (v.validarCampos())
          produtoSelecionado.setNome(produtoTextField.getText());
        produtoSelecionado.setQuantidade(Integer.parseInt(quantidadeTextField.getText()));
        produtoSelecionado.setPreco(Double.parseDouble(precoTextField.getText()));
        produtoSelecionado.setStatus(statusComboBox.getValue());
        if (produtoDAO.atualizarProduto(produtoSelecionado)) {
          String mensagem = produtoSelecionado.getNome() + " atualizado com sucesso";
          System.out.println(mensagem);
          // Alert alert = new Alert(AlertType.INFORMATION, mensagem, ButtonType.OK);
          // alert.show();
          // atualiza tabela
          produtos.setAll(produtoDAO.obterTodosOsProdutos());
          limparCampos();
        }
        limparCampos();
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
            produtoDAO.confirmarExcluirPorId(produtoSelecionado.getId(), escolha);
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

    // Label testLabel = new Label("Este campo deve ser preenchido");
    // pane.add(testLabel, 1, 1);
    //
    // pane.getChildren().remove(testLabel);

    // Labels
    pane.add(produtoLabel, 0, 0);
    pane.add(quantidadeLabel, 0, 2);
    pane.add(precoLabel, 0, 4);
    pane.add(statusLabel, 0, 6);
    // Botões
    pane.add(buttonHbox, 0, 8);

    // Tabela
    pane.add(tableView, 0, 9);

    // Campos de texto
    pane.add(produtoTextField, 0, 1);
    pane.add(quantidadeTextField, 0, 3);
    pane.add(precoTextField, 0, 5);
    pane.add(statusComboBox, 0, 7);

    pane.setAlignment(Pos.CENTER);
    // Cria lista com textfields para validar input do usuario
    // List<Node> paneChildren = pane.getChildren();
    // for (int i = 0; i < paneChildren.size(); i++) {
    // List<TextField> textFieldList = new ArrayList<TextField>();
    // if (paneChildren.get(i) instanceof TextField)
    // textFieldList.add((TextField) paneChildren.get(i));
    // }

    cena = new Scene(pane, 400, 300);
    double tamanhoPalco = cena.widthProperty().doubleValue();
    System.out.printf("Tamanho palco: %.2f%n", tamanhoPalco);
    tableView.setPrefWidth(tamanhoPalco + 200);

    // Configura css
    String css = this.getClass().getResource("style.css").toExternalForm();
    cena.getStylesheets().add(css);

    palco.setTitle("Visualizador DB");
    palco.setScene(cena);
    palco.show();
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
