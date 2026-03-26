package com.gtdigital.barberiahuesos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView tvName, tvEmail;
    private EditText etPhotoUrl;
    private ImageView ivProfilePreview;
    private Button btnLogout, btnSavePhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        tvName = findViewById(R.id.tv_profile_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        etPhotoUrl = findViewById(R.id.et_photo_url);
        ivProfilePreview = findViewById(R.id.iv_profile_image);
        btnSavePhoto = findViewById(R.id.btn_save_profile);
        btnLogout = findViewById(R.id.btn_logout);

        if (user != null) {
            tvName.setText(user.getDisplayName() != null ? user.getDisplayName() : "Barber Fan");
            tvEmail.setText(user.getEmail());
            cargarFotoDesdeFirestore(user.getUid());
        }

        btnSavePhoto.setOnClickListener(v -> {
            String link = etPhotoUrl.getText().toString().trim();
            if (!link.isEmpty()) {
                actualizarFoto(user.getUid(), link);
            } else {
                Toast.makeText(this, "Por favor, pega un enlace", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void cargarFotoDesdeFirestore(String uid) {
        db.collection("usuarios").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String url = documentSnapshot.getString("urlFoto");
                if (url != null && !url.isEmpty()) {
                    Glide.with(this).load(url).circleCrop().into(ivProfilePreview);
                }
            }
        });
    }

    private void actualizarFoto(String uid, String link) {
        db.collection("usuarios").document(uid)
                .update("urlFoto", link)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Foto actualizada correctamente", Toast.LENGTH_SHORT).show();
                    Glide.with(this).load(link).circleCrop().into(ivProfilePreview);
                    etPhotoUrl.setText(""); // Limpiar campo
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show());
    }
}