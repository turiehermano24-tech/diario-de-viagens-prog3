package br.edu.uemg.diariodeviagens;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.Locale;

import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.diariodeviagens.Model.Viagem;

public class DetalhesActivity extends AppCompatActivity {

    public static final String EXTRA_VIAGEM = "viagem";

    private Viagem viagem;

    private ImageView imgFoto;
    private TextView txtSemFoto;
    private TextView txtTitulo;
    private TextView txtLocal;
    private TextView txtData;
    private TextView txtCoordenadas;
    private TextView txtObservacoes;
    private MaterialButton btnVerNoMapa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes);

        viagem = (Viagem) getIntent().getSerializableExtra(EXTRA_VIAGEM);
        if (viagem == null || viagem.getId() == null) {
            Toast.makeText(
                    this,
                    R.string.viagem_nao_encontrada,
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        imgFoto = findViewById(R.id.imgFotoDetalhes);
        txtSemFoto = findViewById(R.id.txtSemFoto);
        txtTitulo = findViewById(R.id.txtTituloDetalhes);
        txtLocal = findViewById(R.id.txtLocalDetalhes);
        txtData = findViewById(R.id.txtDataDetalhes);
        txtCoordenadas = findViewById(R.id.txtCoordenadasDetalhes);
        txtObservacoes = findViewById(R.id.txtObservacoesDetalhes);
        btnVerNoMapa = findViewById(R.id.btnVerNoMapa);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarDetalhes);
        btnVoltar.setOnClickListener(v -> finish());

        MaterialButton btnEditar = findViewById(R.id.btnEditar);
        btnEditar.setOnClickListener(v -> abrirEdicao());

        MaterialButton btnExcluir = findViewById(R.id.btnExcluir);
        btnExcluir.setOnClickListener(v -> confirmarExclusao());

        btnVerNoMapa.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class))
        );

        preencherTela();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (viagem == null || viagem.getId() == null) {
            return;
        }

        ViagemDAO viagemDAO = new ViagemDAO(this);
        Viagem viagemAtualizada = viagemDAO.buscarViagem(viagem.getId());
        viagemDAO.close();

        if (viagemAtualizada == null) {
            Toast.makeText(
                    this,
                    R.string.viagem_nao_encontrada,
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        viagem = viagemAtualizada;
        preencherTela();
    }

    private void preencherTela() {
        txtTitulo.setText(viagem.getTitulo());

        String local = viagem.getLocal();
        if (local == null || local.trim().isEmpty()) {
            local = getString(R.string.local_nao_informado);
        }
        txtLocal.setText(local);
        txtData.setText(viagem.getData());

        exibirFoto(viagem.getCaminhoFoto());

        boolean temCoordenadas = viagem.getLatitude() != 0
                || viagem.getLongitude() != 0;
        if (temCoordenadas) {
            txtCoordenadas.setText(getString(
                    R.string.localizacao_capturada,
                    formatarCoordenada(viagem.getLatitude()),
                    formatarCoordenada(viagem.getLongitude())
            ));
            btnVerNoMapa.setVisibility(View.VISIBLE);
        } else {
            txtCoordenadas.setText(R.string.localizacao_nao_capturada);
            btnVerNoMapa.setVisibility(View.GONE);
        }

        String observacoes = viagem.getObservacoes();
        if (observacoes == null || observacoes.trim().isEmpty()) {
            observacoes = getString(R.string.sem_observacoes);
        }
        txtObservacoes.setText(observacoes);
    }

    private void exibirFoto(String caminho) {
        if (caminho == null || caminho.trim().isEmpty()) {
            mostrarSemFoto();
            return;
        }

        File arquivo = new File(caminho);
        if (!arquivo.exists()) {
            mostrarSemFoto();
            return;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2;

        Bitmap imagem = BitmapFactory.decodeFile(caminho, options);
        if (imagem == null) {
            mostrarSemFoto();
            return;
        }

        imgFoto.setImageBitmap(imagem);
        imgFoto.setVisibility(View.VISIBLE);
        txtSemFoto.setVisibility(View.GONE);
    }

    private void mostrarSemFoto() {
        imgFoto.setVisibility(View.GONE);
        txtSemFoto.setVisibility(View.VISIBLE);
    }

    private String formatarCoordenada(double valor) {
        return String.format(Locale.getDefault(), "%.6f", valor);
    }

    private void abrirEdicao() {
        Intent intent = new Intent(this, ViagemActivity.class);
        intent.putExtra(ViagemActivity.EXTRA_VIAGEM, viagem);
        startActivity(intent);
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_exclusao_titulo)
                .setMessage(getString(
                        R.string.confirmar_exclusao_mensagem,
                        viagem.getTitulo()
                ))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(
                        R.string.btn_excluir,
                        (dialog, which) -> excluirViagem()
                )
                .show();
    }

    private void excluirViagem() {
        ViagemDAO viagemDAO = new ViagemDAO(this);
        boolean sucesso = viagemDAO.deletarViagem(viagem);
        String mensagemErro = viagemDAO.msmErro;
        viagemDAO.close();

        if (!sucesso) {
            Toast.makeText(
                    this,
                    getString(R.string.erro_excluir, mensagemErro),
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String caminhoFoto = viagem.getCaminhoFoto();
        if (caminhoFoto != null && !caminhoFoto.trim().isEmpty()) {
            File arquivo = new File(caminhoFoto);
            if (arquivo.exists()) {
                arquivo.delete();
            }
        }

        Toast.makeText(
                this,
                R.string.viagem_excluida,
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }
}
