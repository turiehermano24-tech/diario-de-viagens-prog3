package br.edu.uemg.diariodeviagens.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

import br.edu.uemg.diariodeviagens.Model.Viagem;
import br.edu.uemg.diariodeviagens.R;

public class ViagemAdapter extends ArrayAdapter<Viagem> {

    private final LayoutInflater inflater;
    private final Context context;

    public ViagemAdapter(Context context, ArrayList<Viagem> viagens) {
        super(context, 0, viagens);
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView,
                        @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_viagem, parent, false);
        }

        Viagem viagem = getItem(position);
        if (viagem != null) {
            TextView txtTitulo = view.findViewById(R.id.txtTituloViagem);
            TextView txtLocal = view.findViewById(R.id.txtLocalViagem);
            TextView txtData = view.findViewById(R.id.txtDataViagem);

            txtTitulo.setText(viagem.getTitulo());

            String local = viagem.getLocal();
            if (local == null || local.trim().isEmpty()) {
                txtLocal.setText(R.string.local_nao_informado);
            } else {
                txtLocal.setText(local);
            }

            txtData.setText(viagem.getData());
        }

        return view;
    }
}
