package com.example.cifras;

public class CifraMetades extends Cifra{
    public CifraMetades(){
        super();
    }

    @Override
    public String decifra(DadosCifra dados) {
        String mensagem = dados.getMensagem();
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

    @Override
    public String cifra(DadosCifra dados) {
        char[] mensagem = dados.getMensagem().replaceAll(" ","").toCharArray();
        if (mensagem.length<=2) return dados.getMensagem();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mensagem.length; i+=2) {
            sb.append(mensagem[i]);
        }
        for (int i = 1; i < mensagem.length; i+=2) {
            sb.append(mensagem[i]);
        }
        return sb.toString();
    }
}
