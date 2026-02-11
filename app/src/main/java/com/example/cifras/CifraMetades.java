package com.example.cifras;

public class CifraMetades extends Cifra{
    public CifraMetades(){
        super();
    }

    @Override
    public String decifra(String[] dados) {
        String mensagem = dados[0];
        if (mensagem == null || mensagem.isEmpty()) return "";
        else{
            mensagem=mensagem.replaceAll(" ","");
        }

        int meio = mensagem.length() / 2;
        if (meio*2 != mensagem.length()){
            meio++;
        }
        StringBuilder sb = new StringBuilder(meio * 2);

        for (int i = 0; i < meio; i++) {
            sb.append(mensagem.charAt(i));
            if (meio+i<mensagem.length()) {
                sb.append(mensagem.charAt(meio + i));
            }
        }

        return sb.toString();
    }
}
