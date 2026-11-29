package com.hygeonix.AcreditaTech;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.servicio.AuthServicio;
import com.hygeonix.AcreditaTech.util.BarrasSistema;
import com.hygeonix.AcreditaTech.util.TemaManager;

/** Se ejecuta una vez al abrir la app, antes de cualquier pantalla. */
public class AcreditaTechApp extends Application {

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
