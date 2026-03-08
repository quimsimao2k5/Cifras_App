package com.example.cifras;

import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CifraAlfaInvertido extends Cifra{
    public CifraAlfaInvertido(){
        super();
    }

    @Override
    protected Map<Character,Character> geraTabela(){
        Map<Character,Character> tabela = new HashMap<Character,Character>();
        int M = 77;
        int N = 78;
        int m = 109;
        int n = 110;
        for (int i = 0;i<13;i++){
            tabela.put((char)(m-i),(char)(n+i));
            tabela.put((char)(n+i),(char)(m-i));
            tabela.put((char) (M-i),(char) (N+i));
            tabela.put((char) (N+i),(char) (M-i));
        }
        return tabela;
    }

    @Override
    public String decifra(DadosCifra dados) {
        Map<Character,Character> tabela = this.geraTabela();
        String mensagem = dados.getMensagem();
        if (mensagem == null || mensagem.isEmpty()) return "";

        StringBuilder sb = new StringBuilder(mensagem.length());
        for (char ch : mensagem.toCharArray()) {
            sb.append(tabela.getOrDefault(ch,ch));
        }
        return sb.toString();
    }

    @Override
    public String cifra(DadosCifra dados) {
        return this.decifra(dados);
    }
}
