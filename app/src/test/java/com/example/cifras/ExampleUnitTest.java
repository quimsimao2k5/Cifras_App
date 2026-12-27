package com.example.cifras;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests completos para todas as cifras.
 * Cada cifra é testada: decifra, cifra, e cifra→decifra (ida e volta).
 */
public class ExampleUnitTest {

    // ===================== Alfabeto Invertido =====================

    @Test
    public void alfaInvertido_decifra() {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        assertEquals("BOAs", ai.decifra(new DadosCifra("YLZh")));
    }

    @Test
    public void alfaInvertido_cifra() {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        assertEquals("YLZH", ai.cifra(new DadosCifra("BOAS")));
    }

    @Test
    public void alfaInvertido_involutiva() {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        String original = "SEMPREALERTA";
        String cifrado = ai.cifra(new DadosCifra(original));
        String decifrado = ai.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void alfaInvertido_comEspacos() {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        String original = "BOAS sou o Vski";
        String cifrado = ai.cifra(new DadosCifra(original));
        assertEquals(original, ai.decifra(new DadosCifra(cifrado)));
    }

    @Test
    public void alfaInvertido_vazia() {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        assertEquals("", ai.decifra(new DadosCifra("")));
    }

    @Test
    public void alfaInvertido_caracteresEspeciais() {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        String original = "123!?";
        assertEquals(original, ai.decifra(new DadosCifra(original)));
    }

    // ===================== Alfabeto Transposto =====================

    @Test
    public void alfaTrans_decifra() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        assertEquals("ESCUTA", at.decifra(new DadosCifra("HVFXWD", "d")));
    }

    @Test
    public void alfaTrans_cifra() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        String cifrado = at.cifra(new DadosCifra("ESCUTA", "D"));
        assertEquals("HVFXWD", cifrado);
    }

    @Test
    public void alfaTrans_idaVolta() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        String original = "SEMPREALERTA";
        String cifrado = at.cifra(new DadosCifra(original, "F"));
        String decifrado = at.decifra(new DadosCifra(cifrado, "F"));
        assertEquals(original, decifrado);
    }

    @Test
    public void alfaTrans_chaveA_semDeslocamento() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        String original = "ABC";
        String cifrado = at.cifra(new DadosCifra(original, "A"));
        assertEquals(original, cifrado);
    }

    @Test
    public void alfaTrans_vazia() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        assertEquals("", at.decifra(new DadosCifra("", "D")));
    }

    @Test
    public void alfaTrans_comEspacos() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        String original = "ESCUTA ALERTA";
        String cifrado = at.cifra(new DadosCifra(original, "D"));
        String decifrado = at.decifra(new DadosCifra(cifrado, "D"));
        assertEquals(original, decifrado);
    }

    @Test
    public void alfaTrans_minusculas() {
        CifraAlfaTrans at = new CifraAlfaTrans();
        String original = "escuta";
        String cifrado = at.cifra(new DadosCifra(original, "d"));
        String decifrado = at.decifra(new DadosCifra(cifrado, "d"));
        assertEquals(original, decifrado);
    }

    // ===================== Carangueijo =====================

    @Test
    public void carangueijo_decifra() {
        CifraCarangueijo cr = new CifraCarangueijo();
        assertEquals("Botas", cr.decifra(new DadosCifra("satoB")));
    }

    @Test
    public void carangueijo_cifra() {
        CifraCarangueijo cr = new CifraCarangueijo();
        assertEquals("SATOB", cr.cifra(new DadosCifra("Botas")));
    }

    @Test
    public void carangueijo_involutiva() {
        CifraCarangueijo cr = new CifraCarangueijo();
        String original = "ESCUTEIRO";
        String cifrado = cr.cifra(new DadosCifra(original));
        String decifrado = cr.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void carangueijo_umCaracter() {
        CifraCarangueijo cr = new CifraCarangueijo();
        assertEquals("A", cr.decifra(new DadosCifra("A")));
    }

    @Test
    public void carangueijo_doisCaracteres() {
        CifraCarangueijo cr = new CifraCarangueijo();
        assertEquals("BA", cr.decifra(new DadosCifra("AB")));
    }

    // ===================== Passa Melros =====================

    @Test
    public void passaMelros_decifra() {
        CifraPassaMelros pm = new CifraPassaMelros();
        assertEquals("ESCUTA", pm.decifra(new DadosCifra("EKHSQMCIKUXXTCSAAP", "2")));
    }

    @Test
    public void passaMelros_decifra_multiPalavra() {
        CifraPassaMelros pm = new CifraPassaMelros();
        assertEquals("SOU DE LCC", pm.decifra(new DadosCifra("SMOORRURR DPZEBT LXQCYLCMP", "2")));
    }

    @Test
    public void passaMelros_idaVolta() {
        CifraPassaMelros pm = new CifraPassaMelros();
        String original = "ESCUTA";
        String cifrado = pm.cifra(new DadosCifra(original, "2"));
        String decifrado = pm.decifra(new DadosCifra(cifrado, "2"));
        assertEquals(original, decifrado);
    }

    @Test
    public void passaMelros_idaVolta_multiPalavra() {
        CifraPassaMelros pm = new CifraPassaMelros();
        String original = "SOU CHARLOS QUIRQUE";
        String cifrado = pm.cifra(new DadosCifra(original, "3"));
        String decifrado = pm.decifra(new DadosCifra(cifrado, "3"));
        assertEquals(original, decifrado);
    }

    @Test
    public void passaMelros_vazia() {
        CifraPassaMelros pm = new CifraPassaMelros();
        assertEquals("", pm.decifra(new DadosCifra("", "2")));
    }

    @Test
    public void passaMelros_passo1() {
        CifraPassaMelros pm = new CifraPassaMelros();
        String original = "TESTE";
        String cifrado = pm.cifra(new DadosCifra(original, "1"));
        String decifrado = pm.decifra(new DadosCifra(cifrado, "1"));
        assertEquals(original, decifrado);
    }

    // ===================== Romano Árabe =====================

    @Test
    public void romanoArabe_decifra() {
        CifraRomanoArabe ra = new CifraRomanoArabe();
        assertEquals("BOAS", ra.decifra(new DadosCifra("1 IV I 15")));
    }

    @Test
    public void romanoArabe_idaVolta() {
        CifraRomanoArabe ra = new CifraRomanoArabe();
        String original = "BOAS";
        String cifrado = ra.cifra(new DadosCifra(original));
        String decifrado = ra.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void romanoArabe_cifra_multiPalavra() {
        CifraRomanoArabe ra = new CifraRomanoArabe();
        String original = "ESCUTA";
        String cifrado = ra.cifra(new DadosCifra(original));
        String decifrado = ra.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    // ===================== Data =====================

    @Test
    public void data_cifra() {
        CifraData data = new CifraData();
        assertEquals("12951199", data.cifra(new DadosCifra("BOAS", "1932")));
    }

    @Test
    public void data_decifra() {
        CifraData data = new CifraData();
        assertEquals("BOAS", data.decifra(new DadosCifra("12951199", "1932")));
    }

    @Test
    public void data_idaVolta() {
        CifraData data = new CifraData();
        String original = "SEMPREALERTA";
        String cifrado = data.cifra(new DadosCifra(original, "1932"));
        String decifrado = data.decifra(new DadosCifra(cifrado, "1932"));
        assertEquals(original, decifrado);
    }

    @Test
    public void data_idaVolta_outraChave() {
        CifraData data = new CifraData();
        assertEquals("8811121185 178588141185", data.cifra(new DadosCifra("Rabao Gordao", "1857")));
        assertEquals("RABAOGORDAO", data.decifra(new DadosCifra("8811121185 178588141185", "1857")));
    }

    @Test
    public void data_anoInvalido() {
        CifraData data = new CifraData();
        assertEquals("Ano Inválido", data.decifra(new DadosCifra("12951199", "19")));
    }

    // ===================== Metades =====================

    @Test
    public void metades_decifra() {
        CifraMetades met = new CifraMetades();
        assertEquals("SEMPREALERTAS", met.decifra(new DadosCifra("SMRAETSEPELRA")));
    }

    @Test
    public void metades_idaVolta_par() {
        CifraMetades met = new CifraMetades();
        String original = "SEMPREALERTA";
        String cifrado = met.cifra(new DadosCifra(original));
        String decifrado = met.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void metades_idaVolta_impar() {
        CifraMetades met = new CifraMetades();
        String original = "SEMPREALERTAS";
        String cifrado = met.cifra(new DadosCifra(original));
        String decifrado = met.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void metades_vazia() {
        CifraMetades met = new CifraMetades();
        assertEquals("", met.decifra(new DadosCifra("")));
    }

    @Test
    public void metades_umCaracter() {
        CifraMetades met = new CifraMetades();
        assertEquals("A", met.decifra(new DadosCifra("A")));
    }

    @Test
    public void metades_doisCaracteres() {
        CifraMetades met = new CifraMetades();
        String original = "AB";
        String cifrado = met.cifra(new DadosCifra(original));
        assertEquals(original, cifrado);
    }

    // ===================== Numeral =====================

    @Test
    public void numeral_decifra() {
        CifraNumeral num = new CifraNumeral();
        assertEquals("SEMPREALERTA", num.decifra(new DadosCifra("190513161805011205182001", "1")));
    }

    @Test
    public void numeral_idaVolta_chave1() {
        CifraNumeral num = new CifraNumeral();
        String original = "SEMPREALERTA";
        String cifrado = num.cifra(new DadosCifra(original, "1"));
        String decifrado = num.decifra(new DadosCifra(cifrado, "1"));
        assertEquals(original, decifrado);
    }

    @Test
    public void numeral_idaVolta_chave5() {
        CifraNumeral num = new CifraNumeral();
        String original = "ABCXYZ";
        String cifrado = num.cifra(new DadosCifra(original, "5"));
        String decifrado = num.decifra(new DadosCifra(cifrado, "5"));
        assertEquals(original, decifrado);
    }

    @Test
    public void numeral_chavePadrao() {
        CifraNumeral num = new CifraNumeral();
        String original = "ABC";
        String cifrado = num.cifra(new DadosCifra(original, ""));
        String decifrado = num.decifra(new DadosCifra(cifrado, ""));
        assertEquals(original, decifrado);
    }

    // ===================== Caracol =====================

    @Test
    public void caracol_decifra() {
        CifraCaracol car = new CifraCaracol();
        assertEquals("PIROCAOBEMGROSSO", car.decifra(new DadosCifra("PRGMIOOERSSBOCAO")));
    }

    @Test
    public void caracol_idaVolta() {
        CifraCaracol car = new CifraCaracol();
        String original = "EUFELIZNOTECOREE";
        String cifrado = car.cifra(new DadosCifra(original));
        String decifrado = car.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void caracol_comprimentoInvalido() {
        CifraCaracol car = new CifraCaracol();
        assertEquals("Comprimento Inválido.", car.decifra(new DadosCifra("ABC")));
    }

    @Test
    public void caracol_4x4() {
        CifraCaracol car = new CifraCaracol();
        String original = "ABCDEFGHIJKLMNOP";
        String cifrado = car.cifra(new DadosCifra(original));
        String decifrado = car.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void caracol_1x1() {
        CifraCaracol car = new CifraCaracol();
        assertEquals("A", car.decifra(new DadosCifra("A")));
    }

    @Test
    public void caracol_2x2() {
        CifraCaracol car = new CifraCaracol();
        String original = "ABCD";
        String cifrado = car.cifra(new DadosCifra(original));
        String decifrado = car.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    @Test
    public void caracol_3x3() {
        CifraCaracol car = new CifraCaracol();
        String original = "ABCDEFGHI";
        String cifrado = car.cifra(new DadosCifra(original));
        String decifrado = car.decifra(new DadosCifra(cifrado));
        assertEquals(original, decifrado);
    }

    // ===================== Palavra Chave =====================

    @Test
    public void palavraChave_decifra() {
        CifraPalavraChave pc = new CifraPalavraChave();
        assertEquals("SOU FELIZ", pc.decifra(new DadosCifra("AKB WMTZI", "NO TECOREE")));
    }

    @Test
    public void palavraChave_involutiva() {
        CifraPalavraChave pc = new CifraPalavraChave();
        String original = "SOU FELIZ";
        String cifrado = pc.cifra(new DadosCifra(original, "NO TECOREE"));
        String decifrado = pc.decifra(new DadosCifra(cifrado, "NO TECOREE"));
        assertEquals(original, decifrado);
    }

    @Test
    public void palavraChave_cifraEDecifraIguais() {
        CifraPalavraChave pc = new CifraPalavraChave();
        DadosCifra d = new DadosCifra("HELLO", "CHAVE");
        assertEquals(pc.cifra(d), pc.decifra(d));
    }

    // ===================== Vertical =====================

    @Test
    public void vertical_decifra_cima() {
        CifraVertical vt = new CifraVertical();
        assertEquals("A CONSTRUÇÃO PARTIU", vt.decifra(new DadosCifra("A NRÃOOTÇCSU RUAIPT", "3", "C")));
    }

    @Test
    public void vertical_decifra_baixo() {
        CifraVertical vt = new CifraVertical();
        assertEquals("NO TECOREE EM CADA PIONEIRO", vt.decifra(new DadosCifra("NO TCREEOE EM CDAA POERINIO", "2", "B")));
    }

    @Test
    public void vertical_idaVolta_cima() {
        CifraVertical vt = new CifraVertical();
        String original = "SEGUIR PISTA AMARELA";
        String cifrado = vt.cifra(new DadosCifra(original, "3", "C"));
        CifraVertical vt2 = new CifraVertical();
        String decifrado = vt2.decifra(new DadosCifra(cifrado, "3", "C"));
        assertEquals(original, decifrado);
    }

    @Test
    public void vertical_idaVolta_baixo() {
        CifraVertical vt = new CifraVertical();
        String original = "NO TECOREE EM CADA PIONEIRO";
        String cifrado = vt.cifra(new DadosCifra(original, "2", "B"));
        CifraVertical vt2 = new CifraVertical();
        String decifrado = vt2.decifra(new DadosCifra(cifrado, "2", "B"));
        assertEquals(original, decifrado);
    }

    @Test
    public void vertical_chaveInvalida() {
        CifraVertical vt = new CifraVertical();
        assertEquals("Chave deve ser número", vt.decifra(new DadosCifra("ABC", "abc", "C")));
    }

    @Test(timeout = 5000)
    public void vertical_espacosSeguidos() {
        CifraVertical vt = new CifraVertical();
        String original = "SEGUIR  PISTA   AMARELA";
        for (String dir : new String[]{"C", "B"}) {
            String cifrado = vt.cifra(new DadosCifra(original, "3", dir));
            assertEquals(original, vt.decifra(new DadosCifra(cifrado, "3", dir)));
        }
    }

    // ===================== Horizontal =====================

    @Test
    public void horizontal_decifra_esquerda() {
        CifraHorizontal ht = new CifraHorizontal();
        assertEquals("TECOREE", ht.decifra(new DadosCifra("CETEROE", "3", "E")));
    }

    @Test
    public void horizontal_decifra_esquerda_longo() {
        CifraHorizontal ht = new CifraHorizontal();
        assertEquals("FUNDAMENTOS_CRIPTOGRAFICOS", ht.decifra(new DadosCifra("DNUFNEMA_SOTPIRCRGOTCIFASO", "4", "E")));
    }

    @Test
    public void horizontal_decifra_esquerda_multiPalavra() {
        CifraHorizontal ht = new CifraHorizontal();
        assertEquals("OS BOIS", ht.decifra(new DadosCifra("SO IOBS", "3", "E")));
    }

    @Test
    public void horizontal_idaVolta_esquerda() {
        CifraHorizontal ht = new CifraHorizontal();
        String original = "SEGUIR PISTA AMARELA";
        String cifrado = ht.cifra(new DadosCifra(original, "2", "E"));
        String decifrado = ht.decifra(new DadosCifra(cifrado, "2", "E"));
        assertEquals(original, decifrado);
    }

    @Test
    public void horizontal_direita_semAlteracao() {
        CifraHorizontal ht = new CifraHorizontal();
        String original = "ESCUTA";
        assertEquals(original, ht.decifra(new DadosCifra(original, "3", "D")));
        assertEquals(original, ht.cifra(new DadosCifra(original, "3", "D")));
    }

    @Test
    public void horizontal_chaveInvalida() {
        CifraHorizontal ht = new CifraHorizontal();
        assertEquals("Chave deve ser um número", ht.cifra(new DadosCifra("ABC", "abc", "E")));
    }

    // ===================== Anagrama =====================

    @Test
    public void anagrama_decifra() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Anagrama ana = new Anagrama(detetor);
        assertEquals("amor--mora--ramo--mar o", ana.decifra(new DadosCifra("amro")));
    }

    private Anagrama anagramaCom(String palavras, int nucleos) {
        return new Anagrama(new DetetorPortugues(lista(palavras)), nucleos);
    }

    @Test
    public void anagrama_ordenaPorFrequencia() {
        assertEquals("amor--ramo", anagramaCom("amor\nramo\n", 1).decifra(new DadosCifra("ROMA")));
        assertEquals("ramo--amor", anagramaCom("ramo\namor\n", 1).decifra(new DadosCifra("ROMA")));
    }

    @Test
    public void anagrama_variasPalavras() {
        Anagrama ana = anagramaCom("noite\nescura\nescuta\n", 1);
        assertEquals("escura noite", ana.decifra(new DadosCifra("ncoiusterea")));
        assertEquals("escura noite", ana.decifra(new DadosCifra("OCTI NEURASE")));
    }

    @Test
    public void anagrama_acentos() {
        assertEquals("coração", anagramaCom("coração\n", 1).decifra(new DadosCifra("OACAROC")));
    }

    @Test
    public void anagrama_letrasPorExplicar() {
        Anagrama ana = anagramaCom("noite\n", 1);
        assertEquals("noite (sobra: xz)", ana.decifra(new DadosCifra("zetinox")));
        assertEquals("Nenhum anagrama encontrado", ana.decifra(new DadosCifra("bcdfg")));
    }

    @Test
    public void anagrama_maximoDeSolucoes() {
        Anagrama ana = anagramaCom("amor\nramo\nmora\n", 1);
        ana.setMaxSolucoes(2);
        assertEquals("amor--ramo", ana.decifra(new DadosCifra("ROMA")));
        ana.setMaxSolucoes(20);
        assertEquals("amor--ramo--mora", ana.decifra(new DadosCifra("ROMA")));
    }

    @Test(timeout = 20000)
    public void anagrama_multicoreDaOMesmoResultado() throws Exception {
        String asset = "src/main/assets/palavrasTugas.txt";
        Anagrama um = new Anagrama(new DetetorPortugues(new java.io.FileInputStream(asset)), 1);
        Anagrama varios = new Anagrama(new DetetorPortugues(new java.io.FileInputStream(asset)), 4);
        for (String m : new String[]{"tesouronafloresta", "encontronoparque", "omapaestanaigreja"}) {
            assertEquals(um.decifra(new DadosCifra(m)), varios.decifra(new DadosCifra(m)));
        }
    }

    @Test
    public void anagrama_cifra_shuffles() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Anagrama ana = new Anagrama(detetor);
        String cifrado = ana.cifra(new DadosCifra("AMOR"));
        char[] origArr = "AMOR".toCharArray();
        char[] cifArr = cifrado.toCharArray();
        java.util.Arrays.sort(origArr);
        java.util.Arrays.sort(cifArr);
        assertArrayEquals(origArr, cifArr);
    }

    @Test
    public void anagrama_mensagemLonga() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Anagrama ana = new Anagrama(detetor);
        assertEquals("Mensagem muito longa para Anagrama (máx 30 letras)",
                ana.decifra(new DadosCifra("abcdefghijklmnopqrstuvwxyzabcde")));
    }

    @Test
    public void anagrama_vazia() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Anagrama ana = new Anagrama(detetor);
        assertEquals("", ana.decifra(new DadosCifra("")));
    }

    // ===================== Model (integração) =====================

    @Test
    public void model_decifra_cifraInvalida() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("Escolha uma cifra válida",
                model.decifra(new DadosCifra("MSG", "", "", "CifraInexistente")));
    }

    @Test
    public void model_decifra_mensagemVazia() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("Mensagem Vazia",
                model.decifra(new DadosCifra("", "", "", "Alfabeto Invertido")));
    }

    @Test
    public void model_decifra_chaveVazia() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("Chave Vazia",
                model.decifra(new DadosCifra("MSG", "", "", "Data")));
    }

    @Test
    public void model_decifra_direcaoVazia() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("Escolha uma direção",
                model.decifra(new DadosCifra("MSG", "3", "", "Vertical")));
    }

    @Test
    public void model_cifra_alfabetoInvertido() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        String cifrado = model.cifra(new DadosCifra("BOAS", "", "", "Alfabeto Invertido"));
        assertEquals("YLZH", cifrado);
    }

    @Test
    public void model_idaVolta_data() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        String cifrado = model.cifra(new DadosCifra("BOAS", "1932", "", "Data"));
        String decifrado = model.decifra(new DadosCifra(cifrado, "1932", "", "Data"));
        assertEquals("BOAS", decifrado);
    }

    @Test
    public void model_idaVolta_numeral() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        String cifrado = model.cifra(new DadosCifra("SEMPREALERTA", "1", "", "Numeral"));
        String decifrado = model.decifra(new DadosCifra(cifrado, "1", "", "Numeral"));
        assertEquals("SEMPREALERTA", decifrado);
    }

    @Test
    public void model_idaVolta_vertical() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        String cifrado = model.cifra(new DadosCifra("ESCUTA", "3", "C", "Vertical"));
        String decifrado = model.decifra(new DadosCifra(cifrado, "3", "C", "Vertical"));
        assertEquals("ESCUTA", decifrado);
    }

    @Test
    public void model_idaVolta_horizontal() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        String cifrado = model.cifra(new DadosCifra("ESCUTA", "3", "E", "Horizontal"));
        String decifrado = model.decifra(new DadosCifra(cifrado, "3", "E", "Horizontal"));
        assertEquals("ESCUTA", decifrado);
    }

    // ===================== Magic / bestWord =====================

    @Test
    public void model_bestWord_vertical() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("A CONSTRUÇÃO PARTIU // Vertical Chave: 3C", model.bestWord("A NRÃOOTÇCSU RUAIPT"));
    }

    @Test
    public void model_bestWord_horizontal() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("OS BOIS // Horizontal Chave: 3E", model.bestWord("SO IOBS"));
    }

    @Test
    public void model_bestWord_caracol() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("PIROCAOBEMGROSSO // Caracol", model.bestWord("PRGMIOOERSSBOCAO"));
    }

    @Test
    public void model_bestWord_numeral() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("SEMPREALERTA // Numeral", model.bestWord("190513161805011205182001"));
    }

    @Test
    public void model_bestWord_alfaInvertido() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("BOAs // Alfabeto Invertido", model.bestWord("YLZh"));
    }

    @Test
    public void model_bestWord_passaMelros() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("ESCUTA // Passa Melros Chave: 2", model.bestWord("EKHSQMCIKUXXTCSAAP"));
    }

    @Test
    public void model_bestWord_carangueijo() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("Botas // Caranguejo", model.bestWord("satoB"));
    }

    @Test(timeout = 5000)
    public void model_bestWord_espacosSeguidos() throws Exception {
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        Model model = new Model(new DetetorPortugues(inputStream));
        assertTrue(model.bestWord("OLA  MUNDO").contains(" // "));
    }

    @Test
    public void model_emMaiusculas() {
        assertEquals("CORAÇÃO", Model.emMaiusculas("coração"));
        assertEquals("OLÁ MUNDO // Horizontal Chave: 5E", Model.emMaiusculas("olá Mundo // Horizontal Chave: 5E"));
        assertEquals("", Model.emMaiusculas(""));
    }

    // ===================== Leitor de texto =====================

    @Test
    public void leitorTexto_juntaLinhasEEspacos() {
        assertEquals("SO IOBS OLA", LeitorTexto.limpa("  SO  IOBS\nOLA\n"));
        assertEquals("", LeitorTexto.limpa(" \n "));
    }

    // ===================== Detetor de Português =====================

    private DetetorPortugues detetorVazio() {
        return new DetetorPortugues(new java.io.ByteArrayInputStream(new byte[0]));
    }

    @Test
    public void detetor_adicionaVariasPalavras() {
        DetetorPortugues detetor = detetorVazio();
        detetor.addPalavra("  Boa   noite, coração! ");
        assertTrue(detetor.ePalavraPortuguesa("boa"));
        assertTrue(detetor.ePalavraPortuguesa("noite"));
        assertTrue(detetor.ePalavraPortuguesa("coração"));
        assertFalse(detetor.ePalavraPortuguesa("boanoitecoração"));
        assertFalse(detetor.ePalavraPortuguesa(""));
    }

    @Test
    public void detetor_removeVariasPalavras() {
        DetetorPortugues detetor = detetorVazio();
        detetor.addPalavra("boa noite tenda");
        detetor.removePalavra("boa tenda");
        assertFalse(detetor.ePalavraPortuguesa("boa"));
        assertFalse(detetor.ePalavraPortuguesa("tenda"));
        assertTrue(detetor.ePalavraPortuguesa("noite"));
    }

    private DetetorPortugues detetorCom(String palavras) {
        DetetorPortugues detetor = detetorVazio();
        detetor.addPalavra(palavras);
        return detetor;
    }

    @Test
    public void score_duasPalavrasValemMaisQueUmaPopular() {
        DetetorPortugues detetor = detetorCom("seu ele noite para");
        assertTrue(detetor.ratingFrase("xseuxelex") > detetor.ratingFrase("xxxxparax"));
        assertTrue(detetor.ratingFrase("xseuxelex") > detetor.ratingFrase("xxxxnoitex"));
    }

    @Test
    public void score_palavraInteiraValeMaisQuePartida() {
        DetetorPortugues detetor = detetorCom("para pa ra");
        double inteira = detetor.ratingFrase("para");
        detetor.removePalavra("para");
        assertTrue(inteira > detetor.ratingFrase("para"));
    }

    @Test
    public void score_ignoraAcentosEMaiusculas() {
        DetetorPortugues detetor = detetorCom("coração");
        assertEquals(detetor.ratingFrase("coração"), detetor.ratingFrase("CORACAO"), 0.0);
        assertTrue(detetor.ratingFrase("CORACAO") > detetor.ratingFrase("CORACOA"));
    }

    @Test
    public void score_textoCurtoNaoGanhaPorAcaso() {
        DetetorPortugues detetor = detetorCom("por arvore mais");
        assertTrue(detetor.ratingFrase("PROCUREMAARVOREMAISALTA") > detetor.ratingFrase("PORR"));
    }

    @Test
    public void score_simbolosPorDecifrarDescontam() {
        DetetorPortugues detetor = detetorCom("noite");
        assertTrue(detetor.ratingFrase("noite") > detetor.ratingFrase("&&noite&&"));
        assertEquals(0.0, detetor.ratingFrase(""), 0.0);
        assertEquals(0.0, detetor.ratingFrase("&& 12"), 0.0);
    }

    @Test
    public void detetor_listaAsAlteracoesDoUtilizador() {
        DetetorPortugues detetor = new DetetorPortugues(lista("casa\nrio\n"));
        detetor.addPalavra("casa tenda bivaque");
        detetor.removePalavra("rio inexistente");
        assertEquals(java.util.Arrays.asList("bivaque", "tenda"), detetor.palavrasAdicionadas());
        assertEquals(java.util.Arrays.asList("rio"), detetor.palavrasRemovidas());
    }

    @Test
    public void detetor_guardaSoAsAlteracoesDoUtilizador() throws Exception {
        java.io.File pasta = java.nio.file.Files.createTempDirectory("cifras").toFile();
        DetetorPortugues antes = new DetetorPortugues(lista("casa\nrio\n"), pasta);
        antes.addPalavra("bivaque");
        antes.removePalavra("rio");
        antes.updateFicheiro();

        // A app é atualizada com uma lista nova: as alterações mantêm-se
        DetetorPortugues depois = new DetetorPortugues(lista("casa\nrio\ntenda\n"), pasta);
        assertTrue(depois.ePalavraPortuguesa("bivaque"));
        assertTrue(depois.ePalavraPortuguesa("tenda"));
        assertTrue(depois.ePalavraPortuguesa("casa"));
        assertFalse(depois.ePalavraPortuguesa("rio"));

        depois.addPalavra("rio"); // voltar a adicionar anula a remoção
        depois.updateFicheiro();
        assertTrue(new DetetorPortugues(lista("casa\nrio\n"), pasta).ePalavraPortuguesa("rio"));
        for (java.io.File f : pasta.listFiles()) assertTrue(f.delete());
        assertTrue(pasta.delete());
    }

    private java.io.InputStream lista(String palavras) {
        return new java.io.ByteArrayInputStream(palavras.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
