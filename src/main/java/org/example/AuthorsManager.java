package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class AuthorsManager extends Application {
    private TableView<Author> table = new TableView<>();
    private TextField firstField = new TextField();
    private TextField lastField = new TextField();

    @Override
    public void start(Stage stage) {
        TableColumn<Author, Integer> idCol = new TableColumn<>("AuthorID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("authorID"));

        TableColumn<Author, String> firstCol = new TableColumn<>("FirstName");
        firstCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Author, String> lastCol = new TableColumn<>("LastName");
        lastCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        table.getColumns().addAll(idCol, firstCol, lastCol);

        firstField.setPromptText("First Name");
        lastField.setPromptText("Last Name");

        Button addButton = new Button("Add");
        addButton.setOnAction(ev -> {
            String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";
            try (Connection c = DatabaseUtil.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, firstField.getText());
                ps.setString(2, lastField.getText());
                ps.executeUpdate();

                firstField.clear();
                lastField.clear();
                loadAuthors();
            } catch (SQLException e) { e.printStackTrace(); }
        });

        Button updateButton = new Button("Update");
        updateButton.setOnAction(r -> {
            Author selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            String sql = "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";
            try (Connection c = DatabaseUtil.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, firstField.getText());
                ps.setString(2, lastField.getText());
                ps.setInt(3, selected.getAuthorID());
                ps.executeUpdate();
                loadAuthors();
            } catch (SQLException e) { e.printStackTrace(); }
        });

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(t -> {
            Author selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            String sql = "DELETE FROM Authors WHERE AuthorID=?";
            try (Connection c = DatabaseUtil.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, selected.getAuthorID());
                ps.executeUpdate();
                loadAuthors();
            } catch (SQLException e) { e.printStackTrace(); }
        });

        HBox inputRow = new HBox(10, firstField, lastField, addButton, updateButton, deleteButton);
        VBox root = new VBox(10, table, inputRow);
        root.setPadding(new Insets(15));

        loadAuthors();

        stage.setTitle("Authors Manager");
        stage.setScene(new Scene(root, 550, 400));
        stage.show();
    }

    private void loadAuthors() {
        ObservableList<Author> list = FXCollections.observableArrayList();
        try (Connection c = DatabaseUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Authors")) {

            while (rs.next()) {
                list.add(new Author(rs.getInt("AuthorID"), rs.getString("FirstName"), rs.getString("LastName")));
            }
            table.setItems(list);
        } catch (SQLException e) { e.printStackTrace(); }
    }
}