package br.edu.uemg.diariodeviagens;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.diariodeviagens.Model.Viagem;

public class ViagemActivity extends AppCompatActivity {

    public static final String EXTRA_VIAGEM = "viagem";

    private static final int CODIGO_PERMISSAO_CAMERA = 100;
    private static final int CODIGO_FOTO = 101;
    private static final int CODIGO_PERMISSAO_LOCALIZACAO = 102;
    private static final long TIMEOUT_LOCALIZACAO_MS = 20000;

    private EditText edtTitulo;
    private EditText edtLocal;
    private EditText edtData;
    private EditText edtObservacoes;
    private ImageView imgFotoViagem;
    private MaterialButton btnSalvar;
    private MaterialButton btnTirarFoto;
    private MaterialButton btnLocalizacao;
    private TextView txtTituloTela;
    private TextView txtLocalizacao;

    private Viagem viagemEdicao;
    private File arquivoFoto;
    private String caminhoFotoAtual = "";

    private LocationManager locationManager;
    private LocationListener locationListener;
    private boolean aguardandoLocalizacao = false;
    private double latitudeAtual = 0;
    private double longitudeAtual = 0;
    private boolean temLocalizacao = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timeoutLocalizacao = () -> {
        if (!aguardandoLocalizacao) {
            return;
        }

        aguardandoLocalizacao = false;
        if (locationListener != null) {
            locationManager.removeUpdates(locationListener);
            locationListener = null;
        }

        btnLocalizacao.setEnabled(true);
        if (temLocalizacao) {
            btnLocalizacao.setText(R.string.btn_atualizar_localizacao);
            Toast.makeText(
                    this,
                    R.string.localizacao_ultima_conhecida,
                    Toast.LENGTH_LONG
            ).show();
        } else {
            btnLocalizacao.setText(R.string.btn_usar_localizacao);
            txtLocalizacao.setText(R.string.localizacao_nao_capturada);
            Toast.makeText(
                    this,
                    R.string.localizacao_tempo_esgotado,
                    Toast.LENGTH_LONG
            ).show();
        }
    };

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
        btnLocalizacao = findViewById(R.id.btnLocalizacao);
        txtTituloTela = findViewById(R.id.txtTituloTela);
        txtLocalizacao = findViewById(R.id.txtLocalizacao);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(v -> finish());

        edtData.setOnClickListener(v -> abrirSeletorData());
        btnTirarFoto.setOnClickListener(v -> verificarPermissaoCamera());
        btnLocalizacao.setOnClickListener(v -> verificarPermissaoLocalizacao());
        btnSalvar.setOnClickListener(v -> salvarViagem());

        viagemEdicao = (Viagem) getIntent().getSerializableExtra(EXTRA_VIAGEM);
        if (viagemEdicao != null) {
            preencherFormulario();
        } else {
            edtData.setText(formatoData.format(new Date()));
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(timeoutLocalizacao);
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
            locationListener = null;
        }
        super.onDestroy();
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

        latitudeAtual = viagemEdicao.getLatitude();
        longitudeAtual = viagemEdicao.getLongitude();
        temLocalizacao = latitudeAtual != 0 || longitudeAtual != 0;
        if (temLocalizacao) {
            atualizarTextoLocalizacao();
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
            if (arquivoFoto.exists()) {
                arquivoFoto.delete();
            }
            Toast.makeText(
                    this,
                    R.string.camera_indisponivel,
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private File obterPastaMidias() {
        File base = getExternalFilesDir(null);
        if (base == null) {
            base = getFilesDir();
        }

        File pasta = new File(base, "midias");
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
        return pasta;
    }

    private void verificarPermissaoLocalizacao() {
        if (!temPermissaoLocalizacao()) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    CODIGO_PERMISSAO_LOCALIZACAO
            );
            return;
        }
        obterLocalizacao();
    }

    private boolean temPermissaoLocalizacao() {
        return ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void obterLocalizacao() {
        if (aguardandoLocalizacao) {
            return;
        }

        Location ultimaLocalizacao = obterUltimaLocalizacao();
        if (ultimaLocalizacao != null) {
            aplicarLocalizacao(ultimaLocalizacao);
        }

        ArrayList<String> provedores = new ArrayList<>();
        boolean permissaoFina = ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (permissaoFina
                && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            provedores.add(LocationManager.GPS_PROVIDER);
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            provedores.add(LocationManager.NETWORK_PROVIDER);
        }
        if (provedores.isEmpty()
                && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            provedores.add(LocationManager.GPS_PROVIDER);
        }

        if (provedores.isEmpty()) {
            if (ultimaLocalizacao == null) {
                Toast.makeText(
                        this,
                        R.string.localizacao_indisponivel,
                        Toast.LENGTH_LONG
                ).show();
            }
            return;
        }

        aguardandoLocalizacao = true;
        btnLocalizacao.setEnabled(false);
        btnLocalizacao.setText(R.string.obtendo_localizacao);

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                if (!aguardandoLocalizacao) {
                    return;
                }
                concluirLocalizacao(location);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
            }
        };

        int solicitacoes = 0;
        for (String provedor : provedores) {
            try {
                locationManager.requestSingleUpdate(
                        provedor,
                        locationListener,
                        Looper.getMainLooper()
                );
                solicitacoes++;
            } catch (SecurityException ignored) {
                // Sem permissão para este provedor; tenta o próximo.
            }
        }

        if (solicitacoes == 0) {
            aguardandoLocalizacao = false;
            locationManager.removeUpdates(locationListener);
            locationListener = null;
            btnLocalizacao.setEnabled(true);
            btnLocalizacao.setText(temLocalizacao
                    ? R.string.btn_atualizar_localizacao
                    : R.string.btn_usar_localizacao);
            if (ultimaLocalizacao == null) {
                Toast.makeText(
                        this,
                        R.string.localizacao_indisponivel,
                        Toast.LENGTH_LONG
                ).show();
            }
            return;
        }

        handler.postDelayed(timeoutLocalizacao, TIMEOUT_LOCALIZACAO_MS);
    }

    private Location obterUltimaLocalizacao() {
        if (!temPermissaoLocalizacao()) {
            return null;
        }

        Location melhor = null;
        for (String provedor : locationManager.getProviders(true)) {
            try {
                Location local = locationManager.getLastKnownLocation(provedor);
                if (local != null
                        && (melhor == null || local.getTime() > melhor.getTime())) {
                    melhor = local;
                }
            } catch (SecurityException ignored) {
                // Ignora provedores sem permissão.
            }
        }
        return melhor;
    }

    private void concluirLocalizacao(Location location) {
        aguardandoLocalizacao = false;
        handler.removeCallbacks(timeoutLocalizacao);

        if (locationListener != null) {
            locationManager.removeUpdates(locationListener);
            locationListener = null;
        }

        aplicarLocalizacao(location);
        btnLocalizacao.setEnabled(true);
        btnLocalizacao.setText(R.string.btn_atualizar_localizacao);
        Toast.makeText(
                this,
                R.string.localizacao_sucesso,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void aplicarLocalizacao(Location location) {
        latitudeAtual = location.getLatitude();
        longitudeAtual = location.getLongitude();
        temLocalizacao = true;
        atualizarTextoLocalizacao();
    }

    private void atualizarTextoLocalizacao() {
        txtLocalizacao.setText(getString(
                R.string.localizacao_capturada,
                formatarCoordenada(latitudeAtual),
                formatarCoordenada(longitudeAtual)
        ));
        btnLocalizacao.setText(R.string.btn_atualizar_localizacao);
    }

    private String formatarCoordenada(double valor) {
        return String.format(Locale.getDefault(), "%.6f", valor);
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
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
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
        } else if (requestCode == CODIGO_PERMISSAO_LOCALIZACAO) {
            if (temPermissaoLocalizacao()) {
                obterLocalizacao();
            } else {
                Toast.makeText(
                        this,
                        R.string.permissao_localizacao_negada,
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
        viagem.setLatitude(latitudeAtual);
        viagem.setLongitude(longitudeAtual);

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
