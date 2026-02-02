package com.financeiro.desktop;

import javafx.beans.property.*;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MainView {

    // Ajuste aqui se mudar a porta do backend
    private final ApiClient api = new ApiClient("http://localhost:8081");
    // Demo: usa sempre o usuário 1 (você pode criar pelo app na aba Usuários)
    private final LongProperty usuarioId = new SimpleLongProperty(1);

    private final BorderPane root = new BorderPane();

    // Tabelas
    private final TableView<UsuarioRow> usuariosTable = new TableView<>();
    private final TableView<CategoriaRow> categoriasTable = new TableView<>();
    private final TableView<TransacaoRow> transacoesTable = new TableView<>();

    private final Label saldoLabel = new Label("Saldo: R$ 0,00");

    public MainView() {
        root.setPadding(new Insets(10));

        TabPane tabs = new TabPane(
                usuariosTab(),
                categoriasTab(),
                transacoesTab()
        );
        root.setCenter(tabs);

        HBox top = new HBox(12);
        top.setPadding(new Insets(0, 0, 10, 0));
        Label userLbl = new Label("Usuário atual (ID):");
        TextField userIdField = new TextField("1");
        userIdField.setPrefWidth(80);

        Button applyUser = new Button("Aplicar");
        applyUser.setOnAction(e -> {
            try {
                long id = Long.parseLong(userIdField.getText().trim());
                usuarioId.set(id);
                refreshSaldo();
                refreshTransacoes();
            } catch (Exception ex) {
                alert("ID inválido", ex.getMessage());
            }
        });

        Button refreshAll = new Button("Atualizar tudo");
        refreshAll.setOnAction(e -> {
            refreshUsuarios();
            refreshCategorias();
            refreshTransacoes();
            refreshSaldo();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        top.getChildren().addAll(userLbl, userIdField, applyUser, refreshAll, spacer, saldoLabel);
        root.setTop(top);

        // initial load
        refreshUsuarios();
        refreshCategorias();
        refreshTransacoes();
        refreshSaldo();
    }

    public Parent getRoot() {
        return root;
    }

    private Tab usuariosTab() {
        Tab tab = new Tab("Usuários");
        tab.setClosable(false);

        TableColumn<UsuarioRow, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> c.getValue().idProperty());
        id.setPrefWidth(60);

        TableColumn<UsuarioRow, String> nome = new TableColumn<>("Nome");
        nome.setCellValueFactory(c -> c.getValue().nomeProperty());
        nome.setPrefWidth(250);

        TableColumn<UsuarioRow, String> email = new TableColumn<>("Email");
        email.setCellValueFactory(c -> c.getValue().emailProperty());
        email.setPrefWidth(300);

        usuariosTable.getColumns().setAll(id, nome, email);
        usuariosTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TextField nomeField = new TextField();
        nomeField.setPromptText("Nome");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        Button criar = new Button("Criar usuário");
        criar.setOnAction(e -> {
            String n = nomeField.getText().trim();
            String em = emailField.getText().trim();
            if (n.isEmpty() || em.isEmpty()) {
                alert("Campos obrigatórios", "Preencha nome e email.");
                return;
            }
            try {
                String json = "{\"nome\": \"" + escape(n) + "\", \"email\": \"" + escape(em) + "\"}";
                api.postJson("/api/usuarios", json);
                nomeField.clear();
                emailField.clear();
                refreshUsuarios();
            } catch (Exception ex) {
                alert("Erro ao criar usuário", ex.getMessage());
            }
        });

        Button usarSelecionado = new Button("Usar ID selecionado");
        usarSelecionado.setOnAction(e -> {
            UsuarioRow r = usuariosTable.getSelectionModel().getSelectedItem();
            if (r == null) return;
            usuarioId.set(r.getId());
            refreshSaldo();
            refreshTransacoes();
            alert("Usuário atual definido", "Agora usando usuário ID " + r.getId());
        });

        HBox form = new HBox(10, nomeField, emailField, criar, usarSelecionado);
        form.setPadding(new Insets(10, 0, 0, 0));

        VBox box = new VBox(10, usuariosTable, form);
        tab.setContent(box);
        return tab;
    }

    private Tab categoriasTab() {
        Tab tab = new Tab("Categorias");
        tab.setClosable(false);

        TableColumn<CategoriaRow, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> c.getValue().idProperty());
        id.setPrefWidth(60);

        TableColumn<CategoriaRow, String> nome = new TableColumn<>("Nome");
        nome.setCellValueFactory(c -> c.getValue().nomeProperty());
        nome.setPrefWidth(260);

        TableColumn<CategoriaRow, String> tipo = new TableColumn<>("Tipo");
        tipo.setCellValueFactory(c -> c.getValue().tipoProperty());
        tipo.setPrefWidth(120);

        categoriasTable.getColumns().setAll(id, nome, tipo);
        categoriasTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TextField nomeField = new TextField();
        nomeField.setPromptText("Nome da categoria");
        ComboBox<String> tipoBox = new ComboBox<>(FXCollections.observableArrayList("RECEITA", "DESPESA"));
        tipoBox.getSelectionModel().selectFirst();

        Button criar = new Button("Criar categoria");
        criar.setOnAction(e -> {
            String n = nomeField.getText().trim();
            String t = tipoBox.getValue();
            if (n.isEmpty()) {
                alert("Campo obrigatório", "Informe o nome.");
                return;
            }
            try {
                String json = "{\"nome\": \"" + escape(n) + "\", \"tipo\": \"" + t + "\"}";
                api.postJson("/api/categorias", json);
                nomeField.clear();
                refreshCategorias();
            } catch (Exception ex) {
                alert("Erro ao criar categoria", ex.getMessage());
            }
        });

        HBox form = new HBox(10, nomeField, tipoBox, criar);
        form.setPadding(new Insets(10, 0, 0, 0));

        VBox box = new VBox(10, categoriasTable, form);
        tab.setContent(box);
        return tab;
    }

    private Tab transacoesTab() {
        Tab tab = new Tab("Transações");
        tab.setClosable(false);

        TableColumn<TransacaoRow, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> c.getValue().idProperty());
        id.setPrefWidth(60);

        TableColumn<TransacaoRow, String> data = new TableColumn<>("Data");
        data.setCellValueFactory(c -> c.getValue().dataProperty());
        data.setPrefWidth(120);

        TableColumn<TransacaoRow, String> descricao = new TableColumn<>("Descrição");
        descricao.setCellValueFactory(c -> c.getValue().descricaoProperty());
        descricao.setPrefWidth(300);

        TableColumn<TransacaoRow, String> tipo = new TableColumn<>("Tipo");
        tipo.setCellValueFactory(c -> c.getValue().tipoProperty());
        tipo.setPrefWidth(100);

        TableColumn<TransacaoRow, String> valor = new TableColumn<>("Valor");
        valor.setCellValueFactory(c -> c.getValue().valorProperty());
        valor.setPrefWidth(120);

        TableColumn<TransacaoRow, String> categoria = new TableColumn<>("Categoria");
        categoria.setCellValueFactory(c -> c.getValue().categoriaProperty());
        categoria.setPrefWidth(180);

        transacoesTable.getColumns().setAll(id, data, descricao, tipo, valor, categoria);
        transacoesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TextField descField = new TextField();
        descField.setPromptText("Descrição");

        TextField valorField = new TextField();
        valorField.setPromptText("Valor (ex: 120.50)");

        DatePicker dataPicker = new DatePicker(LocalDate.now());

        ComboBox<String> tipoBox = new ComboBox<>(FXCollections.observableArrayList("RECEITA", "DESPESA"));
        tipoBox.getSelectionModel().selectFirst();

        ComboBox<CategoriaRow> catBox = new ComboBox<>();
        catBox.setPrefWidth(220);
        catBox.setPromptText("Categoria");

        Button recarregarCats = new Button("Recarregar categorias");
        recarregarCats.setOnAction(e -> loadCategoriasInCombo(catBox));

        Button registrar = new Button("Registrar");
        registrar.setOnAction(e -> {
            try {
                CategoriaRow cat = catBox.getValue();
                if (cat == null) {
                    alert("Categoria obrigatória", "Selecione uma categoria.");
                    return;
                }

                BigDecimal v = new BigDecimal(valorField.getText().trim());
                String d = descField.getText().trim();
                if (d.isEmpty()) d = "(sem descrição)";

                String json = "{"
                        + "\"descricao\": \"" + escape(d) + "\","
                        + "\"valor\": " + v.toPlainString() + ","
                        + "\"data\": \"" + dataPicker.getValue() + "\","
                        + "\"tipo\": \"" + tipoBox.getValue() + "\""
                        + "}";

                api.postJsonWithParams(
                        "/api/transacoes?usuarioId=" + usuarioId.get() + "&categoriaId=" + cat.getId(),
                        json
                );

                descField.clear();
                valorField.clear();
                dataPicker.setValue(LocalDate.now());

                // ✅ aqui é onde atualiza a tabela e o saldo
                refreshTransacoes();
                refreshSaldo();

            } catch (Exception ex) {
                alert("Erro ao registrar", ex.getMessage());
            }
        });

        HBox form = new HBox(10, descField, valorField, dataPicker, tipoBox, catBox, recarregarCats, registrar);
        form.setPadding(new Insets(10, 0, 0, 0));

        VBox box = new VBox(10, transacoesTable, form);
        tab.setContent(box);

        loadCategoriasInCombo(catBox);
        return tab;
    }

    private void loadCategoriasInCombo(ComboBox<CategoriaRow> catBox) {
        try {
            String json = api.get("/api/categorias");
            List<Map<String, String>> list = SimpleJson.parseArrayOfObjects(json);

            ObservableList<CategoriaRow> rows = FXCollections.observableArrayList();
            for (Map<String, String> m : list) {
                String id = m.get("id");
                String nome = m.get("nome");
                String tipo = m.get("tipo");
                if (id == null || nome == null) continue;

                rows.add(new CategoriaRow(
                        Long.parseLong(id),
                        nome,
                        tipo == null ? "" : tipo
                ));
            }

            catBox.setItems(rows);
            if (!rows.isEmpty()) catBox.getSelectionModel().selectFirst();

        } catch (Exception ex) {
            alert("Não foi possível carregar categorias", ex.getMessage() + "\n\nDica: inicie o backend primeiro.");
        }
    }

    private void refreshUsuarios() {
        try {
            String json = api.get("/api/usuarios");
            List<Map<String, String>> list = SimpleJson.parseArrayOfObjects(json);

            ObservableList<UsuarioRow> rows = FXCollections.observableArrayList();
            for (Map<String, String> m : list) {
                String id = m.get("id");
                String nome = m.get("nome");
                String email = m.get("email");
                if (id == null) continue;

                rows.add(new UsuarioRow(
                        Long.parseLong(id),
                        nome == null ? "" : nome,
                        email == null ? "" : email
                ));
            }

            usuariosTable.setItems(rows);

        } catch (Exception ex) {
            alert("Erro ao carregar usuários", ex.getMessage() + "\n\nDica: inicie o backend primeiro.");
        }
    }

    private void refreshCategorias() {
        try {
            String json = api.get("/api/categorias");
            List<Map<String, String>> list = SimpleJson.parseArrayOfObjects(json);

            ObservableList<CategoriaRow> rows = FXCollections.observableArrayList();
            for (Map<String, String> m : list) {
                String id = m.get("id");
                String nome = m.get("nome");
                String tipo = m.get("tipo");
                if (id == null) continue;

                rows.add(new CategoriaRow(
                        Long.parseLong(id),
                        nome == null ? "" : nome,
                        tipo == null ? "" : tipo
                ));
            }

            categoriasTable.setItems(rows);

        } catch (Exception ex) {
            alert("Erro ao carregar categorias", ex.getMessage() + "\n\nDica: inicie o backend primeiro.");
        }
    }

    // aqui é onde você faz clear + addAll
    private void refreshTransacoes() {
        try {
            String json = api.get("/api/transacoes/usuario/" + usuarioId.get());
            List<Map<String, String>> list = SimpleJson.parseArrayOfObjects(json);

            ObservableList<TransacaoRow> rows = FXCollections.observableArrayList();

            for (Map<String, String> m : list) {
                if (!m.containsKey("id") || !m.containsKey("valor")) {
                    continue;
                }

                String id = m.get("id");
                String desc = m.getOrDefault("descricao", "(sem descrição)");
                String valor = m.get("valor");
                String data = m.getOrDefault("data", "");
                String tipo = m.getOrDefault("tipo", "");

                rows.add(new TransacaoRow(
                        Long.parseLong(id),
                        data,
                        desc,
                        tipo,
                        valor,
                        "(categoria)"
                ));
            }

            transacoesTable.getItems().clear();
            transacoesTable.getItems().addAll(rows);

        } catch (Exception ex) {
            alert("Erro ao carregar transações", ex.getMessage());
        }
    }

    private void refreshSaldo() {
        try {
            String json = api.get("/api/transacoes/saldo/" + usuarioId.get());
            BigDecimal saldo = SimpleJson.parseBigDecimalValue(json);
            saldoLabel.setText("Saldo: R$ " + saldo.toPlainString());
        } catch (Exception ex) {
            saldoLabel.setText("Saldo: (erro)");
        }
    }

    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Rows
    public static class UsuarioRow {
        private final LongProperty id = new SimpleLongProperty();
        private final StringProperty nome = new SimpleStringProperty();
        private final StringProperty email = new SimpleStringProperty();

        public UsuarioRow(long id, String nome, String email) {
            this.id.set(id);
            this.nome.set(nome);
            this.email.set(email);
        }

        public long getId() { return id.get(); }
        public LongProperty idProperty() { return id; }
        public StringProperty nomeProperty() { return nome; }
        public StringProperty emailProperty() { return email; }
    }

    public static class CategoriaRow {
        private final LongProperty id = new SimpleLongProperty();
        private final StringProperty nome = new SimpleStringProperty();
        private final StringProperty tipo = new SimpleStringProperty();

        public CategoriaRow(long id, String nome, String tipo) {
            this.id.set(id);
            this.nome.set(nome);
            this.tipo.set(tipo);
        }

        public long getId() { return id.get(); }
        public LongProperty idProperty() { return id; }
        public StringProperty nomeProperty() { return nome; }
        public StringProperty tipoProperty() { return tipo; }

        @Override
        public String toString() {
            return nome.get() + " (" + tipo.get() + ") [id=" + id.get() + "]";
        }
    }

    public static class TransacaoRow {
        private final LongProperty id = new SimpleLongProperty();
        private final StringProperty data = new SimpleStringProperty();
        private final StringProperty descricao = new SimpleStringProperty();
        private final StringProperty tipo = new SimpleStringProperty();
        private final StringProperty valor = new SimpleStringProperty();
        private final StringProperty categoria = new SimpleStringProperty();

        public TransacaoRow(long id, String data, String descricao, String tipo, String valor, String categoria) {
            this.id.set(id);
            this.data.set(data);
            this.descricao.set(descricao);
            this.tipo.set(tipo);
            this.valor.set(valor);
            this.categoria.set(categoria);
        }

        public LongProperty idProperty() { return id; }
        public StringProperty dataProperty() { return data; }
        public StringProperty descricaoProperty() { return descricao; }
        public StringProperty tipoProperty() { return tipo; }
        public StringProperty valorProperty() { return valor; }
        public StringProperty categoriaProperty() { return categoria; }
    }
}
