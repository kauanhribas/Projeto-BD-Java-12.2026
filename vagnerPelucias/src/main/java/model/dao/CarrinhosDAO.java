/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.Carrinhos;
import model.bean.Usuarios;
import java.util.List;
import model.bean.Pelucias;

/**
 *
 * @author dkm
 */
public class CarrinhosDAO {

    public int create(Carrinhos c) {

        String query = """
            INSERT INTO carrinhos(status, usuarios_idUsuario)
            VALUES ('aberto', ?)
            """;

        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, c.getUsuario().getIdUsuario());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    int idCarrinho = rs.getInt(1);

                    JOptionPane.showMessageDialog(null, "Carrinho cadastrado com sucesso!");

                    return idCarrinho;
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar carrinho. Erro: " + ex.getMessage());
        }

        return -1;
    }

    public ArrayList<Carrinhos> read() {

        ArrayList<Carrinhos> carrinhos = new ArrayList<>();

        String query = "SELECT * FROM carrinhos";

        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Carrinhos c = new Carrinhos();

                c.setIdCarrinho(rs.getInt("idCarrinho"));
                c.setStatus(rs.getString("status"));

                Usuarios usuario = new UsuariosDAO().read(rs.getInt("usuarios_idUsuario"));
                c.setUsuario(usuario);

                carrinhos.add(c);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar carrinhos. Erro: " + ex.getMessage());
        }

        return carrinhos;
    }
    
    public Carrinhos read(int idCarrinho) {

        Carrinhos c = null;

        String query = "SELECT * FROM carrinhos WHERE idCarrinho = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(query)) {

            stmt.setInt(1, idCarrinho);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    c = new Carrinhos();

                    c.setIdCarrinho(rs.getInt("idCarrinho"));
                    c.setStatus(rs.getString("status"));

                    Usuarios usuario = new UsuariosDAO().read(
                        rs.getInt("usuarios_idUsuario")
                    );

                    c.setUsuario(usuario);
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                null,
                "Falha ao consultar carrinho. Erro: " + ex.getMessage()
            );
        }

        return c;
    }

    public int create(Carrinhos c, List<Pelucias> pelucias) {

        String query = """
            INSERT INTO carrinhos(status, usuarios_idUsuario)
            VALUES ('aberto', ?)
            """;

        Connection con = null;

        try {

            con = Conexao.getConexao();
            con.setAutoCommit(false);

            int idCarrinho;

            try (PreparedStatement stmt = con.prepareStatement(
                    query,
                    Statement.RETURN_GENERATED_KEYS
            )) {

                stmt.setInt(1, c.getUsuario().getIdUsuario());

                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (!rs.next()) {
                        throw new SQLException("Não foi possível obter o ID do carrinho.");
                    }

                    idCarrinho = rs.getInt(1);
                }
            }

            // Insere as pelúcias utilizando a mesma transação.
            inserirPelucias(con, idCarrinho, pelucias);

            con.commit();

            JOptionPane.showMessageDialog(null, "Carrinho cadastrado com sucesso!");

            return idCarrinho;

        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException erro) {
                    JOptionPane.showMessageDialog(null, "Erro ao desfazer operação: " + erro.getMessage());
                }
            }

            JOptionPane.showMessageDialog(null, "Falha ao cadastrar carrinho. Erro: " + ex.getMessage());

            return -1;

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Erro ao fechar conexão: " + ex.getMessage());
                }
            }
        }
    }

    public boolean update(Carrinhos c, List<Pelucias> pelucias) {

        String queryVerificar = """
            SELECT status
            FROM carrinhos
            WHERE idCarrinho = ?
            FOR UPDATE
            """;

        String queryExcluirPelucias = """
            DELETE FROM carrinhoPelucias
            WHERE carrinhos_idCarrinho = ?
            """;

        String queryTotal = """
            SELECT SUM(p.valor)
            FROM carrinhoPelucias cp
            INNER JOIN pelucias p
            ON cp.pelucias_idPelucia = p.idPelucia
            WHERE cp.carrinhos_idCarrinho = ?
            """;

        String queryVerificarCompra = """
            SELECT COUNT(*)
            FROM compras
            WHERE carrinhos_idCarrinho = ?
            """;

        String queryCompra = """
            INSERT INTO compras(dataCompra, valorCompra, carrinhos_idCarrinho)
            VALUES (CURRENT_DATE(), ?, ?)
            """;

        String queryAtualizar = """
            UPDATE carrinhos
            SET status = ?, usuarios_idUsuario = ?
            WHERE idCarrinho = ?
            """;

        Connection con = null;

        try {

            con = Conexao.getConexao();
            con.setAutoCommit(false);

            String statusAtual;

            try (PreparedStatement stmt = con.prepareStatement(queryVerificar)) {

                stmt.setInt(1, c.getIdCarrinho());

                try (ResultSet rs = stmt.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Carrinho não encontrado.");
                    }

                    statusAtual = rs.getString("status");
                }
            }

            if ("finalizado".equalsIgnoreCase(statusAtual)) {
                throw new SQLException("Este carrinho já foi finalizado e não pode ser editado.");
            }

            if (!"aberto".equalsIgnoreCase(c.getStatus())
                    && !"finalizado".equalsIgnoreCase(c.getStatus())) {
                throw new SQLException("Status inválido.");
            }

            // Remove as associações antigas.
            try (PreparedStatement stmt = con.prepareStatement(queryExcluirPelucias)) {

                stmt.setInt(1, c.getIdCarrinho());
                stmt.executeUpdate();
            }

            // Insere as novas associações.
            inserirPelucias(con, c.getIdCarrinho(), pelucias);

            // Se o carrinho estiver sendo finalizado, registra a compra.
            if ("finalizado".equalsIgnoreCase(c.getStatus())) {

                BigDecimal valorTotal;

                try (PreparedStatement stmt = con.prepareStatement(queryTotal)) {

                    stmt.setInt(1, c.getIdCarrinho());

                    try (ResultSet rs = stmt.executeQuery()) {

                        rs.next();
                        valorTotal = rs.getBigDecimal(1);
                    }
                }

                if (valorTotal == null || valorTotal.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new SQLException("Não é possível finalizar um carrinho vazio.");
                }

                try (PreparedStatement stmt = con.prepareStatement(queryVerificarCompra)) {

                    stmt.setInt(1, c.getIdCarrinho());

                    try (ResultSet rs = stmt.executeQuery()) {

                        rs.next();

                        if (rs.getInt(1) > 0) {
                            throw new SQLException("Este carrinho já possui uma compra registrada.");
                        }
                    }
                }

                try (PreparedStatement stmt = con.prepareStatement(queryCompra)) {

                    stmt.setBigDecimal(1, valorTotal);
                    stmt.setInt(2, c.getIdCarrinho());

                    stmt.executeUpdate();
                }
            }

            // Atualiza os dados do carrinho.
            try (PreparedStatement stmt = con.prepareStatement(queryAtualizar)) {

                stmt.setString(1, c.getStatus());
                stmt.setInt(2, c.getUsuario().getIdUsuario());
                stmt.setInt(3, c.getIdCarrinho());

                stmt.executeUpdate();
            }

            con.commit();

            JOptionPane.showMessageDialog(null, "Carrinho atualizado com sucesso!");

            return true;

        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException erro) {
                    JOptionPane.showMessageDialog(null, "Erro ao desfazer operação: " + erro.getMessage());
                }
            }

            JOptionPane.showMessageDialog(null, "Falha ao atualizar carrinho. Erro: " + ex.getMessage());

            return false;

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Erro ao fechar conexão: " + ex.getMessage());
                }
            }
        }
    }
    
    private void inserirPelucias(
            Connection con,
            int idCarrinho,
            List<Pelucias> pelucias
    ) throws SQLException {

        String query = """
            INSERT INTO carrinhoPelucias
            (carrinhos_idCarrinho, pelucias_idPelucia)
            VALUES (?, ?)
            """;

        try (PreparedStatement stmt = con.prepareStatement(query)) {

            for (Pelucias p : pelucias) {
                stmt.setInt(1, idCarrinho);
                stmt.setInt(2, p.getIdPelucia());
                stmt.addBatch();
            }

            stmt.executeBatch();
        }
    }

    public void destroy(Carrinhos c) {

        String queryVerificar = """
            SELECT status
            FROM carrinhos
            WHERE idCarrinho = ?
            FOR UPDATE
            """;

        String queryPelucias = """
            DELETE FROM carrinhoPelucias
            WHERE carrinhos_idCarrinho = ?
            """;

        String queryExcluir = """
            DELETE FROM carrinhos
            WHERE idCarrinho = ?
            """;

        Connection con = null;

        try {

            con = Conexao.getConexao();
            con.setAutoCommit(false);

            try (PreparedStatement stmt = con.prepareStatement(queryVerificar)) {

                stmt.setInt(1, c.getIdCarrinho());

                try (ResultSet rs = stmt.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Carrinho não encontrado.");
                    }

                    if (!"aberto".equalsIgnoreCase(rs.getString("status"))) {
                        throw new SQLException("Não é possível excluir um carrinho finalizado.");
                    }
                }
            }

            try (PreparedStatement stmt = con.prepareStatement(queryPelucias)) {

                stmt.setInt(1, c.getIdCarrinho());
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = con.prepareStatement(queryExcluir)) {

                stmt.setInt(1, c.getIdCarrinho());
                stmt.executeUpdate();
            }

            con.commit();

            JOptionPane.showMessageDialog(null, "Carrinho excluído com sucesso!");

        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException erro) {
                    JOptionPane.showMessageDialog(null, "Erro ao desfazer operação: " + erro.getMessage());
                }
            }

            JOptionPane.showMessageDialog(null, "Falha ao excluir carrinho. Erro: " + ex.getMessage());

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Erro ao fechar conexão: " + ex.getMessage());
                }
            }
        }
    }
}
