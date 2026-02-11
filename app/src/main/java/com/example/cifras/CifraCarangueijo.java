package com.example.cifras;

public class CifraCarangueijo extends Cifra{
    public CifraCarangueijo(){
        super();
    }
    @Override
    public String decifra(String[] dados) {
        char[] resultado = dados[0].toCharArray();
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
}
