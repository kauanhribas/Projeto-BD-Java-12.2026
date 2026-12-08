/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.bean.CarrinhoPelucias;
import model.bean.Colecoes;
import model.bean.Pelucias;

/**
 *
 * @author dkm
 */

public class CarrinhoPeluciasDAO {

    public void create(CarrinhoPelucias cp) {

        String query = """
            INSERT INTO carrinhoPelucias
            (carrinhos_idCarrinho, pelucias_idPelucia)
            VALUES (?, ?)
            """;

        try (Connection con = Conexao.getConexao()) {

            verificarCarrinhoAberto(con, cp.getCarrinho().getIdCarrinho());

            try (PreparedStatement stmt = con.prepareStatement(query)) {

                stmt.setInt(1, cp.getCarrinho().getIdCarrinho());
                stmt.setInt(2, cp.getPelucia().getIdPelucia());

                stmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(null, "Pelúcia adicionada ao carrinho!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao adicionar pelúcia. Erro: " + ex.getMessage());
        }
    }


    public ArrayList<Pelucias> read(int idCarrinho) {

        ArrayList<Pelucias> pelucias = new ArrayList<>();

        String query = """
            SELECT p.*, c.tituloColecao
            FROM carrinhoPelucias cp
            INNER JOIN pelucias p
            ON cp.pelucias_idPelucia = p.idPelucia
            INNER JOIN colecoes c
            ON p.colecoes_idColecao = c.idColecao
            WHERE cp.carrinhos_idCarrinho = ?
            """;

        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(query)) {

            stmt.setInt(1, idCarrinho);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Pelucias p = new Pelucias();

                    p.setIdPelucia(rs.getInt("idPelucia"));
                    p.setTituloPelucia(rs.getString("tituloPelucia"));
                    p.setDescricaoPelucia(rs.getString("descricaoPelucia"));
                    p.setValor(rs.getFloat("valor"));

                    Colecoes colecao = new Colecoes();

                    colecao.setIdColecao(
                        rs.getInt("colecoes_idColecao")
                    );

                    colecao.setTituloColecao(
                        rs.getString("tituloColecao")
                    );

                    p.setColecao(colecao);

                    pelucias.add(p);
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                null,
                "Falha ao consultar pelúcias do carrinho. Erro: "
                + ex.getMessage()
            );
        }

        return pelucias;
    }

    public boolean atualizarPelucias(int idCarrinho, List<Pelucias> pelucias) {

        String queryExcluir = """
            DELETE FROM carrinhoPelucias
            WHERE carrinhos_idCarrinho = ?
            """;

        String queryInserir = """
            INSERT INTO carrinhoPelucias
            (carrinhos_idCarrinho, pelucias_idPelucia)
            VALUES (?, ?)
            """;

        Connection con = null;

        try {

            con = Conexao.getConexao();
            con.setAutoCommit(false);

            verificarCarrinhoAberto(con, idCarrinho);

            try (PreparedStatement stmt = con.prepareStatement(queryExcluir)) {

                stmt.setInt(1, idCarrinho);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = con.prepareStatement(queryInserir)) {

                for (Pelucias p : pelucias) {
                    stmt.setInt(1, idCarrinho);
                    stmt.setInt(2, p.getIdPelucia());
                    stmt.addBatch();
                }

                stmt.executeBatch();
            }

            con.commit();

            JOptionPane.showMessageDialog(null, "Pelúcias do carrinho atualizadas!");

            return true;

        } catch (SQLException ex) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException erro) {
                    JOptionPane.showMessageDialog(null, "Erro ao desfazer operação: " + erro.getMessage());
                }
            }

            JOptionPane.showMessageDialog(null, "Falha ao atualizar pelúcias. Erro: " + ex.getMessage());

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

    public void destroy(CarrinhoPelucias cp) {

        String query = """
            DELETE FROM carrinhoPelucias
            WHERE carrinhos_idCarrinho = ?
            AND pelucias_idPelucia = ?
            """;

        try (Connection con = Conexao.getConexao()) {

            verificarCarrinhoAberto(con, cp.getCarrinho().getIdCarrinho());

            try (PreparedStatement stmt = con.prepareStatement(query)) {

                stmt.setInt(1, cp.getCarrinho().getIdCarrinho());
                stmt.setInt(2, cp.getPelucia().getIdPelucia());

                stmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(null, "Pelúcia removida do carrinho!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao remover pelúcia. Erro: " + ex.getMessage());
        }
    }

    public void destroyAll(int idCarrinho) {

        String query = """
            DELETE FROM carrinhoPelucias
            WHERE carrinhos_idCarrinho = ?
            """;

        try (Connection con = Conexao.getConexao()) {

            verificarCarrinhoAberto(con, idCarrinho);

            try (PreparedStatement stmt = con.prepareStatement(query)) {

                stmt.setInt(1, idCarrinho);
                stmt.executeUpdate();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao remover pelúcias do carrinho. Erro: " + ex.getMessage());
        }
    }

    private void verificarCarrinhoAberto(Connection con, int idCarrinho) throws SQLException {

        String query = """
            SELECT status
            FROM carrinhos
            WHERE idCarrinho = ?
            """;

        try (PreparedStatement stmt = con.prepareStatement(query)) {

            stmt.setInt(1, idCarrinho);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("Carrinho não encontrado.");
                }

                if (!"aberto".equalsIgnoreCase(rs.getString("status"))) {
                    throw new SQLException("Não é possível modificar as pelúcias de um carrinho finalizado.");
                }
            }
        }
    }
}

