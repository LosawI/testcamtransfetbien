package com.example.appliaffichagefluxwebcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.hardware.usb.UsbDevice;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.List;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraActivity;
import com.jiangdg.ausbc.callback.ICameraStateCallBack;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

public class MainActivity extends CameraActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 1001;

    ///  ==== ATTRIBUTS ====
    private FrameLayout cameraContainer;
    private AspectRatioSurfaceView cameraView;

    ///  ==== METHODES ====

    /**
     * Charge le fichier xml correspondant à cette fenetre d'activité
     * @param inflater
     * @return
     */
    @Nullable
    @Override
    protected View getRootView(@NonNull LayoutInflater inflater) {
        View root = inflater.inflate(R.layout.activity_main, null);

        cameraContainer = root.findViewById(R.id.cameraContainer);
        cameraView = root.findViewById(R.id.cameraView);
        ensureCameraPermission();
        return root;
    }

    /**
     * Vérifie que l'application a la permission d'accéder à la caméra, sinon demande la permission à l'utilisateur
     * On ne demande rien si Android < 6.0 car pas nécessaire
     * On utilise cette méthode directement après la création de la vue
     */
    private void ensureCameraPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.CAMERA},
                REQUEST_CAMERA_PERMISSION
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        ensureCameraPermission();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Vérifie que la permission demandée est bien celle de la caméra
        if (requestCode != REQUEST_CAMERA_PERMISSION) {
            return;
        }
        if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        // Si la permission est accordée, on peut maintenant accéder à la liste des périphériques USB
        List<UsbDevice> devices = getDeviceList();
        if (devices != null && !devices.isEmpty()) {
            // Demande la permission pour le premier périphérique de la liste (qui est aussi le seul car c'est un téléphone donc la caméra)
            requestPermission(devices.get(0));
        }
    }

    /**
     * Indique au moteur sur quelle vue dessiner le retour de la caméra
     * @return cameraView la AspectRatioSurfaceView qui servira d'écran pour la vidéo
     */
    @Nullable
    @Override
    protected IAspectRatio getCameraView() {
        return cameraView;
    }

    /**
     * Renvoie la vue qui représente l'écran de l'application (le container)
     * @return
     */
    @Nullable
    @Override
    protected ViewGroup getCameraViewContainer() {
        return cameraContainer;
    }

    /**
     * Affiche l'état de la caméra, par exemple si elle est connectée ou pas
     * Pas utilisée pour l'instant, peut etre l'implémenter pour debug si besoin
     * @param camera
     * @param state
     * @param msg
     */
    @Override
    public void onCameraState(
            @NonNull MultiCameraClient.ICamera camera,
            @NonNull ICameraStateCallBack.State state,
            @Nullable String msg) {
    }
}