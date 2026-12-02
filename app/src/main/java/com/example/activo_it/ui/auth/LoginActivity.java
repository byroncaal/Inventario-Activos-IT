package com.example.activo_it.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.OAuthProvider;

import com.example.activo_it.R;
import com.example.activo_it.data.local.UsuarioDao;
import com.example.activo_it.ui.main.MainActivity;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private UsuarioDao usuarioDao;

    private TextInputEditText etUsuario;
    private TextInputEditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (View v, WindowInsetsCompat insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        usuarioDao = new UsuarioDao(this);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);

        findViewById(R.id.btnIngresar).setOnClickListener(v -> iniciarSesionLocal());
        findViewById(R.id.btnIrARegistro).setOnClickListener(v -> irARegistro());
        findViewById(R.id.btnGoogle).setOnClickListener(v -> iniciarSesion());

        revisarResultadoPendiente();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Sesión de Google ya abierta: entra directo, SIN registrar evento de login
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            abrirPrincipal();
        }
    }

    // ===================== LOGIN LOCAL (SQLite) =====================
    private void iniciarSesionLocal() {
        String usuario = etUsuario.getText() == null ? "" : etUsuario.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();

        if (usuario.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa usuario y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        // El DAO calcula el hash con PasswordUtils y lo compara con el guardado
        if (usuarioDao.validarCredenciales(usuario, password)) {
            registrarLogin("local");
            abrirPrincipal();
        } else {
            etPassword.setText("");
            etPassword.setError("Usuario o contraseña incorrectos");
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }

    private void irARegistro() {
        startActivity(new Intent(this, RegistroActivity.class));
    }

    // ===================== LOGIN / REGISTRO CON GOOGLE =====================
    private void iniciarSesion() {
        OAuthProvider.Builder proveedor = OAuthProvider.newBuilder("google.com");
        proveedor.addCustomParameter("prompt", "select_account");

        mAuth.startActivityForSignInWithProvider(this, proveedor.build())
                .addOnSuccessListener(this::alIniciarConGoogle)
                .addOnFailureListener(this::mostrarErrorGoogle);
    }

    private void revisarResultadoPendiente() {
        Task<AuthResult> pendiente = mAuth.getPendingAuthResult();
        if (pendiente != null) {
            pendiente
                    .addOnSuccessListener(this::alIniciarConGoogle)
                    .addOnFailureListener(this::mostrarErrorGoogle);
        }
    }

    private void alIniciarConGoogle(AuthResult resultado) {
        if (resultado.getUser() == null) {
            Toast.makeText(this, "No se obtuvo la cuenta", Toast.LENGTH_SHORT).show();
            return;
        }
        // Si la cuenta es nueva se registra como sign_up; si ya existía, como login
        boolean esNueva = resultado.getAdditionalUserInfo() != null
                && resultado.getAdditionalUserInfo().isNewUser();
        registrarLogin("google", esNueva);
        abrirPrincipal();
    }

    private void mostrarErrorGoogle(Exception e) {
        Log.w("Login", "Error con Google", e);
        Toast.makeText(this, "No se pudo iniciar sesión: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
    }

    // ===================== ANALYTICS =====================
    private void registrarLogin(String metodo) {
        registrarLogin(metodo, false);
    }

    private void registrarLogin(String metodo, boolean esRegistro) {
        Bundle b = new Bundle();
        b.putString(FirebaseAnalytics.Param.METHOD, metodo);
        String evento = esRegistro ? FirebaseAnalytics.Event.SIGN_UP
                : FirebaseAnalytics.Event.LOGIN;
        FirebaseAnalytics.getInstance(this).logEvent(evento, b);
    }

    private void abrirPrincipal() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}