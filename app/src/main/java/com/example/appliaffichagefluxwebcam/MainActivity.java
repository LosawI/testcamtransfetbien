package com.example.appliaffichagefluxwebcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraActivity;
import com.jiangdg.ausbc.camera.bean.CameraRequest;
import com.jiangdg.ausbc.render.env.RotateType;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

public class MainActivity extends CameraActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 1001;

    ///  ==== ATTRIBUTS ====
    private FrameLayout cameraContainer;
    private AspectRatioSurfaceView cameraView;
    private TextView statusText;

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
        statusText = root.findViewById(R.id.statusText);
        showDisconnectedUi();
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
        if (hasCameraPermission()) {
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
    protected void onPause() {
        super.onPause();
        MultiCameraClient.ICamera cam = getCurrentCamera();
        if (cam != null && cam.isCameraOpened()) {
            cam.closeCamera();
        }
    }

    @Override
    protected void onDestroy() {
        // On demande d'abord à la librairie de fermer la caméra
        MultiCameraClient.ICamera cam = getCurrentCamera();
        if (cam != null && cam.isCameraOpened()) {
            cam.closeCamera();
        }
        super.onDestroy();
        // On kill tout ce qui est en cours de processus pour éviter les zombies
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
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
        showDisconnectedUi();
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
        return hasCameraPermission() ? cameraContainer : null;
    }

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
@Override
public void onCameraState(MultiCameraClient.ICamera self,
                          @NonNull State code,
                          @Nullable String msg) {
    switch (code) {
        case OPENED:
            showStreamingUi();
            break;
        case CLOSED:
            showDisconnectedUi();
            break;
        case ERROR:
            showErrorUi(msg);
            break;
    }
}

    private void showStreamingUi() {
        if (statusText == null) {
            return;
        }
        statusText.setVisibility(View.VISIBLE);
        statusText.setText(R.string.status_streaming);
    }

    private void showConnectingUi() {
        if (statusText == null) {
            return;
        }
        statusText.setVisibility(View.VISIBLE);
        statusText.setText(R.string.status_connecting);
    }

    private void showDisconnectedUi() {
        if (statusText == null) {
            return;
        }
        statusText.setVisibility(View.VISIBLE);
        statusText.setText(R.string.status_disconnected);
    }

    private void showErrorUi(@Nullable String msg) {
        if (statusText == null) {
            return;
        }
        statusText.setVisibility(View.VISIBLE);
        if (TextUtils.isEmpty(msg)) {
            statusText.setText(R.string.status_disconnected);
            return;
        }
        statusText.setText(getString(R.string.status_error, msg));
    }

    private boolean hasCameraPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }
}