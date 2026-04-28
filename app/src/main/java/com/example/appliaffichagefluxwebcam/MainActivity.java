package com.example.appliaffichagefluxwebcam;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraActivity;
import com.jiangdg.ausbc.callback.ICameraStateCallBack;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

public class MainActivity extends CameraActivity {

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
        return root;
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