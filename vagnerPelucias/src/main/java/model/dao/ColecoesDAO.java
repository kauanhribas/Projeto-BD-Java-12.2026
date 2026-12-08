/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.Colecoes;

/**
 *
 * @author Aluno
 */
public class ColecoesDAO {
    // Atributos
    public void create(Colecoes c) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "INSERT INTO colecoes(tituloColecao, descricaoColecao, dataLancamento) VALUES (?, ?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, c.getTituloColecao());
            stmt.setString(2, c.getDescricaoColecao());
            stmt.setDate(3, (Date) c.getDataLancamento());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Coleção cadastrada com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar Coleção. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Colecoes> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Colecoes> listaColecoes = new ArrayList();

        try {
            String query = "SELECT * FROM colecoes";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Colecoes c = new Colecoes();
                c.setIdColecao(rs.getInt("idColecao"));
                c.setTituloColecao(rs.getString("tituloColecao"));
                c.setDescricaoColecao(rs.getString("descricaoColecao"));
                c.setDataLancamento(rs.getDate("dataLancamento"));

                listaColecoes.add(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar Coleção. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return listaColecoes;
    }

    public Colecoes read(int idColecao) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT * FROM colecoes WHERE idColecao = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, idColecao);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Colecoes c = new Colecoes();
                c.setIdColecao(rs.getInt("idColecao"));
                c.setTituloColecao(rs.getString("tituloColecao"));
                c.setDescricaoColecao(rs.getString("descricaoColecao"));
                c.setDataLancamento(rs.getDate("dataLancamento"));

                return c;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar Coleção. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return null;
    }

    public void update(Colecoes c) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "UPDATE colecoes "
                    + "SET tituloColecao = ?, descricaoColecao = ?, dataLancamento = ? "
                    + "WHERE idColecao = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, c.getTituloColecao());
            stmt.setString(2, c.getDescricaoColecao());
            stmt.setDate(3, (Date) c.getDataLancamento());
            stmt.setInt(4, c.getIdColecao());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Coleção atualizada com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar Coleção. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }

    }

    public void destroy(Colecoes c) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "DELETE FROM colecoes WHERE idColecao = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, c.getIdColecao());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Coleção excluida com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao excluir Coleção. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }

    }
}
