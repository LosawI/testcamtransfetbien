package com.example.appliaffichagefluxwebcam;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

// LES BONS IMPORTS !
import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraActivity;
import com.jiangdg.ausbc.callback.ICameraStateCallBack;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

public class MainActivity extends CameraActivity {

    private FrameLayout cameraContainer;
    private AspectRatioSurfaceView cameraView;
    private TextView statusText;

    @Nullable
    @Override
    protected View getRootView(@NonNull LayoutInflater inflater) {
        View root = inflater.inflate(R.layout.activity_main, null);

        cameraContainer = root.findViewById(R.id.cameraContainer);
        cameraView = root.findViewById(R.id.cameraView);
        statusText = root.findViewById(R.id.statusText);

        setStatus("Initialisation en cours...");
        return root;
    }

    @Nullable
    @Override
    protected IAspectRatio getCameraView() {
        return cameraView;
    }

    @Nullable
    @Override
    protected ViewGroup getCameraViewContainer() {
        return cameraContainer;
    }

    @Override
    public void onCameraState(
            @NonNull MultiCameraClient.ICamera camera, // LA BONNE CLASSE !
            @NonNull ICameraStateCallBack.State state,
            @Nullable String msg) {

        String status;
        switch (state) {
            case OPENED:
                status = "✅ Webcam connectée et en direct !";
                break;
            case ERROR:
                status = "❌ Erreur : " + (msg != null ? msg : "inconnue");
                break;
            case CLOSED:
                status = "⚠️ Webcam débranchée.";
                break;
            default:
                status = "État : " + state.name();
                break;
        }
        setStatus(status);
    }

    private void setStatus(String msg) {
        android.util.Log.d("WebcamApp", msg);
        runOnUiThread(() -> {
            if (statusText != null) statusText.setText(msg);
        });
    }
}