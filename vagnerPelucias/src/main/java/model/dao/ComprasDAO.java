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
import model.bean.Compras;

/**
 *
 * @author dkm
 */
public class ComprasDAO {

    public ArrayList<Compras> read() {

        ArrayList<Compras> listaCompras = new ArrayList<>();

        String query = "SELECT * FROM compras ORDER BY dataCompra DESC";

        try (Connection con = Conexao.getConexao();
             PreparedStatement stmt = con.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Compras c = new Compras();

                c.setIdCompra(rs.getInt("idCompra"));
                c.setDataCompra(rs.getDate("dataCompra"));
                c.setValorCompra(rs.getBigDecimal("valorCompra"));
                c.setIdCarrinho(rs.getInt("carrinhos_idCarrinho"));

                listaCompras.add(c);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Falha ao consultar compras. Erro: " + ex.getMessage()
            );
        }

        return listaCompras;
    }
}
