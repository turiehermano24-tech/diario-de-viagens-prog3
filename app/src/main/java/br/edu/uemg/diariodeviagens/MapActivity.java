package br.edu.uemg.diariodeviagens;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.util.ArrayList;

import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.diariodeviagens.Model.Viagem;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        configurarOsmdroid();
        setContentView(R.layout.activity_mapa);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarMapa);
        btnVoltar.setOnClickListener(v -> finish());

        mapView = findViewById(R.id.mapView);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);

        carregarMarcadores();
    }

    private void configurarOsmdroid() {
        IConfigurationProvider config = Configuration.getInstance();
        SharedPreferences preferencias = getSharedPreferences(
                "osmdroid", MODE_PRIVATE
        );
        config.load(this, preferencias);
        config.setUserAgentValue(getPackageName());

        File base = getExternalFilesDir(null);
        if (base == null) {
            base = getFilesDir();
        }
        File pastaOsmdroid = new File(base, "osmdroid");
        config.setOsmdroidBasePath(pastaOsmdroid);
        config.setOsmdroidTileCache(new File(pastaOsmdroid, "tiles"));
    }

    private void carregarMarcadores() {
        ViagemDAO viagemDAO = new ViagemDAO(this);
        ArrayList<Viagem> viagens = viagemDAO.listarViagens();
        viagemDAO.close();

        ArrayList<GeoPoint> pontos = new ArrayList<>();

        for (Viagem viagem : viagens) {
            if (viagem.getLatitude() == 0 && viagem.getLongitude() == 0) {
                continue;
            }

            GeoPoint ponto = new GeoPoint(
                    viagem.getLatitude(),
                    viagem.getLongitude()
            );
            pontos.add(ponto);

            Marker marcador = new Marker(mapView);
            marcador.setPosition(ponto);
            marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marcador.setTitle(viagem.getTitulo());

            String local = viagem.getLocal();
            if (local == null || local.trim().isEmpty()) {
                local = getString(R.string.local_nao_informado);
            }
            marcador.setSnippet(local + " • " + viagem.getData());
            marcador.setOnMarkerClickListener((m, map) -> {
                map.getController().animateTo(m.getPosition());
                m.showInfoWindow();
                return true;
            });

            mapView.getOverlays().add(marcador);
        }

        if (pontos.isEmpty()) {
            mapView.getController().setZoom(4.0);
            mapView.getController().setCenter(new GeoPoint(-14.2350, -51.9253));
            Toast.makeText(
                    this,
                    R.string.mapa_sem_viagens,
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (pontos.size() == 1) {
            mapView.getController().setZoom(13.0);
            mapView.getController().setCenter(pontos.get(0));
            return;
        }

        double norte = -90;
        double sul = 90;
        double leste = -180;
        double oeste = 180;

        for (GeoPoint ponto : pontos) {
            norte = Math.max(norte, ponto.getLatitude());
            sul = Math.min(sul, ponto.getLatitude());
            leste = Math.max(leste, ponto.getLongitude());
            oeste = Math.min(oeste, ponto.getLongitude());
        }

        BoundingBox caixa = new BoundingBox(norte, leste, sul, oeste);
        mapView.post(() -> mapView.zoomToBoundingBox(caixa, true, 120));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (mapView != null) {
            mapView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (mapView != null) {
            mapView.onDetach();
        }
        super.onDestroy();
    }
}
