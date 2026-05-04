package com.example.appliaffichagefluxwebcam;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.base.CameraFragment;
import com.jiangdg.ausbc.widget.AspectRatioSurfaceView;
import com.jiangdg.ausbc.widget.IAspectRatio;

public class CameraHostFragment extends CameraFragment {

    private FrameLayout cameraContainer;
    private AspectRatioSurfaceView cameraView;
    private TextView statusText;

    @Nullable
    @Override
    protected View getRootView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        View root = inflater.inflate(R.layout.fragment_camera, container, false);
        cameraContainer = root.findViewById(R.id.cameraContainer);
        cameraView = root.findViewById(R.id.cameraView);
        statusText = root.findViewById(R.id.statusText);
        showDisconnectedUi();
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

    public void safeEject() {
        closeCamera();
        showDisconnectedUi();
    }

    private void showStreamingUi() {
        if (statusText == null) {
            return;
        }
        statusText.setVisibility(View.VISIBLE);
        statusText.setText(R.string.status_streaming);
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
}
