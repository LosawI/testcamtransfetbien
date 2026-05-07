package com.example.appliaffichagefluxwebcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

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

public class MainFragment extends CameraFragment {

    /// =================
    /// ATTRIBUTS
    /// =================
    private AspectRatioSurfaceView cameraView;
    private FrameLayout cameraContainer;

    /// ================
    /// MÉTHODES
    /// ================
    @Override
    protected @Nullable IAspectRatio getCameraView() {
        return cameraView;
    }

    @Override
    protected @Nullable ViewGroup getCameraViewContainer() {
        return hasCameraPermission() ? cameraContainer : null;
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this.getContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected @Nullable View getRootView(@NotNull LayoutInflater inflater, @Nullable ViewGroup container) {
        View root = inflater.inflate(R.layout.fragment_main, null);
        cameraView = root.findViewById(R.id.cameraView);
        cameraContainer = root.findViewById(R.id.cameraContainer);
        return root;
    }

    @Override
    public void onCameraState(@NotNull MultiCameraClient.ICamera self, @NotNull State code, @Nullable String msg) {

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
}
