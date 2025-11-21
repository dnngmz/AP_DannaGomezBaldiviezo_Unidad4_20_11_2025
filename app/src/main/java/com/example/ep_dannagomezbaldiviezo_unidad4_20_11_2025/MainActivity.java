package com.example.ep_dannagomezbaldiviezo_unidad4_20_11_2025;

import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private int idEditando = -1;
    EditText etNombre, etId, etTelefono, etDomicilio, etObservaciones, etContacto, etAbreviatura;
    Button btnGuardarEmpresa;
    ListView lvEmpresas;
    String apiUrl = "http://apijobs.somee.com/api/Empresas";
    DBHelper db;
    ArrayList<Empresa> listaEmpresas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(MainActivity.this);

        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        lvEmpresas = findViewById(R.id.listaEmpresas);

        cargarEmpresas();

        etNombre = findViewById(R.id.nombre);
        etId = findViewById(R.id.id);
        etTelefono = findViewById(R.id.telefono);
        etDomicilio = findViewById(R.id.domicilio);
        etObservaciones = findViewById(R.id.observaciones);
        etContacto = findViewById(R.id.contacto);
        etAbreviatura = findViewById(R.id.abreviatura);
        btnGuardarEmpresa = findViewById(R.id.btnGuardarEmpresa);

        btnGuardarEmpresa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (idEditando == -1) {
                    agregarEmpresa();
                } else {
                    actualizarEmpresa();
                }
            }
        });
    }
    public void editarEmpresa(Empresa e) {
        etId.setText(String.valueOf(e.getIdEmpresa()));
        etNombre.setText(e.getNombre());
        etTelefono.setText(e.getTelefono());
        etDomicilio.setText(e.getDomicilio());
        etObservaciones.setText(e.getObservaciones());
        etContacto.setText(e.getContacto());
        etAbreviatura.setText(e.getAbreviatura());

        idEditando = e.getIdEmpresa();
        btnGuardarEmpresa.setText("Actualizar Empresa");
    }
    private void cargarEmpresas() {
        if (hayInternet()) {
            cargarEmpresasDesdeApi();
        } else {
            listaEmpresas = db.obtenerEmpresas();
            lvEmpresas.setAdapter(new EmpresaAdapter(this, listaEmpresas));
        }
    }
    private void cargarEmpresasDesdeApi() {
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder respuesta = new StringBuilder();
            String linea;

            while ((linea = reader.readLine()) != null) {
                respuesta.append(linea);
            }

            JSONArray array = new JSONArray(respuesta.toString());

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Empresa e = new Empresa();

                e.setIdEmpresa(obj.optInt("IdEmpresa", 0));
                e.setNombre(obj.optString("Nombre", ""));
                e.setTelefono(obj.optString("Telefonos", ""));
                e.setDomicilio(obj.optString("Domicilio", ""));
                e.setObservaciones(obj.optString("Observaciones", ""));
                e.setContacto(obj.optString("Contacto", ""));
                e.setAbreviatura(obj.optString("Abreviatura", ""));

                listaEmpresas.add(e);
                db.insertarEmpresa(e, "ok");
            }

            EmpresaAdapter adapter = new EmpresaAdapter(this, listaEmpresas);
            lvEmpresas.setAdapter(adapter);

        } catch (Exception e) {
            Toast.makeText(this, "Error API: usando SQLite", Toast.LENGTH_SHORT).show();
            listaEmpresas = db.obtenerEmpresas();
            lvEmpresas.setAdapter(new EmpresaAdapter(this, listaEmpresas));
        }
    }
    private void actualizarEmpresa() {
        try {
            URL url = new URL(apiUrl + "/" + idEditando);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("PUT");
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            con.setDoOutput(true);

            JSONObject json = new JSONObject();
            json.put("idEmpresa", idEditando);
            json.put("Nombre", etNombre.getText().toString());
            json.put("Telefonos", etTelefono.getText().toString());
            json.put("Domicilio", etDomicilio.getText().toString());
            json.put("Observaciones", etObservaciones.getText().toString());
            json.put("Contacto", etContacto.getText().toString());
            json.put("Abreviatura", etAbreviatura.getText().toString());

            con.getOutputStream().write(json.toString().getBytes());

            int respuesta = con.getResponseCode();

            if (respuesta == HttpURLConnection.HTTP_OK) {
                Toast.makeText(this, "Empresa actualizada", Toast.LENGTH_SHORT).show();

                limpiarCampos();
                listaEmpresas.clear();
                cargarEmpresas();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    public void eliminarEmpresa(Empresa e) {
        try {
            URL url = new URL(apiUrl + "/" + e.getIdEmpresa());
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("DELETE");

            int respuesta = con.getResponseCode();
            if (respuesta == HttpURLConnection.HTTP_OK) {
                Toast.makeText(this, "Empresa eliminada", Toast.LENGTH_SHORT).show();

                listaEmpresas.clear();
                cargarEmpresas();
            }

        } catch (Exception ex) {
            Toast.makeText(this, "Error eliminando: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void agregarEmpresa() {
        Empresa e = new Empresa(
                Integer.parseInt(etId.getText().toString()),
                etNombre.getText().toString(),
                etTelefono.getText().toString(),
                etDomicilio.getText().toString(),
                etObservaciones.getText().toString(),
                etContacto.getText().toString(),
                etAbreviatura.getText().toString()
        );

        if (hayInternet()) {
            guardarEnApi(e);
        } else {
            db.insertarEmpresa(e, "pendiente");
            Toast.makeText(this, "Sin internet, guardado localmente", Toast.LENGTH_SHORT).show();
        }

        listaEmpresas.clear();
        cargarEmpresas();
    }

    private void guardarEnApi(Empresa e) {
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            con.setDoOutput(true);

            JSONObject nuevo = new JSONObject();
            nuevo.put("idEmpresa", e.getIdEmpresa());
            nuevo.put("Nombre", e.getNombre());
            nuevo.put("Telefonos", e.getTelefono());
            nuevo.put("Domicilio", e.getDomicilio());
            nuevo.put("Observaciones", e.getObservaciones());
            nuevo.put("Contacto", e.getContacto());
            nuevo.put("Abreviatura", e.getAbreviatura());

            con.getOutputStream().write(nuevo.toString().getBytes());

            int resp = con.getResponseCode();
            if (resp == HttpURLConnection.HTTP_OK || resp == HttpURLConnection.HTTP_CREATED) {
                Toast.makeText(this, "Empresa agregada en la API", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception ex) {
            db.insertarEmpresa(e, "pendiente");
            Toast.makeText(this, "Error API → Guardado local", Toast.LENGTH_SHORT).show();
        }
    }
    private void sincronizar() {
        if (!hayInternet()) return;

        ArrayList<Empresa> pendientes = db.obtenerPendientes();

        for (Empresa e : pendientes) {
            try {
                guardarEnApi(e);
                SQLiteDatabase sq = db.getWritableDatabase();
                sq.execSQL("UPDATE empresas SET estadoSync='ok' WHERE id=" + e.getIdEmpresa());
            } catch (Exception ex) {}
        }

        listaEmpresas.clear();
        db.getWritableDatabase().execSQL("DELETE FROM empresas");
        cargarEmpresasDesdeApi();

        Toast.makeText(this, "Sincronización completa", Toast.LENGTH_SHORT).show();
    }

    public boolean hayInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
    @Override
    protected void onResume() {
        super.onResume();
        sincronizar();
    }
    private void limpiarCampos() {
        etId.setText("");
        etNombre.setText("");
        etTelefono.setText("");
        etDomicilio.setText("");
        etObservaciones.setText("");
        etContacto.setText("");
        etAbreviatura.setText("");

        idEditando = -1;
        btnGuardarEmpresa.setText("Guardar Empresa");
    }

}