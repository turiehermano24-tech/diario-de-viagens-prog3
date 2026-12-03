package br.edu.uemg.diariodeviagens;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.diariodeviagens.Model.Viagem;

public class ViagemActivity extends AppCompatActivity {

    public static final String EXTRA_VIAGEM = "viagem";

    private static final int CODIGO_PERMISSAO_CAMERA = 100;
    private static final int CODIGO_FOTO = 101;

    private EditText edtTitulo;
    private EditText edtLocal;
    private EditText edtData;
    private EditText edtObservacoes;
    private ImageView imgFotoViagem;
    private MaterialButton btnSalvar;
    private MaterialButton btnTirarFoto;
    private TextView txtTituloTela;

    private Viagem viagemEdicao;
    private File arquivoFoto;
    private String caminhoFotoAtual = "";

    private final SimpleDateFormat formatoData =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viagem);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtLocal = findViewById(R.id.edtLocal);
        edtData = findViewById(R.id.edtData);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        imgFotoViagem = findViewById(R.id.imgFotoViagem);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);
        txtTituloTela = findViewById(R.id.txtTituloTela);

        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(v -> finish());

        edtData.setOnClickListener(v -> abrirSeletorData());
        btnTirarFoto.setOnClickListener(v -> verificarPermissaoCamera());
        btnSalvar.setOnClickListener(v -> salvarViagem());

        viagemEdicao = (Viagem) getIntent().getSerializableExtra(EXTRA_VIAGEM);
        if (viagemEdicao != null) {
            preencherFormulario();
        } else {
            edtData.setText(formatoData.format(new Date()));
        }
    }

    private void preencherFormulario() {
        txtTituloTela.setText(R.string.editar_viagem);
        btnSalvar.setText(R.string.btn_atualizar_viagem);
        edtTitulo.setText(viagemEdicao.getTitulo());
        edtLocal.setText(viagemEdicao.getLocal());
        edtData.setText(viagemEdicao.getData());
        edtObservacoes.setText(viagemEdicao.getObservacoes());

        caminhoFotoAtual = viagemEdicao.getCaminhoFoto() == null
                ? ""
                : viagemEdicao.getCaminhoFoto();

        if (!caminhoFotoAtual.isEmpty()) {
            exibirFoto(caminhoFotoAtual);
            btnTirarFoto.setText(R.string.btn_trocar_foto);
        }
    }

    private void abrirSeletorData() {
        Calendar calendario = Calendar.getInstance();

        try {
            Date dataAtual = formatoData.parse(edtData.getText().toString());
            if (dataAtual != null) {
                calendario.setTime(dataAtual);
            }
        } catch (ParseException ignored) {
            // Se o texto atual não for uma data válida, usa a data de hoje.
        }

        new DatePickerDialog(
                this,
                (view, ano, mes, dia) -> {
                    Calendar escolhida = Calendar.getInstance();
                    escolhida.set(ano, mes, dia);
                    edtData.setText(formatoData.format(escolhida.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void verificarPermissaoCamera() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CODIGO_PERMISSAO_CAMERA
            );
            return;
        }
        tirarFoto();
    }

    private void tirarFoto() {
        String dataHora = new SimpleDateFormat(
                "yyyyMMdd_HHmmss", Locale.getDefault()
        ).format(new Date());

        arquivoFoto = new File(
                obterPastaMidias(),
                "FOTO_" + dataHora + ".jpg"
        );

        Uri uriFoto = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                arquivoFoto
        );

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uriFoto);
        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        );

        try {
            startActivityForResult(intent, CODIGO_FOTO);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    R.string.camera_indisponivel,
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private File obterPastaMidias() {
        File pasta = new File(getExternalFilesDir(null), "midias");
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
        return pasta;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != CODIGO_FOTO) {
            return;
        }

        if (resultCode == RESULT_OK) {
            if (arquivoFoto != null
                    && arquivoFoto.exists()
                    && arquivoFoto.length() > 0) {
                caminhoFotoAtual = arquivoFoto.getAbsolutePath();
                exibirFoto(caminhoFotoAtual);
                btnTirarFoto.setText(R.string.btn_trocar_foto);
            } else {
                Toast.makeText(
                        this,
                        R.string.erro_foto,
                        Toast.LENGTH_LONG
                ).show();
            }
        } else if (arquivoFoto != null && arquivoFoto.exists()) {
            // Remove o arquivo vazio quando a câmera é cancelada.
            arquivoFoto.delete();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CODIGO_PERMISSAO_CAMERA) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                tirarFoto();
            } else {
                Toast.makeText(
                        this,
                        R.string.permissao_camera_negada,
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void exibirFoto(String caminho) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 4;

        Bitmap imagem = BitmapFactory.decodeFile(caminho, options);
        if (imagem != null) {
            imgFotoViagem.setImageBitmap(imagem);
            imgFotoViagem.setVisibility(View.VISIBLE);
        } else {
            imgFotoViagem.setVisibility(View.GONE);
        }
    }

    private void salvarViagem() {
        String titulo = edtTitulo.getText().toString().trim();
        String local = edtLocal.getText().toString().trim();
        String data = edtData.getText().toString().trim();
        String observacoes = edtObservacoes.getText().toString().trim();

        if (titulo.isEmpty()) {
            edtTitulo.setError(getString(R.string.erro_titulo));
            edtTitulo.requestFocus();
            return;
        }

        if (data.isEmpty()) {
            edtData.setError(getString(R.string.erro_data));
            edtData.requestFocus();
            return;
        }

        boolean editando = viagemEdicao != null;
        Viagem viagem = editando ? viagemEdicao : new Viagem();

        viagem.setTitulo(titulo);
        viagem.setLocal(local);
        viagem.setData(data);
        viagem.setObservacoes(observacoes);
        viagem.setCaminhoFoto(caminhoFotoAtual);

        if (!editando) {
            viagem.setLatitude(0);
            viagem.setLongitude(0);
        }

        ViagemDAO viagemDAO = new ViagemDAO(this);
        boolean sucesso = editando
                ? viagemDAO.alterarViagem(viagem)
                : viagemDAO.salvarViagem(viagem);
        String mensagemErro = viagemDAO.msmErro;
        viagemDAO.close();

        if (sucesso) {
            Toast.makeText(
                    this,
                    editando ? R.string.viagem_atualizada : R.string.viagem_salva,
                    Toast.LENGTH_SHORT
            ).show();
            finish();
        } else {
            Toast.makeText(
                    this,
                    getString(R.string.erro_salvar, mensagemErro),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
