package com.example.appliaffichagefluxwebcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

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
 * Fragment qui gère l'affichage du flux de la caméra branchée à l'appareil
 * <p>
 *     Encapsule le fonctionnement de la retransmission caméra et de la gestion des autorisations nécessaires
 * </p>
 */

public class MainFragment extends CameraFragment {

    /// =================
    /// ATTRIBUTS
    /// =================
    private AspectRatioSurfaceView cameraView;
    private FrameLayout cameraContainer;
    private ImageView imgFauteuil;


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
        imgFauteuil = root.findViewById(R.id.imageFauteuil);
        return root;
    }

    /// ==============
    /// REQUETE CAMERA
    /// ==============
    @NonNull
    @Override
    protected CameraRequest getCameraRequest() {
        return new CameraRequest.Builder()
                .setPreviewWidth(1280)
                .setPreviewHeight(720)
                .setRenderMode(CameraRequest.RenderMode.NORMAL)
                .setDefaultRotateType(RotateType.ANGLE_0)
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
        // Si la caméra renvoie qu'elle est prete, ca veut dire que la view correspondante est prete.
        // On peut donc dessiner l'image dessus.
        if (code == State.OPENED) {

            // Demande à l'application d'afficher l'image
            requireActivity().runOnUiThread(new Runnable() {
                public void run() {
                    if (imgFauteuil != null) {
                        imgFauteuil.setVisibility(View.VISIBLE);
                        imgFauteuil.bringToFront();
                    }
                }
            });
        }

        if(code == State.CLOSED){

            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (imgFauteuil != null) {
                        imgFauteuil.setVisibility(View.INVISIBLE);
                    }
                }
            });
        }
    }
}
