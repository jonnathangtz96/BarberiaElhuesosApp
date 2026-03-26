package com.gtdigital.barberiahuesos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ImageView ivUserProfileMain;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        // Vinculación de Vistas
        tvWelcome = findViewById(R.id.tv_welcome);
        ivUserProfileMain = findViewById(R.id.iv_user_profile_main);
        LinearLayout btnBook = findViewById(R.id.btn_book);
        LinearLayout btnServices = findViewById(R.id.btn_services);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Carga de datos del usuario logueado
        if (user != null) {
            String displayName = user.getDisplayName();
            if (displayName == null || displayName.isEmpty()) {
                tvWelcome.setText("Welcome back!");
            } else {
                tvWelcome.setText("Welcome back, " + displayName + "!");
            }
            // Cargar la foto real desde Firestore
            cargarFotoPerfil(user.getUid());
        }

        // --- NAVEGACIÓN ---

        // Abrir Perfil al tocar la foto pequeña del Home
        ivUserProfileMain.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        // Abrir Catálogo de Servicios
        btnServices.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CatalogActivity.class));
        });

        // ABRIR PANTALLA DE CITAS (NUEVA FUNCIÓN)
        btnBook.setOnClickListener(v -> {
            // Esto lanza la nueva Activity que acabas de crear
            Intent intent = new Intent(MainActivity.this, AppointmentsActivity.class);
            startActivity(intent);
        });

        // Navegación de la barra inferior
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }
            // Aquí puedes agregar más casos para otros botones del menú
            return true;
        });
    }

    private void cargarFotoPerfil(String uid) {
        db.collection("usuarios").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String url = documentSnapshot.getString("urlFoto");
                if (url != null && !url.isEmpty()) {
                    // Glide pone la foto del link en el círculo dorado del Home
                    Glide.with(this)
                            .load(url)
                            .circleCrop()
                            .placeholder(R.drawable.logo_dorado) // Imagen temporal
                            .into(ivUserProfileMain);
                }
            }
        }).addOnFailureListener(e -> {
            // En caso de error de conexión, no hacemos nada para no molestar al usuario
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar foto al volver del perfil por si el usuario la actualizó
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            cargarFotoPerfil(user.getUid());
        }
    }
}