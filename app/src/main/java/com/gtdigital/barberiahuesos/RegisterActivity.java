package com.gtdigital.barberiahuesos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPass;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.et_name_reg);
        etEmail = findViewById(R.id.et_email_reg);
        etPass = findViewById(R.id.et_pass_reg);
        btnRegister = findViewById(R.id.btn_register_action);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show();
            } else if (pass.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            } else {
                registrarUsuario(email, pass, name);
            }
        });
    }

    private void registrarUsuario(String email, String pass, String name) {
        // Paso 1: Crear el usuario en Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {

                    // Paso 2: Actualizar el nombre en el perfil de Auth (Opcional pero recomendado)
                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    user.updateProfile(profileUpdates);

                    // Paso 3: Guardar los 4 datos en Firestore (Nombre, Correo, Rol y URL de Foto vacía)
                    Usuario nuevoUsuario = new Usuario(name, email, "cliente", "");

                    db.collection("usuarios").document(user.getUid())
                            .set(nuevoUsuario)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(RegisterActivity.this, "¡Bienvenido a El Huesos!", Toast.LENGTH_SHORT).show();
                                // Ir al MainActivity después de que TODO se guardó
                                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(RegisterActivity.this, "Error en BD: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                }
            } else {
                Toast.makeText(this, "Error al crear cuenta: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}