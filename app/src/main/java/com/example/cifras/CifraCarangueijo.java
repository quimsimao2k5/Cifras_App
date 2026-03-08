package com.example.cifras;

public class CifraCarangueijo extends Cifra{
    public CifraCarangueijo(){
        super();
    }
    @Override
    public String decifra(DadosCifra dados) {
        char[] resultado = dados.getMensagem().toCharArray();
        int i = 0;
        int j = resultado.length-1;
        char temp;
        while (i<j){
            temp=resultado[i];
            resultado[i]=resultado[j];
            resultado[j]=temp;
            i++;j--;
        }
        return String.valueOf(resultado);
    }

    @Override
    public String cifra(DadosCifra dados) {
        dados.setMensagem(dados.getMensagem().toUpperCase());
        return this.decifra(dados);
    }
}
