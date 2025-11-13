package Stella406.ao1;



import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class NuevoContactoActivity extends AppCompatActivity {

    private EditText etNombre, etApellido, etTelefono, etDomicilio;
    private RadioGroup rgGenero;
    private RadioButton rbFemenino, rbMasculino;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nuevo_contacto);

        // toolbar
        Toolbar toolbar = findViewById(R.id.toolbarNuevo);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // referencias
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etTelefono = findViewById(R.id.etTelefono);
        etDomicilio = findViewById(R.id.etDomicilio);
        rgGenero = findViewById(R.id.rgGenero);
        rbFemenino = findViewById(R.id.rbFemenino);
        rbMasculino = findViewById(R.id.rbMasculino);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_nuevo_contacto, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Botón atrás
            return true;
        } else if (item.getItemId() == R.id.action_guardar) {
            guardarContacto();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void guardarContacto() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String domicilio = etDomicilio.getText().toString().trim();
        String genero = rbFemenino.isChecked() ? "Femenino" : rbMasculino.isChecked() ? "Masculino" : "";

        // valida
        if (nombre.isEmpty() || apellido.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Por favor completa los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }


        Toast.makeText(this, "Contacto agregado: " + nombre + " " + apellido, Toast.LENGTH_LONG).show();

        // retorna a la pantalla anterior
        finish();
    }
}
