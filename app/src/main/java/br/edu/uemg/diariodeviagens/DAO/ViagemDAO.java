package br.edu.uemg.diariodeviagens.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

import br.edu.uemg.diariodeviagens.Model.Viagem;

public class ViagemDAO extends SQLiteOpenHelper {

    private static final String DATABASE = "diariodeviagens";
    private static final int VERSION = 1;

    public String msmErro = "";

    public ViagemDAO(Context context) {
        super(context, DATABASE, null, VERSION);
        msmErro = "";
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE viagens(" +
                "id            INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "titulo        TEXT    NOT NULL, " +
                "local         TEXT, " +
                "data          TEXT    NOT NULL, " +
                "observacoes   TEXT, " +
                "latitude      REAL    NOT NULL DEFAULT 0, " +
                "longitude     REAL    NOT NULL DEFAULT 0, " +
                "caminho_foto  TEXT);";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            db.execSQL("DROP TABLE IF EXISTS viagens");
            onCreate(db);
        }
    }

    public boolean salvarViagem(Viagem viagem) {
        try {
            ContentValues values = new ContentValues();
            values.put("titulo", viagem.getTitulo());
            values.put("local", viagem.getLocal());
            values.put("data", viagem.getData());
            values.put("observacoes", viagem.getObservacoes());
            values.put("latitude", viagem.getLatitude());
            values.put("longitude", viagem.getLongitude());
            values.put("caminho_foto", viagem.getCaminhoFoto());

            long id = getWritableDatabase().insert("viagens", null, values);
            if (id == -1) {
                msmErro = "Não foi possível salvar a viagem";
                return false;
            }
            viagem.setId(id);
            return true;
        } catch (Exception e) {
            msmErro = e.getMessage();
            return false;
        }
    }

    public boolean alterarViagem(Viagem viagem) {
        if (viagem.getId() == null) {
            msmErro = "Viagem sem ID para alterar";
            return false;
        }
        try {
            ContentValues values = new ContentValues();
            values.put("titulo", viagem.getTitulo());
            values.put("local", viagem.getLocal());
            values.put("data", viagem.getData());
            values.put("observacoes", viagem.getObservacoes());
            values.put("latitude", viagem.getLatitude());
            values.put("longitude", viagem.getLongitude());
            values.put("caminho_foto", viagem.getCaminhoFoto());

            String[] args = {viagem.getId().toString()};
            int linhas = getWritableDatabase().update(
                    "viagens", values, "id=?", args
            );
            if (linhas <= 0) {
                msmErro = "Viagem não encontrada";
                return false;
            }
            return true;
        } catch (Exception e) {
            msmErro = e.getMessage();
            return false;
        }
    }

    public boolean deletarViagem(Viagem viagem) {
        if (viagem.getId() == null) {
            msmErro = "Viagem sem ID para deletar";
            return false;
        }
        try {
            String[] args = {viagem.getId().toString()};
            int linhas = getWritableDatabase().delete("viagens", "id=?", args);
            if (linhas <= 0) {
                msmErro = "Viagem não encontrada";
                return false;
            }
            return true;
        } catch (Exception e) {
            msmErro = e.getMessage();
            return false;
        }
    }

    public ArrayList<Viagem> listarViagens() {
        String[] colunas = {
                "id", "titulo", "local", "data", "observacoes",
                "latitude", "longitude", "caminho_foto"
        };
        ArrayList<Viagem> resposta = new ArrayList<>();

        try (Cursor cursor = getReadableDatabase().query(
                "viagens", colunas, null, null, null, null, "id DESC")) {
            while (cursor.moveToNext()) {
                resposta.add(lerViagem(cursor));
            }
        }
        return resposta;
    }

    public Viagem buscarViagem(long id) {
        String[] colunas = {
                "id", "titulo", "local", "data", "observacoes",
                "latitude", "longitude", "caminho_foto"
        };
        String[] args = {String.valueOf(id)};

        try (Cursor cursor = getReadableDatabase().query(
                "viagens", colunas, "id=?", args, null, null, null)) {
            if (cursor.moveToFirst()) {
                return lerViagem(cursor);
            }
        }
        return null;
    }

    private Viagem lerViagem(Cursor cursor) {
        Viagem viagem = new Viagem();
        viagem.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        viagem.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
        viagem.setLocal(cursor.getString(cursor.getColumnIndexOrThrow("local")));
        viagem.setData(cursor.getString(cursor.getColumnIndexOrThrow("data")));
        viagem.setObservacoes(cursor.getString(cursor.getColumnIndexOrThrow("observacoes")));
        viagem.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")));
        viagem.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")));
        viagem.setCaminhoFoto(cursor.getString(cursor.getColumnIndexOrThrow("caminho_foto")));
        return viagem;
    }
}
