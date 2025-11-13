package Stella406.ao1;

public class ContactoModel {


    private long id;            // para manejar el contacto en SQLite
    private String nombre;
    private String apellido;
    private String telefono;
    private String domicilio;
    private String genero;


    //constructor para crear contacto nuevo (sin ID)
    public ContactoModel(String nombre, String telefono, String s, String domicilio) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.apellido = "";
        this.domicilio = "";
        this.genero = "";
    }

    // constructor con todos los campos (sin id)
    public ContactoModel(String nombre, String apellido, String telefono, String domicilio, String genero) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.domicilio = domicilio;
        this.genero = genero;
    }

    // constructor con id (para cuando se lee desde la base de datos)
    public ContactoModel(long id, String nombre, String apellido, String telefono, String domicilio, String genero) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.domicilio = domicilio;
        this.genero = genero;
    }

    // getters y setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDomicilio() { return domicilio; }
    public void setDomicilio(String domicilio) { this.domicilio = domicilio; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
}
