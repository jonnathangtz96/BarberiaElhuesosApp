package com.gtdigital.barberiahuesos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppointmentsActivity extends AppCompatActivity {

    private Spinner spinnerServices;
    private TextView tvSelectedDate;
    private Button btnSelectDate, btnConfirm;
    private RecyclerView rvBarbers;
    private BarberAdapter barberAdapter;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private String fechaSeleccionada = "";
    private String barberoSeleccionado = "";
    private List<String> listaServicios = new ArrayList<>();
    private List<Barbero> listaBarberos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflamos el layout que creamos
        setContentView(R.layout.activity_appointments);

        // Inicializamos Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 1. Vinculamos las vistas con los IDs del XML
        spinnerServices = findViewById(R.id.spinner_services);
        tvSelectedDate = findViewById(R.id.tv_selected_date);
        btnSelectDate = findViewById(R.id.btn_select_date);
        btnConfirm = findViewById(R.id.btn_confirm_appointment);
        rvBarbers = findViewById(R.id.rv_barbers);

        // 2. Configuramos el RecyclerView para que sea horizontal
        rvBarbers.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // 3. Cargamos los datos desde Firestore
        cargarServicios();
        cargarBarberos();

        // 4. Configuramos los clics de los botones
        btnSelectDate.setOnClickListener(v -> mostrarCalendario());
        btnConfirm.setOnClickListener(v -> guardarCita());
    }

    private void cargarServicios() {
        db.collection("servicios").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                listaServicios.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String nombreServicio = document.getString("nombre");
                    if (nombreServicio != null) {
                        listaServicios.add(nombreServicio);
                    }
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, listaServicios);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerServices.setAdapter(adapter);
            }
        });
    }

    private void cargarBarberos() {
        db.collection("barberos").get().addOnSuccessListener(queryDocumentSnapshots -> {
            listaBarberos.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                // Usamos el modelo Barbero.java que ya creaste
                Barbero b = doc.toObject(Barbero.class);
                if (b != null) {
                    listaBarberos.add(b);
                }
            }
            // Inicializamos el adaptador con la lista de la DB
            barberAdapter = new BarberAdapter(listaBarberos, barbero -> {
                barberoSeleccionado = barbero.nombre;
                Toast.makeText(this, "Seleccionaste a: " + barberoSeleccionado, Toast.LENGTH_SHORT).show();
            });
            rvBarbers.setAdapter(barberAdapter);
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al cargar barberos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void mostrarCalendario() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            fechaSeleccionada = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
            tvSelectedDate.setText("Cita para el: " + fechaSeleccionada);
        }, year, month, day);
        dpd.show();
    }

    private void guardarCita() {
        // Validamos que todo esté seleccionado
        if (fechaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Por favor selecciona una fecha", Toast.LENGTH_SHORT).show();
            return;
        }
        if (barberoSeleccionado.isEmpty()) {
            Toast.makeText(this, "Por favor selecciona un barbero", Toast.LENGTH_SHORT).show();
            return;
        }
        if (spinnerServices.getSelectedItem() == null) {
            Toast.makeText(this, "No hay servicios disponibles", Toast.LENGTH_SHORT).show();
            return;
        }

        String servicio = spinnerServices.getSelectedItem().toString();
        String uid = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "";

        // Creamos el mapa de datos para la cita
        Map<String, Object> cita = new HashMap<>();
        cita.put("usuarioId", uid);
        cita.put("servicio", servicio);
        cita.put("fecha", fechaSeleccionada);
        cita.put("barbero", barberoSeleccionado);
        cita.put("status", "Pendiente");

        // Guardamos en la colección "citas"
        db.collection("citas").add(cita).addOnSuccessListener(documentReference -> {
            Toast.makeText(this, "¡Cita agendada con éxito!", Toast.LENGTH_LONG).show();
            finish(); // Cerramos la pantalla y volvemos al Home
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}