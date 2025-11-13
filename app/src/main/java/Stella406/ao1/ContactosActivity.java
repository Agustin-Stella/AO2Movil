package Stella406.ao1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class ContactosActivity extends AppCompatActivity {

    private RecyclerView rvContactos;
    private ContactosAdapter adapter;
    private List<ContactoModel> listaContactos;
    private List<ContactoModel> listaFiltrada;
    private EditText etBuscar;
    private View layoutEmpty;
    private FloatingActionButton fabNuevo;

    private DBHelper dbHelper;

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_AUTH = "authenticated";

    // resultado de agregar o editar contacto
    private final ActivityResultLauncher<Intent> contactoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String modo = data.getStringExtra("modo");

                    String nombre = data.getStringExtra("nuevoNombre");
                    String apellido = data.getStringExtra("nuevoApellido");
                    String telefono = data.getStringExtra("nuevoTelefono");

                    if ("editar".equals(modo)) {
                        int pos = data.getIntExtra("posicion", -1);
                        if (pos >= 0 && pos < listaContactos.size()) {
                            ContactoModel contacto = listaContactos.get(pos);
                            contacto.setNombre(nombre);
                            contacto.setApellido(apellido);
                            contacto.setTelefono(telefono);

                            dbHelper.updateContacto(contacto); // actualiza en SQLite
                            recargarContactos();
                            Toast.makeText(this, "Contacto actualizado", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        ContactoModel nuevo = new ContactoModel(nombre, apellido, telefono, "", "");
                        dbHelper.addContacto(nuevo); // guarda en SQLite
                        recargarContactos();
                        Toast.makeText(this, "Contacto agregado", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // validar autenticación guardada
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean autenticado = prefs.getBoolean(KEY_AUTH, false);
        if (!autenticado) {
            Intent intent = new Intent(ContactosActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.contacts_activity);

        // configurar toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // referencias a las vistas
        rvContactos = findViewById(R.id.rvContactos);
        etBuscar = findViewById(R.id.etBuscar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabNuevo = findViewById(R.id.fabNuevoContacto);

        // inicializar base de datos
        dbHelper = new DBHelper(this);

        // cargar contactos desde SQLite
        listaContactos = dbHelper.getAllContactos();
        listaFiltrada = new ArrayList<>(listaContactos);

        // configurar RecyclerView con menú de opciones (editar y eliminar)
        adapter = new ContactosAdapter(this, listaFiltrada, new ContactosAdapter.OnItemActionListener() {
            @Override
            public void onEditar(ContactoModel contacto) {
                int posicion = listaContactos.indexOf(contacto);
                Intent intent = new Intent(ContactosActivity.this, AgregarContactoActivity.class);
                intent.putExtra("modo", "editar");
                intent.putExtra("posicion", posicion);
                intent.putExtra("nuevoNombre", contacto.getNombre());
                intent.putExtra("nuevoApellido", contacto.getApellido());
                intent.putExtra("nuevoTelefono", contacto.getTelefono());
                contactoLauncher.launch(intent);
            }

            @Override
            public void onEliminar(ContactoModel contacto) {
                dbHelper.deleteContacto(contacto.getId()); // elimina de SQLite
                recargarContactos();
                Toast.makeText(ContactosActivity.this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
            }
        });

        rvContactos.setLayoutManager(new LinearLayoutManager(this));
        rvContactos.setAdapter(adapter);

        mostrarVista();

        // filtrado en tiempo real
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        fabNuevo.setOnClickListener(v -> {
            Intent intent = new Intent(ContactosActivity.this, AgregarContactoActivity.class);
            intent.putExtra("modo", "agregar");
            contactoLauncher.launch(intent);
        });
    }

    private void recargarContactos() {
        listaContactos = dbHelper.getAllContactos();
        filtrar(etBuscar.getText().toString());
    }

    private void filtrar(String texto) {
        listaFiltrada.clear();
        if (texto.isEmpty()) {
            listaFiltrada.addAll(listaContactos);
        } else {
            for (ContactoModel contacto : listaContactos) {
                if (contacto.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                        contacto.getTelefono().toLowerCase().contains(texto.toLowerCase())) {
                    listaFiltrada.add(contacto);
                }
            }
        }
        adapter.notifyDataSetChanged();
        mostrarVista();
    }

    private void mostrarVista() {
        if (listaFiltrada.isEmpty()) {
            rvContactos.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            rvContactos.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    // menu superior
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_contactos, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            // Cerrar sesión
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_AUTH, false).apply();

            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();

            // Volver al login
            Intent intent = new Intent(ContactosActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
