"""Gera app/src/main/assets/palavrasTugas.txt (uma palavra por linha, da mais
para a menos frequente).

Uso, na raiz do projeto:  python ferramentas/gera_dicionario.py

Fontes (descarregadas em versões fixas, para o resultado ser sempre o mesmo):
- FrequencyWords, de Hermit Dave: frequência em legendas de português europeu.
  Conteúdo sob CC BY-SA 4.0. https://github.com/hermitdave/FrequencyWords
- Dicionário pt_PT do LibreOffice, do Projeto Natura (Universidade do Minho):
  serve para filtrar gralhas e palavras estrangeiras. GPL/LGPL/MPL.
  https://github.com/LibreOffice/dictionaries
- ferramentas/palavras_extra.txt: palavras escolhidas à mão que têm de entrar.
"""
import re
import unicodedata
import urllib.request
from collections import defaultdict
from pathlib import Path

QUANTAS = 20000
RAIZ = Path(__file__).resolve().parent.parent
EXTRA = RAIZ / "ferramentas" / "palavras_extra.txt"
DESTINO = RAIZ / "app" / "src" / "main" / "assets" / "palavrasTugas.txt"

GITHUB = "https://raw.githubusercontent.com/"
FREQUENCIAS = GITHUB + "hermitdave/FrequencyWords/525f9b560de45753a5ea01069454e72e9aa541c6/content/2018/pt/pt_50k.txt"
CORRETOR = GITHUB + "LibreOffice/dictionaries/79195b017e6d70151337856c59e7d13d311d6630/pt_PT/pt_PT"

VALIDA = re.compile("^[a-záàâãéêíóôõúç]+$")
UMA_LETRA = {"a", "e", "o"}
# Só estas: abreviaturas e numerais romanos de 2 letras aparecem em qualquer texto
DUAS_LETRAS = set(
    "de um eu se do os em da as no na me já só ao te há tu lá ou ir às ti aí cá vá "
    "oh és si ia vi dê vê ah ar pé ai má dá pó la fé li tá eh fã lê hã nu ex né lo "
    "ri pá sé dó pi ré rã ui vã fá cu".split()
)
EXCLUIR = {"iii", "vii", "xii", "xix", "xvi", "xvii", "xviii", "xiv", "xiii", "etc"}


def descarrega(url):
    with urllib.request.urlopen(url, timeout=60) as resposta:
        return resposta.read().decode("utf-8").splitlines()


def sem_acentos(palavra):
    return "".join(c for c in unicodedata.normalize("NFD", palavra) if not unicodedata.combining(c))


def palavras_do_corretor():
    """Expande os prefixos e sufixos do corretor. Ignora nomes próprios."""
    regras = defaultdict(list)
    for linha in descarrega(CORRETOR + ".aff"):
        p = linha.split()
        if len(p) < 5 or p[0] not in ("PFX", "SFX"):
            continue
        tipo, letra, tira, poe, condicao = p[:5]
        poe = poe.split("/")[0]
        regex = None
        if condicao != ".":
            regex = re.compile("^" + condicao if tipo == "PFX" else condicao + "$")
        regras[letra].append((tipo, "" if tira == "0" else tira, "" if poe == "0" else poe, regex))

    palavras = set()
    for linha in descarrega(CORRETOR + ".dic"):
        entrada = linha.split()[0] if linha.split() else ""
        base, _, letras = entrada.partition("/")
        if not base or base != base.lower():
            continue
        palavras.add(base)
        for letra in letras:
            for tipo, tira, poe, regex in regras.get(letra, ()):
                if regex and not regex.search(base):
                    continue
                if tipo == "SFX" and base.endswith(tira):
                    palavras.add(base[: len(base) - len(tira)] + poe)
                elif tipo == "PFX" and base.startswith(tira):
                    palavras.add(poe + base[len(tira):])
    return palavras


def aceitavel(palavra):
    if not VALIDA.match(palavra) or palavra in EXCLUIR:
        return False
    if len(palavra) == 1:
        return palavra in UMA_LETRA
    if len(palavra) == 2:
        return palavra in DUAS_LETRAS
    return True


def main():
    corretor = palavras_do_corretor()
    resultado = []
    for linha in descarrega(FREQUENCIAS):
        palavra = linha.split()[0]
        if aceitavel(palavra) and (palavra in corretor or palavra in UMA_LETRA):
            resultado.append(palavra)
            if len(resultado) == QUANTAS:
                break
    # A app ignora acentos ao comparar, por isso "sao" é repetida se já houver "são"
    conhecidas = {sem_acentos(p) for p in resultado}
    for palavra in EXTRA.read_text(encoding="utf-8").split():
        if sem_acentos(palavra) not in conhecidas:
            conhecidas.add(sem_acentos(palavra))
            resultado.append(palavra)
    DESTINO.write_text("\n".join(resultado) + "\n", encoding="utf-8", newline="\n")
    print(f"{len(resultado)} palavras escritas em {DESTINO}")


if __name__ == "__main__":
    main()
