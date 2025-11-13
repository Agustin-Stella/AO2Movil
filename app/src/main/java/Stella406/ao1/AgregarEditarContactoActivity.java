package Stella406.ao1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AgregarEditarContactoActivity extends AppCompatActivity {

    private EditText etNombre, etApellido, etTelefono, etGenero;
    private Button btnGuardar;
    private DBHelper db;
    private String modo;
    private long idEditar = -1;

    // se ejecuta al crear la actividad (inicializa vistas y detecta si es alta o edición)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_editar);

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etTelefono = findViewById(R.id.etTelefono);
        etGenero = findViewById(R.id.etGenero);
        btnGuardar = findViewById(R.id.btnGuardar);

        db = new DBHelper(this);

        // detecta modo (alta o edicion)
        Intent i = getIntent();
        modo = i.getStringExtra("modo");
        if (modo != null && modo.equals("editar")) {
            idEditar = i.getLongExtra("id", -1);
            ContactoModel c = db.getContacto(idEditar);
            if (c != null) {
                etNombre.setText(c.getNombre());
                etApellido.setText(c.getApellido());
                etTelefono.setText(c.getTelefono());
                etGenero.setText(c.getGenero());
            }
        }

        btnGuardar.setOnClickListener(v -> guardarContacto());
    }


    // guarda un contacto nuevo o actualiza uno existente según el modo
    private void guardarContacto() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String genero = etGenero.getText().toString().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Complete nombre y teléfono", Toast.LENGTH_SHORT).show();
            return;
        }

        if (modo.equals("alta")) {
            long id = db.addContacto(new ContactoModel(nombre, apellido, telefono, "", genero));
            if (id > 0) {
                Toast.makeText(this, "Contacto agregado", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        } else if (modo.equals("editar")) {
            ContactoModel c = new ContactoModel(nombre, apellido, telefono, "", genero);
            c.setId(idEditar);
            int filas = db.updateContacto(c);
            if (filas > 0) {
                Toast.makeText(this, "Contacto actualizado", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        }
    }
}
