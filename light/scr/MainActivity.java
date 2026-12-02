
// light
// cilent-server network over bluetooth
// server side
// Android 6 Api 23
//
// companion app : switch

package balikbayan.box.light;

import android.app.admin.DevicePolicyManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private View layout;
    private LightService service;
    private boolean access_granted;

    DeviceAdminContract contract1 = new DeviceAdminContract();

    private ActivityResultLauncher<Void> launcher1 = registerForActivityResult(contract1, new ActivityResultCallback<Boolean>() {
        @Override
        public void onActivityResult(Boolean o) {
            if (o)
                requestPermissionBrightness();
            else
                access_granted = false;
        }
    });

    private BrightnessContract contract2 = new BrightnessContract();

    ActivityResultLauncher<Void> launcher2 = registerForActivityResult(contract2, new ActivityResultCallback<Boolean>() {
        @Override
        public void onActivityResult(Boolean o) {
            if (o)
                requestPermissionBluetooth();
            else
                access_granted = false;
        }
    });

    private BluetoothContract contract3 = new BluetoothContract();

    private ActivityResultLauncher<Void> launcher3 = registerForActivityResult(contract3, new ActivityResultCallback<Boolean>() {
        @Override
        public void onActivityResult(Boolean o) {
            if (o)
                initialize();
            else
                access_granted = false;
        }
    });

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            LightService.LightBinder binder = (LightService.LightBinder) iBinder;
            service = binder.getService();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {

        }
    };

    private Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {

            switch (msg.what){
                case Client.GET_LIGHT_COLOR:    onGetLightColor(msg);   break;
                case Client.SET_LIGHT_COLOR:    onSetLightColor(msg);   break;
                default:
                    super.handleMessage(msg);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        // kapag nag wake up o sinuwitch on ang device, kailangan iswipe ang screen
        // ito ay para di na iswipe ang screen
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);

        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);

        layout = findViewById(R.id.main);

        //  +------------------------------------------------------------------------+
        //  |                         request permission                             |
        //  +------------------------------------------------------------------------+

        access_granted = false;

        requestPermissionDeviceAdmin();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Intent intent = new Intent(this, LightService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unbindService(serviceConnection);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus)
            hideNavigationBarCompat();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        MenuCompat.setGroupDividerEnabled(menu, true);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean service_running = false;

        if (service != null) {
            service_running = service.isServiceRunning();
        }

        menu.findItem(R.id.mnuStart).setEnabled(access_granted  && !service_running);
        menu.findItem(R.id.mnuStop).setEnabled(access_granted  && service_running);

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.mnuStart)
            onServiceStart();
        else if (id == R.id.mnuStop)
            onServiceStop();
        else
            return super.onOptionsItemSelected(item);

        return true;
    }

    private void onServiceStart() {
        Messenger messenger = new Messenger(handler);
        Intent intent = new Intent(this, LightService.class);
        intent.putExtra("MESSENGER", messenger);
        startService(intent);
    }

    private void onServiceStop() {

        service.setServiceRunning(false);

        Intent intent = new Intent(this, LightService.class);
        stopService(intent);
    }

    private void onSetLightColor(Message msg) {
        int color = (int) msg.obj;
        setLightColor(color);
    }

    private void onGetLightColor(Message msg) {
        Client client = (Client)msg.obj;
        int color = getLightColor();
        client.send(Client.SHOW_LIGHT_COLOR_DIALOG);
        client.send(color);
    }

    private void requestPermissionDeviceAdmin() {

        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        ComponentName componentName = new ComponentName(this, ComplementDeviceAdminReceiver.class);
        boolean active = devicePolicyManager.isAdminActive(componentName);

        if(active)
            requestPermissionBrightness();
        else
            launcher1.launch(null);
    }

    private void requestPermissionBrightness() {
        if (Settings.System.canWrite(this))
            requestPermissionBluetooth();
        else
            launcher2.launch(null);
    }

    private void requestPermissionBluetooth() {

        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter adaptor = manager.getAdapter();

        if (adaptor != null && adaptor.isEnabled())
            initialize();
        else
            launcher3.launch(null);
    }

    private void initialize() {
        access_granted = true;
    }

    // hide the navigation bar
    private void hideNavigationBarCompat() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.navigationBars());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
    }

    // other way is int color = Color.rgb(red, green, blue);
    private void setLightColor(int color) {
        toolbar.setBackgroundColor(color);
        layout.setBackgroundColor(color);
        getWindow().setStatusBarColor(color);
    }

    private int getLightColor() {
        int color = Color.TRANSPARENT; // Default fallback color

        Drawable background = layout.getBackground();

        if (background instanceof ColorDrawable) {
            color = ((ColorDrawable) background).getColor();
        }

        return color;
    }

}
