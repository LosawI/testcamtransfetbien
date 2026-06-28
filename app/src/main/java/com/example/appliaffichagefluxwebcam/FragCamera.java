package com.example.appliaffichagefluxwebcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraFragment;
import com.jiangdg.ausbc.camera.bean.CameraRequest;
import com.jiangdg.ausbc.render.env.RotateType;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/**
 * Fragment responsable de l'affichage du flux vidéo d'une caméra externe connectée à l'appareil.
 * <p>
 * Il encapsule la logique de diffusion de la caméra et gère les autorisations
 * d'exécution nécessaires pour y accéder. Cette classe hérite de {@link CameraFragment}.
 * </p>
 * * <b>Exemple d'utilisation :</b>
 * <pre>
 * {@code
 * FragCamera cameraFragment = new FragCamera();
 * getSupportFragmentManager().beginTransaction()
 * .replace(R.id.fragment_container, cameraFragment)
 * .commit();
 * }
 * </pre>
 */

public class FragCamera extends CameraFragment {

    /// =================
    /// ATTRIBUTS
    /// =================
    private AspectRatioSurfaceView cameraView;
    private FrameLayout cameraContainer;


    /// =================
    /// METHODE DEMANDE PERMISSION
    /// =================
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                // Corps vide car on demande la permission mais on a pas besoin de gérer le résultat
            });

    /// ==============
    /// CYCLE DE VIE
    /// ==============
    @Override
    public void onPause(){
        super.onPause();
        closeCamera();
    }

    @Override
    public void onResume() {
        super.onResume();
        if(!hasCameraPermission()){
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    /// ================
    /// MÉTHODES GETTERS
    /// ================
    @Override
    protected @Nullable IAspectRatio getCameraView() {
        return cameraView;
    }

    @Override
    protected @Nullable ViewGroup getCameraViewContainer() {
        return cameraContainer;
    }

    @Override
    protected @Nullable View getRootView(@NotNull LayoutInflater inflater, @Nullable ViewGroup container) {
        View root = inflater.inflate(R.layout.fragment_main, container, false);
        cameraView = root.findViewById(R.id.cameraView);
        cameraContainer = root.findViewById(R.id.cameraContainer);
        return root;
    }

    /// ==============
    /// REQUETE CAMERA
    /// ==============
    /**
     * Construit et retourne la requête de configuration pour la caméra connectée.
     * <p>
     * Cela définit la résolution, le mode de rendu (ici OpenGL), la rotation, la source audio
     * et l'affichage du ratio d'aspect.
     * </p>
     * * @return Une instance de {@link CameraRequest} configurée définissant le flux.
     */
    @NonNull
    @Override
    protected CameraRequest getCameraRequest() {
        return new CameraRequest.Builder()
                .setPreviewWidth(1280)
                .setPreviewHeight(720)
                .setRenderMode(CameraRequest.RenderMode.OPENGL)
                .setDefaultRotateType(RotateType.FLIP_LEFT_RIGHT)
                .setAudioSource(CameraRequest.AudioSource.SOURCE_AUTO)
                .setAspectRatioShow(true)
                .setCaptureRawImage(false)
                .setRawPreviewData(false)
                .create();
    }

    /// ============
    /// UTILITAIRES
    /// ============
    /**
     *
     * @return un booléen, true si l'accès caméra est autorisée, false sinon
     */
    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onCameraState(@NotNull MultiCameraClient.ICamera self, @NotNull State code, @Nullable String msg) {
        // Sert à afficher le statut de la caméra à l'écran, pas utile
    }
}
