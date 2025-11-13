package Stella406.ao1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AgregarContactoActivity extends AppCompatActivity {

    private EditText etNuevoNombre, etNuevoApellido, etNuevoTelefono;
    private Button btnGuardarContacto;

    private String modo = "agregar"; // por defecto
    private int posicion = -1; // para saber cuál editar

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_contacto);

        // referencias a los campos
        etNuevoNombre = findViewById(R.id.etNuevoNombre);
        etNuevoApellido = findViewById(R.id.etNuevoApellido);
        etNuevoTelefono = findViewById(R.id.etNuevoTelefono);
        btnGuardarContacto = findViewById(R.id.btnGuardarContacto);

        // recibir datos (modo agregar o editar)
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("modo")) {
            modo = intent.getStringExtra("modo");
            posicion = intent.getIntExtra("posicion", -1);

            if (modo.equals("editar")) {
                // completar campos con datos recibidos
                etNuevoNombre.setText(intent.getStringExtra("nuevoNombre"));
                etNuevoApellido.setText(intent.getStringExtra("nuevoApellido"));
                etNuevoTelefono.setText(intent.getStringExtra("nuevoTelefono"));
                btnGuardarContacto.setText("Guardar cambios");
            } else {
                btnGuardarContacto.setText("Guardar contacto");
            }
        }

        // evento click del botón guardar
        btnGuardarContacto.setOnClickListener(v -> guardarYVolver());
    }

    private void guardarYVolver() {
        String nombre = etNuevoNombre.getText().toString().trim();
        String apellido = etNuevoApellido.getText().toString().trim();
        String telefono = etNuevoTelefono.getText().toString().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Nombre y teléfono son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        // datos que se devuelven al volver
        Intent datosDeVuelta = new Intent();
        datosDeVuelta.putExtra("modo", modo);
        datosDeVuelta.putExtra("nuevoNombre", nombre);
        datosDeVuelta.putExtra("nuevoApellido", apellido);
        datosDeVuelta.putExtra("nuevoTelefono", telefono);
        datosDeVuelta.putExtra("posicion", posicion);

        setResult(RESULT_OK, datosDeVuelta);
        finish();
    }
}
