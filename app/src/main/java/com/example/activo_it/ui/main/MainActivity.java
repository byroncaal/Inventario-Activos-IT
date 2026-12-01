package com.example.activo_it.ui.main;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.activo_it.ui.activo.ActivoAdapter;
import com.example.activo_it.ui.views.BarChartView;
import com.example.activo_it.ui.views.DonutView;
import com.example.activo_it.R;
import com.example.activo_it.ui.activo.agregar_activo;
import com.example.activo_it.data.local.ActivoDao;
import com.example.activo_it.data.model.Activo;
import com.example.activo_it.ui.activo.detalle_activo;
// LoginActivity vive en el paquete ui.auth
import com.example.activo_it.ui.auth.LoginActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements ActivoAdapter.OnActivoClickListener {

    private final ArrayList<Activo> activos = new ArrayList<>();

    private ActivoAdapter adapter;
    private ActivoDao activoDao;

    private TextView tvContador;
    private TextView tvTotalActivos;
    private TextView tvActivosActivos;
    private TextView tvTiposCaption, tvLegActivos, tvLegInactivos;
    private BarChartView chartTipos;
    private DonutView chartEstado;

    private final ActivityResultLauncher<Intent> lanzadorFormulario =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if (resultado.getResultCode() == Activity.RESULT_OK && resultado.getData() != null) {
                    Activo nuevo = (Activo) resultado.getData().getSerializableExtra("EXTRA_ACTIVO");
                    if (nuevo != null) {
                        long id = activoDao.insertar(nuevo);
                        nuevo.setId(id);
                        activos.add(0, nuevo);
                        adapter.actualizarLista(activos);
                        actualizarContador();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> lanzadorDetalle =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if (resultado.getResultCode() == Activity.RESULT_OK && resultado.getData() != null) {
                    Intent data = resultado.getData();
                    String accion = data.getStringExtra("EXTRA_ACCION");
                    int posicion = data.getIntExtra("EXTRA_POSICION", -1);

                    if (posicion < 0 || posicion >= activos.size()) return;

                    if ("ACTUALIZAR".equals(accion)) {
                        Activo actualizado = (Activo) data.getSerializableExtra("EXTRA_ACTIVO");
                        if (actualizado != null) {
                            activoDao.actualizar(actualizado);
                            activos.set(posicion, actualizado);
                        }
                    } else if ("ELIMINAR".equals(accion)) {
                        Activo eliminado = activos.get(posicion);
                        activoDao.eliminar(eliminado.getId());
                        activos.remove(posicion);
                    }

                    adapter.actualizarLista(activos);
                    actualizarContador();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (View v, WindowInsetsCompat insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);

        // Si entró con Google, mostramos quién es debajo del título
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String nombre = user.getDisplayName() != null ? user.getDisplayName() : user.getEmail();
            toolbar.setSubtitle("Hola, " + nombre);
        }

        View btnNuevo = findViewById(R.id.btnNuevo);
        RecyclerView rvActivos = findViewById(R.id.rvActivos);
        TextInputEditText etBuscar = findViewById(R.id.etBuscar);
        tvContador = findViewById(R.id.tvContador);
        tvTotalActivos = findViewById(R.id.tvTotalActivos);
        tvActivosActivos = findViewById(R.id.tvActivosActivos);
        tvTiposCaption = findViewById(R.id.tvTiposCaption);
        tvLegActivos = findViewById(R.id.tvLegActivos);
        tvLegInactivos = findViewById(R.id.tvLegInactivos);
        chartTipos = findViewById(R.id.chartTipos);
        chartEstado = findViewById(R.id.chartEstado);

        activoDao = new ActivoDao(this);
        activos.addAll(activoDao.obtenerTodos());

        adapter = new ActivoAdapter(activos, this);
        rvActivos.setLayoutManager(new LinearLayoutManager(this));
        rvActivos.setAdapter(adapter);

        actualizarContador();

        btnNuevo.setOnClickListener(v -> {
            Intent intent = new Intent(this, agregar_activo.class);
            lanzadorFormulario.launch(intent);
        });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // ===================== MENÚ: CERRAR SESIÓN =====================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_cerrar_sesion) {
            cerrarSesion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cerrarSesion() {
        FirebaseAuth.getInstance().signOut();

        CredentialManager.create(this).clearCredentialStateAsync(
                new ClearCredentialStateRequest(),
                new CancellationSignal(),
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<Void, ClearCredentialException>() {
                    @Override public void onResult(Void result) { }
                    @Override public void onError(ClearCredentialException e) { }
                });

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onActivoClick(Activo activo) {
        int indiceReal = activos.indexOf(activo);

        Intent intent = new Intent(this, detalle_activo.class);
        intent.putExtra("EXTRA_ACTIVO", activo);
        intent.putExtra("EXTRA_POSICION", indiceReal);
        lanzadorDetalle.launch(intent);
    }

    private void actualizarContador() {
        tvContador.setText("Activos (" + activos.size() + "):");

        // Cuenta los activos cuyo estado es "Activo".
        // Si tu clase Activo guarda el estado como boolean, cambia la condición por: a.isEstado()
        int activosCount = 0;
        for (Activo a : activos) {
            if ("Activo".equalsIgnoreCase(a.getEstado())) activosCount++;
        }

        tvTotalActivos.setText(String.valueOf(activos.size()));
        tvActivosActivos.setText(String.valueOf(activosCount));

        // Dona de estado
        int inactivosCount = activos.size() - activosCount;
        chartEstado.setDatos(activosCount, inactivosCount);
        tvLegActivos.setText(String.valueOf(activosCount));
        tvLegInactivos.setText(String.valueOf(inactivosCount));

        // Barras por tipo (Laptop, Monitor...): se agrupan sin distinguir mayúsculas
        Map<String, Integer> porTipo = new LinkedHashMap<>();
        for (Activo a : activos) {
            String t = a.getTipo() == null ? "" : a.getTipo().trim().toLowerCase();
            if (t.isEmpty()) t = "otro";
            porTipo.put(t, porTipo.containsKey(t) ? porTipo.get(t) + 1 : 1);
        }
        List<Map.Entry<String, Integer>> orden = new ArrayList<>(porTipo.entrySet());
        orden.sort((x, y) -> y.getValue() - x.getValue());

        List<Integer> barras = new ArrayList<>();
        for (int i = 0; i < Math.min(5, orden.size()); i++) barras.add(orden.get(i).getValue());
        chartTipos.setDatos(barras);

        if (orden.isEmpty()) {
            tvTiposCaption.setText("Sin datos");
        } else {
            String top = orden.get(0).getKey();
            tvTiposCaption.setText(orden.size() + (orden.size() == 1 ? " tipo" : " tipos")
                    + " · más: " + top);
        }
    }
}