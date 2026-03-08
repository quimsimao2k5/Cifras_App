package com.example.cifras;

import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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
    public String decifra(DadosCifra dados) {
        String[] mensagem = dados.getMensagem().replaceAll(" ","").split("");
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

    @Override
    public String cifra(DadosCifra dados) {
        List<String> mensagem = new ArrayList<>(Arrays.asList(dados.getMensagem().toUpperCase().replaceAll(" ","").split("")));
        //acrescentar letras até quadrado perfeito
        int nextSquare = (int) (Math.ceil(Math.sqrt(mensagem.size())));
        Random r = new Random();
        for (int i = mensagem.size(); i < nextSquare*nextSquare; i++) {
            mensagem.add(Character.toString((char)('A'+r.nextInt(26))));
        }

        Map<Coordinate,String> tabela = new HashMap<Coordinate,String>();
        int k = 0;
        int inicio_linha = 0;
        int inicio_coluna = 0;
        int linhas = nextSquare;
        int colunas = nextSquare;

        while (inicio_linha<linhas && inicio_coluna<colunas){
            for (int i = inicio_linha; i <linhas ; i++) {
                tabela.put(new Coordinate(i,inicio_coluna),mensagem.get(k++));
            }
            inicio_coluna++;

            if (inicio_linha<linhas){
                for (int i = inicio_coluna; i < colunas; i++) {
                    tabela.put(new Coordinate(linhas-1,i),mensagem.get(k++));
                }
                linhas--;
            }

            if (inicio_coluna<colunas){
                for (int i = linhas-1; i >= inicio_linha ; i--) {
                    tabela.put(new Coordinate(i,colunas-1),mensagem.get(k++));
                }
                colunas--;
            }

            if (inicio_linha<linhas){
                for (int i = colunas-1; i >= inicio_coluna ; i--) {
                    tabela.put(new Coordinate(inicio_linha,i), mensagem.get(k++));
                }
                inicio_linha++;
            }
        }

        return tabela.entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<Coordinate, String> e) -> e.getKey().row)
                        .thenComparingInt(e -> e.getKey().col))
                .map(Map.Entry::getValue)
                .collect(java.util.stream.Collectors.joining());
    }
}
