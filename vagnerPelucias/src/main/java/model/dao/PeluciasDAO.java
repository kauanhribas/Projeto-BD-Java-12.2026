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
import javax.swing.JOptionPane;
import model.bean.Colecoes;
import model.bean.Pelucias;

/**
 *
 * @author Aluno
 */
public class PeluciasDAO {
    // Atributos
    public void create(Pelucias p) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "INSERT INTO pelucias(tituloPelucia, descricaoPelucia, valor, colecoes_idColecao) VALUES (?, ?, ?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, p.getTituloPelucia());
            stmt.setString(2, p.getDescricaoPelucia());
            stmt.setFloat(3, p.getValor());
            stmt.setInt(4, p.getColecao().getIdColecao());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Pelucia cadastrada com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar Pelucia. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Pelucias> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Pelucias> listaPelucias = new ArrayList();

        try {
            String query = "SELECT * FROM pelucias";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Pelucias p = new Pelucias();
                p.setIdPelucia(rs.getInt("idPelucia"));
                p.setTituloPelucia(rs.getString("tituloPelucia"));
                p.setDescricaoPelucia(rs.getString("descricaoPelucia"));
                p.setValor(rs.getFloat("valor"));
                
                // Definir atributo da associação (fk)
                ColecoesDAO daoColecoes = new ColecoesDAO();
                Colecoes c = daoColecoes.read(rs.getInt("colecoes_idColecao"));
                p.setColecao(c);

                listaPelucias.add(p);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar Pelucia. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return listaPelucias;
    }

    public Pelucias read(int idPelucia) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT * FROM pelucias WHERE idPelucia = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, idPelucia);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Pelucias p = new Pelucias();
                p.setIdPelucia(rs.getInt("idPelucia"));
                p.setTituloPelucia(rs.getString("tituloPelucia"));
                p.setDescricaoPelucia(rs.getString("descricaoPelucia"));
                p.setValor(rs.getFloat("valor"));
                
                ColecoesDAO daoColecoes = new ColecoesDAO();
                Colecoes c = daoColecoes.read(rs.getInt("colecoes_idColecao"));
                p.setColecao(c);

                return p;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar Pelucia. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return null;
    }


    public void update(Pelucias p) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "UPDATE pelucias "
                    + "SET tituloPelucia = ?, descricaoPelucia = ?, valor = ?, colecoes_idColecao = ? "
                    + "WHERE idPelucia = ?";

            stmt = con.prepareStatement(query);

            stmt.setString(1, p.getTituloPelucia());
            stmt.setString(2, p.getDescricaoPelucia());
            stmt.setFloat(3, p.getValor());
            stmt.setInt(4, p.getColecao().getIdColecao());
            stmt.setInt(5, p.getIdPelucia());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Pelucia atualizada com sucesso!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar Pelucia. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }


    public void destroy(Pelucias p) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "DELETE FROM pelucias WHERE idPelucia = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, p.getIdPelucia());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Pelucia excluida com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao excluir Pelucia. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }

    }
}
