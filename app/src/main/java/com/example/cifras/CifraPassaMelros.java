package com.example.cifras;

import java.util.Random;

public class CifraPassaMelros extends Cifra implements Chaveiro{
    public CifraPassaMelros() {
        super();
    }

    @Override
    public String decifra(DadosCifra dados) throws NumberFormatException{
        String mensagem = dados.getMensagem();
        int passo = Integer.parseInt(dados.getChave()) +1;
        String[] mensAr;
        if (mensagem == null || mensagem.isEmpty()) return "";
        else {
            mensAr = mensagem.split(" ");
        }
        StringBuilder sb = new StringBuilder();
        for (String pal:mensAr){
            char[] mens = pal.toCharArray();
            for (int i = 0;i<mens.length;i+=passo){
                sb.append(mens[i]);
            }
            sb.append(" ");
        }
        sb.setLength(sb.length()-1);
        return sb.toString();
    }

    @Override
    public String cifra(DadosCifra dados) {
        StringBuilder sb = new StringBuilder();
        int passo = Integer.parseInt(dados.getChave());
        String[] mensagem = dados.getMensagem().toUpperCase().split(" ");
        Random r = new Random();
        for (String palavra:mensagem){
            for (String letra:palavra.split("")){
                sb.append(letra);
                try {
                    Integer.parseInt(letra);
                    for (int i = 0; i < passo; i++) {
                        sb.append(r.nextInt(10));
                    }
                } catch (NumberFormatException e) {
                    for (int i = 0; i < passo; i++) {
                        sb.append((char) ('A' + r.nextInt(26)));
                    }
                }
            }
            sb.append(" ");
        }
        sb.setLength(sb.length()-1);
        return sb.toString();
    }
}
