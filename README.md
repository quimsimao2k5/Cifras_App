# Cifras

Aplicação Android para **cifrar** e **decifrar** mensagens através de vários algoritmos clássicos e recriativos, com foco em rapidez, simplicidade de utilização e redução de erros na aplicação manual das cifras.

A app inclui:
- seleção do algoritmo por interface gráfica;
- modos de **decifrar** e **cifrar** através do botão de cadeado;
- suporte a algoritmos com **chave** e/ou **direção**;
- **Botão Mágico** para tentar encontrar automaticamente a melhor decifração possível;
- página **About** com documentação dos algoritmos;
- página de **Definições** para gerir o conjunto de palavras usado pelo reconhecedor de português.

## Funcionalidades principais

- **13 algoritmos** disponíveis na interface.
- **Menu lateral** com acesso à página principal, definições e about.
- **Toolbar** com alternância entre modo decifrar e modo cifrar.
- **Reconhecedor de palavras portuguesas** usado no Botão Mágico e no algoritmo de Anagrama.
- **Leitura de texto a partir de uma imagem**, da câmara ou da galeria, feita no telemóvel com o ML Kit.
- **Editor do vocabulário** para adicionar ou remover palavras do conjunto interno.
- **Render de Markdown** na página About, com tabelas e navegação interna.

## Algoritmos disponíveis

### Sem chave
- Alfabeto Invertido
- Anagrama
- Caracol
- Caranguejo
- Metades
- Numeral *(com chave opcional)*
- Romano Árabe

### Com chave
- Alfabeto Transposto
- Data
- Horizontal
- Palavra Chave
- Passa Melros
- Vertical

> Nota: o algoritmo **Numeral** pode ser usado sem chave explícita; nesse caso a aplicação assume um valor por defeito.

## Estrutura da aplicação

### `MainActivity`
Ecrã principal da app. É onde o utilizador:
- introduz a mensagem;
- escolhe o algoritmo;
- preenche a chave, quando necessário;
- define a direção nos algoritmos direcionais;
- executa a operação de cifrar ou decifrar.

### `AboutActivity`
Mostra a documentação da aplicação em Markdown a partir de `app/src/main/res/raw/about.md`.

### `SettingActivity`
Permite adicionar e remover palavras do conjunto usado pelo reconhecedor de português.

### `Model`
Centraliza o acesso aos algoritmos, validações e lógica de alto nível da aplicação.

## Estrutura do projeto

```text
Cifras/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/cifras/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle
├── gradle/
├── build.gradle
├── settings.gradle
└── gradlew.bat
```

## Tecnologias utilizadas

- **Java 17**
- **Android SDK 36**
- **AndroidX / AppCompat**
- **Material Components**
- **DrawerLayout**
- **Markwon** para render de Markdown na página About

## Requisitos

Para correr o projeto localmente:
- **Android Studio**
- **JDK 17**
- **Android SDK** compatível com `compileSdk 36`
- Gradle Wrapper incluído no projeto

## Como abrir e correr no Android Studio

1. Abrir o projeto no Android Studio.
2. Esperar pela sincronização do Gradle.
3. Escolher um emulador ou dispositivo físico.
4. Correr a app normalmente com **Run**.

## Build local pela linha de comandos

No Windows PowerShell:

```powershell
Set-Location "C:\Users\Lenovo\AndroidStudioProjects\Cifras"
.\gradlew.bat :app:assembleDebug --console=plain
```

O APK de debug é normalmente gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Instalar o APK de debug no telemóvel

1. Gerar o APK de debug.
2. Copiar `app-debug.apk` para o telemóvel.
3. Abrir o ficheiro no dispositivo Android.
4. Autorizar a instalação, se o sistema pedir.

## Como usar

1. Introduzir a mensagem.
2. Escolher o algoritmo.
3. Preencher a chave, se o algoritmo a exigir.
4. Escolher a direção, se aplicável.
5. Usar o cadeado da toolbar para alternar entre:
   - **Decifrar**
   - **Cifrar**
6. Premir o botão principal para executar a operação.

### Botão Mágico
No modo de decifração, o **Botão Mágico** tenta encontrar automaticamente a melhor interpretação da mensagem com base no reconhecedor de palavras portuguesas.

## Documentação interna

A explicação detalhada dos algoritmos está em:

```text
app/src/main/res/raw/about.md
```

Essa documentação é usada diretamente pela página **About** da aplicação.

## Testes

O projeto inclui a estrutura padrão de testes Android em:

```text
app/src/test/
app/src/androidTest/
```

Atualmente, o repositório contém também os ficheiros de exemplo gerados pelo template do Android Studio.

## Estado do projeto

Projeto em desenvolvimento ativo.

Áreas já trabalhadas no projeto:
- interface principal com toolbar e drawer;
- modo cifrar/decifrar;
- documentação interna em Markdown;
- gestão do conjunto de palavras;
- implementação de vários algoritmos de cifra.

## Dicionário de palavras

O ficheiro `app/src/main/assets/palavrasTugas.txt` tem cerca de 20 000 palavras, da mais para a menos frequente, e é gerado por:

```bash
python ferramentas/gera_dicionario.py
```

Para acrescentar palavras à lista da app, adiciona-as a `ferramentas/palavras_extra.txt` e volta a correr o script.

Fontes, cujas licenças se aplicam à lista gerada:
- [FrequencyWords](https://github.com/hermitdave/FrequencyWords), de Hermit Dave: frequência das palavras (CC BY-SA 4.0);
- [Dicionário pt_PT do LibreOffice](https://github.com/LibreOffice/dictionaries), do Projeto Natura, Universidade do Minho: validação das palavras (GPL/LGPL/MPL).

## Autor

**Quim**  
GitHub: [@quimsimao2k5](https://github.com/quimsimao2k5)


