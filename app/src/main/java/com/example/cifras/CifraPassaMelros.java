package com.example.cifras;

public class CifraPassaMelros extends Cifra {
    public CifraPassaMelros() {
        super();
    }

    @Override
    public String decifra(String[] dados) throws NumberFormatException{
        String mensagem = dados[0];
        int passo = Integer.parseInt(dados[1]) +1;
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
}
