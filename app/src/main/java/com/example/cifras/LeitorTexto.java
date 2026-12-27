package com.example.cifras;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * Transcreve o texto de uma fotografia ou de uma imagem da galeria.
 * O reconhecimento é feito no telemóvel. Tem de ser criado no onCreate da activity.
 */
public class LeitorTexto {

    private final AppCompatActivity activity;
    private final Consumer<String> aoLer;
    private final TextRecognizer reconhecedor;
    private final ActivityResultLauncher<Uri> camara;
    private final ActivityResultLauncher<PickVisualMediaRequest> galeria;

    public LeitorTexto(AppCompatActivity activity, Consumer<String> aoLer) {
        this.activity = activity;
        this.aoLer = aoLer;
        this.reconhecedor = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        this.camara = activity.registerForActivityResult(new ActivityResultContracts.TakePicture(), tirada -> {
            if (tirada) this.le(Uri.fromFile(this.ficheiroFoto()));
            else this.apagaFoto();
        });
        this.galeria = activity.registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) this.le(uri);
        });
    }

    /** Pergunta de onde vem a imagem e, no fim, entrega o texto lido. */
    public void escolheImagem() {
        new MaterialAlertDialogBuilder(this.activity)
                .setTitle(R.string.ler_imagem)
                .setItems(R.array.origens_imagem, (dialogo, opcao) -> {
                    if (opcao == 0) this.abreCamara();
                    else this.abreGaleria();
                })
                .show();
    }

    public void fecha() {
        this.reconhecedor.close();
    }

    private void abreCamara() {
        File foto = this.ficheiroFoto();
        File pasta = foto.getParentFile();
        if (pasta == null || (!pasta.isDirectory() && !pasta.mkdirs())) {
            this.avisa(R.string.erro_ler_imagem);
            return;
        }
        try {
            // A câmara é outra app: só consegue gravar a foto através do FileProvider
            this.camara.launch(FileProvider.getUriForFile(this.activity, this.activity.getPackageName() + ".fotos", foto));
        } catch (ActivityNotFoundException e) {
            this.avisa(R.string.erro_sem_camara);
        }
    }

    private void abreGaleria() {
        try {
            this.galeria.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        } catch (ActivityNotFoundException e) {
            this.avisa(R.string.erro_sem_galeria);
        }
    }

    private void le(Uri imagem) {
        InputImage entrada;
        try {
            entrada = InputImage.fromFilePath(this.activity, imagem);
        } catch (IOException e) {
            this.avisa(R.string.erro_ler_imagem);
            this.apagaFoto();
            return;
        }
        this.avisa(R.string.a_ler_imagem);
        this.reconhecedor.process(entrada)
                .addOnSuccessListener(this.activity, resultado -> {
                    String texto = limpa(resultado.getText());
                    if (texto.isEmpty()) this.avisa(R.string.imagem_sem_texto);
                    else this.aoLer.accept(texto);
                })
                .addOnFailureListener(this.activity, e -> this.avisa(R.string.erro_ler_imagem))
                .addOnCompleteListener(tarefa -> this.apagaFoto());
    }

    /** As cifras separam palavras por um espaço: junta as linhas e tira espaços a mais. */
    static String limpa(String texto) {
        return texto.trim().replaceAll("\\s+", " ");
    }

    // O nome é sempre o mesmo para sobreviver se o Android fechar a app com a câmara aberta
    private File ficheiroFoto() {
        return new File(new File(this.activity.getCacheDir(), "fotos"), "mensagem.jpg");
    }

    private void apagaFoto() {
        this.ficheiroFoto().delete();
    }

    private void avisa(int mensagem) {
        Toast.makeText(this.activity, mensagem, Toast.LENGTH_SHORT).show();
    }
}
