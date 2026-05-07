package com.example.appliaffichagefluxwebcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraFragment;
import com.jiangdg.ausbc.camera.bean.CameraRequest;
import com.jiangdg.ausbc.render.env.RotateType;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MainFragment extends CameraFragment {

    /// =================
    /// CONSTANTES
    /// =================

    private static final int REQUEST_CAMERA_PERMISSION = 6767;

    /// =================
    /// ATTRIBUTS
    /// =================
    private AspectRatioSurfaceView cameraView;
    private FrameLayout cameraContainer;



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
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION
            );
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
    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onCameraState(@NotNull MultiCameraClient.ICamera self, @NotNull State code, @Nullable String msg) {
        // Sert à afficher le statut de la caméra à l'écran, pas utile
    }


}
