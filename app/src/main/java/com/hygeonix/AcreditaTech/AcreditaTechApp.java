package com.hygeonix.AcreditaTech;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.util.AuthServicio;
import com.hygeonix.AcreditaTech.util.BarrasSistema;
import com.hygeonix.AcreditaTech.util.TemaManager;

public class AcreditaTechApp extends Application {

    // Es lo primero que corre al abrir la app. Prepara la base de datos, carga las sesiones guardadas y pone
    // el tema que eligió el usuario. Además, cada vez que se abre una pantalla, le acomoda las barras del
    // teléfono.
    @Override
    public void onCreate() {
        super.onCreate();
        AcreditaDbHelper.iniciar(this);
        AuthServicio.iniciar(this);

        TemaManager.aplicarTemaGuardado(this);

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(@NonNull Activity activity) {
                BarrasSistema.aplicar(activity);
            }

            @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) { }
            @Override public void onActivityResumed(@NonNull Activity activity) { }
            @Override public void onActivityPaused(@NonNull Activity activity) { }
            @Override public void onActivityStopped(@NonNull Activity activity) { }
            @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) { }
            @Override public void onActivityDestroyed(@NonNull Activity activity) { }
        });
    }
}
