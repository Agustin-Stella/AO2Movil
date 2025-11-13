package Stella406.ao1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "agenda.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_CONTACTS = "contacts";
    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_APELLIDO = "apellido";
    public static final String COL_TELEFONO = "telefono";
    public static final String COL_GENERO = "genero";

    // constructor que inicializa la base de datos
    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    //crear y definir la estructura de la base de datos
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_CONTACTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOMBRE + " TEXT NOT NULL, "
                + COL_APELLIDO + " TEXT, "
                + COL_TELEFONO + " TEXT NOT NULL, "
                + COL_GENERO + " TEXT"
                + ")";
        db.execSQL(CREATE_TABLE);
    }

    // actualiza la base de datos si cambia la versión
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }
    // agrega un nuevo contacto a la base de datos
    public long addContacto(ContactoModel c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NOMBRE, c.getNombre());
        cv.put(COL_APELLIDO, c.getApellido());
        cv.put(COL_TELEFONO, c.getTelefono());
        cv.put(COL_GENERO, c.getGenero());
        long id = db.insert(TABLE_CONTACTS, null, cv);
        db.close();
        return id;
    }
    // obtiene un contacto por su id
    public ContactoModel getContacto(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS,
                new String[]{COL_ID, COL_NOMBRE, COL_APELLIDO, COL_TELEFONO, COL_GENERO},
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);
        ContactoModel c = null;
        if (cursor != null && cursor.moveToFirst()) {
            c = new ContactoModel(
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_APELLIDO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONO)),
                    "",
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_GENERO))
            );
            c.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
            cursor.close();
        }
        db.close();
        return c;
    }
    // devuelve todos los contactos de la base
    public List<ContactoModel> getAllContactos() {
        List<ContactoModel> lista = new ArrayList<>();
        String select = "SELECT * FROM " + TABLE_CONTACTS + " ORDER BY " + COL_NOMBRE + " COLLATE NOCASE ASC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(select, null);
        if (cursor.moveToFirst()) {
            do {
                ContactoModel c = new ContactoModel(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_APELLIDO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONO)),
                        "",
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_GENERO))
                );
                c.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
                lista.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // elimina un contacto por id
    public int deleteContacto(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CONTACTS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
    // actualiza un contacto existente
    public int updateContacto(ContactoModel c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NOMBRE, c.getNombre());
        cv.put(COL_APELLIDO, c.getApellido());
        cv.put(COL_TELEFONO, c.getTelefono());
        cv.put(COL_GENERO, c.getGenero());

        int rows = db.update(TABLE_CONTACTS, cv, COL_ID + "=?", new String[]{String.valueOf(c.getId())});
        db.close();
        return rows;
    }
}
