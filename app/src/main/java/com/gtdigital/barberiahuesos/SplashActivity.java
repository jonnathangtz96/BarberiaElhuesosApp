package com.gtdigital.barberiahuesos;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int DURACION_SPLASH = 3500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logo);
        TextView nombre = findViewById(R.id.tv_nombre);

        // Cargar animaciones individuales
        Animation fade = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation zoom = AnimationUtils.loadAnimation(this, R.anim.zoom_in);

        // Crear un conjunto para ejecutar AMBAS al mismo tiempo
        AnimationSet conjuntoAnimaciones = new AnimationSet(false);
        conjuntoAnimaciones.addAnimation(fade);
        conjuntoAnimaciones.addAnimation(zoom);

        // Iniciar animaciones
        logo.startAnimation(conjuntoAnimaciones);
        nombre.startAnimation(fade);

        // Transición al Home
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        }, DURACION_SPLASH);
    }
}