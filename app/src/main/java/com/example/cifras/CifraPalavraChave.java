package com.example.cifras;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class CifraPalavraChave extends Cifra {
    private String chave;
    public CifraPalavraChave() {
        super();this.chave="";
    }

    @Override
    protected Map<Character, Character> geraTabela() {
        String[] pChave = this.chave.replaceAll("\\s","").split("");
        Set<Character> palSRep = new HashSet<Character>();
        List<Character> primeiros = new ArrayList<>(13);
        for (String l:pChave){
            Character cl = l.toUpperCase().charAt(0);
            if (!palSRep.contains(cl)){
                primeiros.add(cl);
            }
            palSRep.add(cl);
        }
        char letra = 'A';
        int cap = primeiros.size();
        while (cap<13){
            if(!palSRep.contains(letra)) {
                primeiros.add(letra);
                cap++;
            }
            letra = (char) (letra+1);
        }
        Map<Character,Character> tabela = new HashMap<>();
        int i=0;
        while (letra<='Z'){
            if(!palSRep.contains(letra)){
                tabela.put(primeiros.get(i),letra);
                tabela.put(letra,primeiros.get(i++));
            }
            letra = (char) (letra+1);
        }
        tabela.put(' ',' ');
        return tabela;
    }

    @Override
    public String decifra(String[] dados) {
        this.chave=dados[1];
        List<Character> mensagem = dados[0].chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toList());
        Map<Character,Character> tabela = this.geraTabela();
        return mensagem.stream()
                .map(p-> String.valueOf(tabela.getOrDefault(p,p)))
                .collect(java.util.stream.Collectors.joining());
    }
}
