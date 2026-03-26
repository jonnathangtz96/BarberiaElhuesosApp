package com.gtdigital.barberiahuesos;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class CatalogActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView tvDatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        db = FirebaseFirestore.getInstance();
        tvDatos = findViewById(R.id.tv_datos_firebase);

        // EJECUCIÓN DE LA PRÁCTICA 2.8
        recuperarCortesDeBarberia();
    }

    private void recuperarCortesDeBarberia() {
        db.collection("servicios")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        StringBuilder sb = new StringBuilder();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Aquí ocurre la magia del JSON a Objeto
                            String nombre = document.getString("nombre");
                            String precio = document.getString("precio");

                            sb.append("Corte: ").append(nombre).append("\n")
                                    .append("Precio: $").append(precio).append("\n\n");
                        }
                        tvDatos.setText(sb.toString());
                    } else {
                        Toast.makeText(this, "Error al recuperar datos", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}