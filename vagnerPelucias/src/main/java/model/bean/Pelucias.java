/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.bean;

import java.util.Objects;

/**
 *
 * @author Aluno
 */
public class Pelucias {
    private int idPelucia;
    private String tituloPelucia;
    private String descricaoPelucia;
    private float valor;
    private Colecoes colecao;

    public int getIdPelucia() {
        return idPelucia;
    }

    public void setIdPelucia(int idPelucia) {
        this.idPelucia = idPelucia;
    }

    public String getTituloPelucia() {
        return tituloPelucia;
    }

    public void setTituloPelucia(String tituloPelucia) {
        this.tituloPelucia = tituloPelucia;
    }

    public String getDescricaoPelucia() {
        return descricaoPelucia;
    }

    public void setDescricaoPelucia(String descricaoPelucia) {
        this.descricaoPelucia = descricaoPelucia;
    }

    public float getValor() {
        return valor;
    }

    public void setValor(float valor) {
        this.valor = valor;
    }

    public Colecoes getColecao() {
        return colecao;
    }

    public void setColecao(Colecoes colecao) {
        this.colecao = colecao;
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
        Pelucias pelucia = (Pelucias) obj;
        return this.idPelucia == pelucia.idPelucia; // visto que id é um identificador único para o Genero
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPelucia); // Utiliza o mesmo campo de comparação
    }
    
}
