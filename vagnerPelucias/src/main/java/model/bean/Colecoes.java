/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.bean;

import java.util.Date;
import java.util.Objects;

/**
 *
 * @author Aluno
 */
public class Colecoes {
    private int idColecao;
    private String tituloColecao;
    private String descricaoColecao;
    private Date dataLancamento;

    public int getIdColecao() {
        return idColecao;
    }

    public void setIdColecao(int idColecao) {
        this.idColecao = idColecao;
    }

    public String getTituloColecao() {
        return tituloColecao;
    }

    public void setTituloColecao(String tituloColecao) {
        this.tituloColecao = tituloColecao;
    }

    public String getDescricaoColecao() {
        return descricaoColecao;
    }

    public void setDescricaoColecao(String descricaoColecao) {
        this.descricaoColecao = descricaoColecao;
    }

    public Date getDataLancamento() {
        return dataLancamento;
    }

    public void setDataLancamento(Date dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    @Override
    public String toString() {
        return tituloColecao;
    }
    
        /* Os dois próximos métodos abaixo servem para poder comparar o Gênero do 
       meuFilme (na TelaFilme com os objetos de Gênero do combobox de Gênero */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Colecoes colecao = (Colecoes) obj;
        return this.idColecao == colecao.idColecao; // visto que id é um identificador único para o Genero
    }

    @Override
    public int hashCode() {
        return Objects.hash(idColecao); // Utiliza o mesmo campo de comparação
    }
    
}
