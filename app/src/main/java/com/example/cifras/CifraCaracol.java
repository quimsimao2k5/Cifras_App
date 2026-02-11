package com.example.cifras;

import java.math.MathContext;
import java.util.HashMap;
import java.util.Map;

public class CifraCaracol extends Cifra{
    public record Coordinate(int row, int col) {}

    public CifraCaracol(){
        super();
    }

    private boolean isPerfectSquare(int n) {
        if (n < 0) return false;
        int r = (int) Math.sqrt(n);
        return r * r == n;
    }

    @Override
    public String decifra(String[] dados) {
        String[] mensagem = dados[0].replaceAll(" ","").split("");
        if (!this.isPerfectSquare(mensagem.length)) return "Comprimento Inválido.";
        int raiz = (int) Math.sqrt(mensagem.length);
        Map<Coordinate,Character> tabela = new HashMap<Coordinate,Character>();
        int k=0;
        for (int i = 0; i < raiz; i++) {
            for (int j = 0; j < raiz; j++) {
                tabela.put(new Coordinate(i,j),mensagem[k++].charAt(0));
            }
        }
        StringBuilder resposta = new StringBuilder();
        int inicio_linha = 0;
        int inicio_coluna = 0;
        int linhas = raiz;
        int colunas = raiz;

        while (inicio_linha<linhas && inicio_coluna<colunas){
            //cima -> baixo
            for (int i = inicio_linha; i <linhas ; i++) {
                resposta.append(tabela.getOrDefault(new Coordinate(i,inicio_coluna),'&'));
            }
            inicio_coluna++;

            //esquerda -> direita
            if (inicio_linha<linhas){
                for (int i = inicio_coluna; i < colunas; i++) {
                    resposta.append(tabela.getOrDefault(new Coordinate(linhas-1,i),'&'));
                }
                linhas--;
            }

            //baixo -> cima
            if (inicio_coluna<colunas){
                for (int i = linhas-1; i >= inicio_linha ; i--) {
                    resposta.append(tabela.getOrDefault(new Coordinate(i,colunas-1),'&'));
                }
                colunas--;
            }

            //direita -> esquerda
            if (inicio_linha<linhas){
                for (int i = colunas-1; i >= inicio_coluna ; i--) {
                    resposta.append(tabela.getOrDefault(new Coordinate(inicio_linha,i),'&'));
                }
                inicio_linha++;
            }
        }
        return resposta.toString();
    }
}
