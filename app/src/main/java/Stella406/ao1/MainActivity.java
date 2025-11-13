package Stella406.ao1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText inputUsuario, inputContrasena;
    private Button botonLogin;

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_AUTH = "authenticated";

    // usuario y contraseña válidos
    private final String USUARIO_VALIDO = "admin";
    private final String CONTRASENA_VALIDA = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // si ya está autenticado, saltar directamente a ContactosActivity
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean autenticado = prefs.getBoolean(KEY_AUTH, false);
        if (autenticado) {
            startActivity(new Intent(MainActivity.this, ContactosActivity.class));
            finish();
            return;
        }

        // layout de la pantalla de Login
        setContentView(R.layout.activity_main);

        // vincular vistas
        inputUsuario = findViewById(R.id.inputUsuario);
        inputContrasena = findViewById(R.id.inputContraseña);
        botonLogin = findViewById(R.id.boton);

        // acción al presionar el botón de login
        botonLogin.setOnClickListener(v -> {
            String usuario = inputUsuario.getText().toString().trim();
            String contrasena = inputContrasena.getText().toString().trim();

            // validación de los campos
            if (usuario.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show();
            } else if (usuario.equals(USUARIO_VALIDO) && contrasena.equals(CONTRASENA_VALIDA)) {
                // guardar flag de autenticación
                prefs.edit().putBoolean(KEY_AUTH, true).apply();

                // navegar a la actividad de contactos
                Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, ContactosActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
