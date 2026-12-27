package com.example.cifras;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Para decifrar, em vez de permutar letras (10 letras já dão 3,6 milhões de
 * hipóteses), combina palavras do dicionário que, juntas, usem exatamente as
 * letras da mensagem. As combinações com palavras mais frequentes vêm primeiro.
 */
public class Anagrama extends Cifra{

    private static final int MAX_LETRAS = 30;
    private static final int LETRAS_MULTICORE = 15; // abaixo disto, criar threads não compensa
    private static final int MAX_PALAVRAS = 4;
    static final int SOLUCOES_PADRAO = 8;
    private static final int MAX_SOBRAS = 4;
    private static final long TEMPO_LIMITE_NS = 3_000_000_000L;

    private final DetetorPortugues detetor;
    private final int nucleos;
    private volatile int maxSolucoes = SOLUCOES_PADRAO;

    public Anagrama(DetetorPortugues detetor){
        this(detetor, Runtime.getRuntime().availableProcessors());
    }

    Anagrama(DetetorPortugues detetor, int nucleos){
        this.detetor = detetor;
        this.nucleos = nucleos;
    }

    /** Quantas soluções mostrar, no máximo, ao decifrar. */
    public void setMaxSolucoes(int maxSolucoes) {
        this.maxSolucoes = maxSolucoes;
    }

    @Override
    public String cifra(DadosCifra dados) {
        List<String> ana = Arrays.asList(dados.getMensagem().toUpperCase().split(""));
        Collections.shuffle(ana);
        return String.join("",ana);
    }

    @Override
    public String decifra(DadosCifra dados) {
        if (dados == null || dados.getMensagem().isEmpty()) {
            return "";
        }
        if (detetor == null) {
            return "Erro: DetetorPortugues não inicializado";
        }
        String mensagem = DetetorPortugues.semAcentos(dados.getMensagem()).trim();
        String letras = mensagem.replaceAll("[^a-z]", "");
        if (letras.isEmpty()) {
            return "Nada";
        }
        if (letras.length() > MAX_LETRAS) {
            return "Mensagem muito longa para Anagrama (máx " + MAX_LETRAS + " letras)";
        }

        List<Palavra> candidatas = candidatas(contaLetras(letras));
        long prazo = System.nanoTime() + TEMPO_LIMITE_NS;
        int palavrasPelosEspacos = mensagem.split("\\s+").length;
        int maxPalavras = Math.max(MAX_PALAVRAS, palavrasPelosEspacos);

        List<Solucao> solucoes = Collections.emptyList();
        // Se a mensagem tem espaços, já se sabe quantas palavras são
        if (palavrasPelosEspacos > 1) {
            solucoes = new Pesquisa(candidatas, letras, palavrasPelosEspacos, palavrasPelosEspacos, 0, prazo).resolve();
        }
        if (solucoes.isEmpty()) {
            solucoes = new Pesquisa(candidatas, letras, 1, maxPalavras, 0, prazo).resolve();
        }
        // Pode haver uma palavra fora do dicionário: aceita deixar letras de fora
        for (int sobras = 1; solucoes.isEmpty() && sobras <= Math.min(MAX_SOBRAS, letras.length() / 2); sobras++) {
            solucoes = new Pesquisa(candidatas, letras, 1, maxPalavras, sobras, prazo).resolve();
        }
        if (solucoes.isEmpty()) {
            return "Nenhum anagrama encontrado";
        }
        List<String> textos = new ArrayList<>();
        for (Solucao s : solucoes) textos.add(s.texto);
        return String.join("--", textos);
    }

    private static int[] contaLetras(String letras) {
        int[] contagem = new int[26];
        for (char c : letras.toCharArray()) contagem[c - 'a']++;
        return contagem;
    }

    private static boolean cabe(int[] palavra, int[] livres) {
        for (int i = 0; i < 26; i++) {
            if (palavra[i] > livres[i]) return false;
        }
        return true;
    }

    /** Palavras do dicionário que se conseguem escrever com estas letras, da mais para a menos frequente. */
    private List<Palavra> candidatas(int[] letras) {
        List<Palavra> resultado = new ArrayList<>();
        Set<String> vistas = new HashSet<>();
        int posicao = 0;
        for (String texto : detetor.palavrasPorFrequencia()) {
            posicao++;
            String limpa = DetetorPortugues.semAcentos(texto).replaceAll("[^a-z]", "");
            if (limpa.isEmpty()) continue;
            int[] contagem = contaLetras(limpa);
            // "pais" e "país" têm as mesmas letras na mesma ordem: fica a mais frequente
            if (cabe(contagem, letras) && vistas.add(limpa)) {
                resultado.add(new Palavra(texto, contagem, limpa.length(), posicao));
            }
        }
        return resultado;
    }

    private static class Palavra {
        final String texto;
        final int[] contagem;
        final int tamanho;
        final double custo;

        Palavra(String texto, int[] contagem, int tamanho, int posicao) {
            this.texto = texto;
            this.contagem = contagem;
            this.tamanho = tamanho;
            // Lei de Zipf: a probabilidade de uma palavra é inversa à sua posição.
            // Custo = -log(probabilidade), para se poder somar entre palavras.
            this.custo = Math.log(posicao + 3) + 2.35;
        }
    }

    private static class Solucao {
        final String texto;
        final double custo;

        Solucao(String texto, double custo) {
            this.texto = texto;
            this.custo = custo;
        }
    }

    /** Procura as maxSolucoes combinações de menor custo, cortando cedo as que já não podem lá chegar. */
    private class Pesquisa {
        private final Palavra[][] porLetra = new Palavra[26][]; // palavras que contêm cada letra
        private final Integer[] ordemLetras = new Integer[26]; // da mais difícil de encaixar para a mais fácil
        private final int[] letras;
        private final int totalLetras;
        private final int minPalavras;
        private final int maxPalavras;
        private final int maxSobras;
        private final int quantas = maxSolucoes; // fixo durante a pesquisa
        private final long prazo;
        private double custoMinimo = Double.MAX_VALUE;
        private int maiorPalavra = 0;

        private final TreeSet<Solucao> melhores = new TreeSet<>(
                Comparator.<Solucao>comparingDouble(s -> s.custo).thenComparing(s -> s.texto));
        private volatile double custoLimite = Double.MAX_VALUE; // custo da pior solução guardada
        private volatile boolean parar = false;

        Pesquisa(List<Palavra> candidatas, String letras, int minPalavras, int maxPalavras, int maxSobras, long prazo) {
            this.letras = contaLetras(letras);
            this.totalLetras = letras.length();
            this.minPalavras = minPalavras;
            this.maxPalavras = maxPalavras;
            this.maxSobras = maxSobras;
            this.prazo = prazo;
            for (int l = 0; l < 26; l++) {
                List<Palavra> lista = new ArrayList<>();
                for (Palavra p : candidatas) {
                    if (p.contagem[l] > 0) lista.add(p);
                }
                this.porLetra[l] = lista.toArray(new Palavra[0]);
                this.ordemLetras[l] = l;
            }
            for (Palavra p : candidatas) {
                this.custoMinimo = Math.min(this.custoMinimo, p.custo);
                this.maiorPalavra = Math.max(this.maiorPalavra, p.tamanho);
            }
            Arrays.sort(this.ordemLetras, Comparator.comparingInt(l -> this.porLetra[l].length));
        }

        List<Solucao> resolve() {
            int letra = proximaLetra(this.letras);
            AtomicInteger proxima = new AtomicInteger(0);
            // Cada thread vai buscar a próxima palavra inicial e explora tudo o que começa por ela
            Runnable trabalho = () -> {
                Ramo ramo = new Ramo();
                int i;
                while ((i = proxima.getAndIncrement()) <= this.porLetra[letra].length) {
                    if (i == 0) ramo.deixaDeFora(letra, 0);
                    else if (!ramo.experimenta(this.porLetra[letra][i - 1], 0)) break;
                }
            };
            int threads = this.totalLetras >= LETRAS_MULTICORE ? nucleos : 1;
            List<Thread> outras = new ArrayList<>();
            for (int i = 1; i < threads; i++) {
                Thread t = new Thread(trabalho, "anagrama-" + i);
                t.start();
                outras.add(t);
            }
            trabalho.run();
            for (Thread t : outras) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    this.parar = true;
                    Thread.currentThread().interrupt();
                }
            }
            synchronized (this.melhores) {
                return new ArrayList<>(this.melhores);
            }
        }

        private int proximaLetra(int[] livres) {
            for (int l : this.ordemLetras) {
                if (livres[l] > 0) return l;
            }
            return -1;
        }

        private void guarda(List<Palavra> palavras, String sobras, double custo) {
            List<Palavra> ordenadas = new ArrayList<>(palavras);
            ordenadas.sort(Comparator.<Palavra>comparingInt(p -> -p.tamanho).thenComparing(p -> p.texto));
            // Soma pela mesma ordem, para que a mesma solução tenha sempre o mesmo custo
            double total = 0;
            StringBuilder sb = new StringBuilder();
            for (Palavra p : ordenadas) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(p.texto);
                total += p.custo;
            }
            if (!sobras.isEmpty()) {
                char[] ordem = sobras.toCharArray();
                Arrays.sort(ordem);
                sb.append(" (sobra: ").append(ordem).append(')');
            }
            synchronized (this.melhores) {
                this.melhores.add(new Solucao(sb.toString(), total));
                if (this.melhores.size() > this.quantas) this.melhores.pollLast();
                if (this.melhores.size() == this.quantas) this.custoLimite = this.melhores.last().custo;
            }
        }

        /** Estado de uma thread durante o backtracking. */
        private class Ramo {
            private final int[] livres = letras.clone();
            private int faltam = totalLetras;
            private final List<Palavra> escolhidas = new ArrayList<>();
            private final StringBuilder sobras = new StringBuilder();
            private int passos = 0;

            private void procura(double custo) {
                if (faltam == 0) {
                    if (escolhidas.size() >= minPalavras) guarda(escolhidas, sobras.toString(), custo);
                    return;
                }
                // Alguma palavra tem de usar a letra mais difícil: só essas interessam
                int letra = proximaLetra(livres);
                deixaDeFora(letra, custo);
                for (Palavra p : porLetra[letra]) {
                    if (!experimenta(p, custo)) return;
                }
            }

            private void deixaDeFora(int letra, double custo) {
                if (sobras.length() >= maxSobras) return;
                livres[letra]--;
                faltam--;
                sobras.append((char) ('a' + letra));
                procura(custo);
                sobras.setLength(sobras.length() - 1);
                faltam++;
                livres[letra]++;
            }

            /** Devolve false quando já não vale a pena tentar as palavras seguintes, que são mais raras. */
            private boolean experimenta(Palavra p, double custo) {
                if ((++passos & 1023) == 0 && System.nanoTime() > prazo) parar = true;
                if (parar || escolhidas.size() >= maxPalavras) return false;

                int restantes = faltam - p.tamanho;
                int sobrasLivres = maxSobras - sobras.length();
                double custoNovo = custo + p.custo;
                // A margem evita cortar empates por causa de arredondamentos
                if (custoNovo > custoLimite + 1e-9) return false;
                if (restantes < 0 || !cabe(p.contagem, livres)) return true;
                int palavrasPorUsar = maxPalavras - escolhidas.size() - 1;
                if (restantes > palavrasPorUsar * maiorPalavra + sobrasLivres) return true;
                if (restantes > sobrasLivres && custoNovo + custoMinimo > custoLimite + 1e-9) return true;

                for (int i = 0; i < 26; i++) livres[i] -= p.contagem[i];
                faltam = restantes;
                escolhidas.add(p);
                procura(custoNovo);
                escolhidas.remove(escolhidas.size() - 1);
                faltam += p.tamanho;
                for (int i = 0; i < 26; i++) livres[i] += p.contagem[i];
                return true;
            }
        }
    }
}
