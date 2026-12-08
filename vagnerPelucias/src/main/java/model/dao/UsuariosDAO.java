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
import model.bean.Usuarios;

/**
 *
 * @author Aluno
 */
public class UsuariosDAO {
    // Atributos
    public void create(Usuarios u) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try {
            String query = "INSERT INTO usuarios(nome, email, senha, cpf, dataNascimento) VALUES (?, ?, ?, ?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getSenha());
            stmt.setInt(4, u.getCpf());
            stmt.setDate(5, (Date) u.getDataNascimento());
            
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Usuario cadastrado com sucesso!");
        }
        
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar Usuario. Erro: " + ex.getMessage());
        }
        
        finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public ArrayList<Usuarios> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Usuarios> listaUsuarios = new ArrayList();
        
        try {
            String query = "SELECT * FROM usuarios";
            stmt = con.prepareStatement(query);
            
            rs = stmt.executeQuery();
            
            while(rs.next()) {
                Usuarios u = new Usuarios();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNome(rs.getString("nome"));
                u.setEmail(rs.getString("email"));
                u.setSenha(rs.getString("senha"));
                u.setCpf(rs.getInt("cpf"));
                u.setDataNascimento(rs.getDate("dataNascimento"));
                
                listaUsuarios.add(u);
            }
        }
        
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar Usuarios. Erro: " + ex.getMessage());
        }
        
        finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        
        return listaUsuarios;
    }
    
    public Usuarios read(int idUsuario) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            String query = "SELECT * FROM usuarios WHERE idUsuario = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, idUsuario);
            
            rs = stmt.executeQuery();
            
            while(rs.next()) {
                Usuarios u = new Usuarios();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNome(rs.getString("nome"));
                u.setEmail(rs.getString("email"));
                u.setSenha(rs.getString("senha"));
                u.setCpf(rs.getInt("cpf"));
                u.setDataNascimento(rs.getDate("dataNascimento"));
                
                return u;
            }
        }
        
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar Usuario. Erro: " + ex.getMessage());
        }
        
        finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        
        return null;
    }
    
    public void update(Usuarios u) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try {
            String query = "UPDATE usuarios "
                    + "SET nome = ?, email = ?, senha = ?, cpf = ?, dataNascimento = ? "
                    + "WHERE idUsuario = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getSenha());
            stmt.setInt(4, u.getCpf());
            stmt.setDate(5, u.getDataNascimento());
            stmt.setInt(6, u.getIdUsuario());
            
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Usuario atualizado com sucesso!");
        }
        
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar Usuario. Erro: " + ex.getMessage());
        }
        
        finally {
            Conexao.fecharConexao(con, stmt);
        }
        
    }
    
    public void destroy(Usuarios u) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try {
            String query = "DELETE FROM usuarios WHERE idUsuario = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, u.getIdUsuario());
            
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Usuario excluido com sucesso!");
        }
        
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao excluir Usuario. Erro: " + ex.getMessage());
        }
        
        finally {
            Conexao.fecharConexao(con, stmt);
        }
        
    }
}
