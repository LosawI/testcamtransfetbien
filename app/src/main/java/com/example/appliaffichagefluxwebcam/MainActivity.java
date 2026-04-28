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

    private FrameLayout cameraContainer;
    private AspectRatioSurfaceView cameraView;
    private TextView statusText;

    @Nullable
    @Override
    protected View getRootView(@NonNull LayoutInflater inflater) {
        View root = inflater.inflate(R.layout.activity_main, null);

        cameraContainer = root.findViewById(R.id.cameraContainer);
        cameraView = root.findViewById(R.id.cameraView);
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
            @NonNull MultiCameraClient.ICamera camera,
            @NonNull ICameraStateCallBack.State state,
            @Nullable String msg) {
    }
}