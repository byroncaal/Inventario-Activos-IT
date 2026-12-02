package com.example.activo_it.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.activo_it.ui.utils.PasswordUtils;

// DAO: concentra TODO el acceso a datos de la tabla "usuarios" (login y registro).
public class UsuarioDao {

    private final ActivoDbHelper dbHelper;

    public UsuarioDao(Context context) {
        dbHelper = new ActivoDbHelper(context.getApplicationContext());
    }

    // Login: compara contra el HASH guardado, nunca contra texto plano.
    public boolean validarCredenciales(String username, String password) {
        if (username == null || password == null) return false;

        String passwordHash = PasswordUtils.hashPassword(password);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ActivoDbHelper.TABLE_USUARIOS,
                new String[]{ActivoDbHelper.COL_USER_ID},
                ActivoDbHelper.COL_USERNAME + " = ? AND " + ActivoDbHelper.COL_PASSWORD_HASH + " = ?",
                new String[]{username.trim(), passwordHash},
                null, null, null, "1")) {
            return cursor.moveToFirst();
        } finally {
            db.close();
        }
    }

    // ¿Ya existe un usuario con ese nombre?
    public boolean existeUsuario(String username) {
        if (username == null) return false;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ActivoDbHelper.TABLE_USUARIOS,
                new String[]{ActivoDbHelper.COL_USER_ID},
                ActivoDbHelper.COL_USERNAME + " = ?",
                new String[]{username.trim()},
                null, null, null, "1")) {
            return cursor.moveToFirst();
        } finally {
            db.close();
        }
    }

    // Registra un nuevo usuario. Devuelve true si se creó,
    // false si el username ya existe o si falló la inserción.
    public boolean registrar(String username, String password) {
        if (username == null || password == null) return false;
        if (existeUsuario(username)) return false;   // evita el UNIQUE constraint failed en el log

        ContentValues values = new ContentValues();
        values.put(ActivoDbHelper.COL_USERNAME, username.trim());
        values.put(ActivoDbHelper.COL_PASSWORD_HASH, PasswordUtils.hashPassword(password));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            long id = db.insert(ActivoDbHelper.TABLE_USUARIOS, null, values);
            return id != -1;
        } finally {
            db.close();
        }
    }
}