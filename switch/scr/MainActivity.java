
// switch
// cilent-server network over bluetooth
// client side
// Android 13 Api 33
//
// companion app : light

package balikbayan.box.switch_13;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.CompoundButton;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuCompat;

import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Switch switch1;
    private Client client;
    private Handler handler;
    private boolean access_granted, ignore;

    // reply sa requestPermissionBTConnect
    ActivityResultLauncher<String> launcher1 = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            requestPermissionBTEnability();
        else
            access_granted = false;
    });

    // reply sa requestPermissionBTEnability
    BluetoothContract contract2 = new BluetoothContract();
    ActivityResultLauncher<Void> launcher2 = registerForActivityResult(contract2, new ActivityResultCallback<Boolean>() {
        @Override
        public void onActivityResult(Boolean o) {
            if(o) {
                initialize();
            } else {
                access_granted = false;
            }
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("OFFLINE");
        setSupportActionBar(toolbar);

        //  +------------------------------------------------------------------------+
        //  |                               switch                                   |
        //  +------------------------------------------------------------------------+

        switch1 = findViewById(R.id.switch1);
        switch1.setEnabled(false);

        switch1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton compoundButton, boolean b) {

                if (b)
                    compoundButton.setText(R.string.switch_name_1);
                else
                    compoundButton.setText(R.string.switch_name_2);

                //Log.d("KLGYN", String.format("SWITCH: %s", ignore ? "don't send" : "send"));

                // para di maexecute ang nasababa ng if block
                // ang boolean variable ignore sineset sa OnPowerState
                if (ignore) {
                    ignore = false;
                    return;
                }

                int state = b ? Client.POWER_ON : Client.POWER_OFF;
                client.send(Client.POWER_STATE);
                client.send(state);
            }
        });

        //  +------------------------------------------------------------------------+
        //  |                          handler message                               |
        //  +------------------------------------------------------------------------+

        handler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {

                switch (msg.what){
                        case Client.CONNECTING:                     onClientConnecting(msg);        break;
                    case Client.RUNNING:                            onClientRunning(msg);           break;
                    case Client.SHUTTING_DOWN:                      onClientShuttingDown(msg);      break;
                    case Client.POWER_STATE:                        onPowerState(msg);              break;
                    case Client.SHOW_BRIGHTNESS_DIALOG:             onShowBrightnessDialog(msg);    break;
                    case Client.SHOW_LIGHT_COLOR_DIALOG:            onShowLightColorDialog(msg);    break;
                    case Client.SHOW_SCREEN_OFF_TIME_OUT_DIALOG:    onShowScreenTimeOutDialog(msg); break;
                    default:
                        super.handleMessage(msg);
                }
            }
        };

        //  +------------------------------------------------------------------------+
        //  |                            permission                                  |
        //  +------------------------------------------------------------------------+

        access_granted = false;

        requestPermissionBTConnect();

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        MenuCompat.setGroupDividerEnabled(menu, true);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {

        boolean running = false;

        if (client != null)
            running = client.isRunning();

        menu.findItem(R.id.mnuConnect).setEnabled(access_granted && !running);
        menu.findItem(R.id.mnuDisconnect).setEnabled(access_granted && running);
        menu.findItem(R.id.mnuBrightness).setEnabled(access_granted && running);
        menu.findItem(R.id.mnuColor).setEnabled(access_granted && running);
        menu.findItem(R.id.mnuTimeOut).setEnabled(access_granted && running);
        menu.findItem(R.id.mnuLevel).setEnabled(access_granted && running);

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.mnuConnect)
            onClientConnect();
        else if (id == R.id.mnuDisconnect)
            onClientDisconnect();
        else if (id == R.id.mnuBrightness)
            onToolsBrightness();
        else if (id == R.id.mnuColor)
            onToolsLightColor();
        else if (id == R.id.mnuTimeOut)
            onToolsScreenTimeOut();
        else if (id == R.id.mnuLevel)
            onToolsBatteryLevel();
        else
            return super.onOptionsItemSelected(item);

        return true;
    }

    private void onClientConnect() {
        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        Set<BluetoothDevice> devices = manager.getAdapter().getBondedDevices();
        BluetoothDevice target = null;
        String str = "Lenovo";

        if(devices.size() > 0) {

            for (BluetoothDevice device : devices) {
                if (device.getName().contains(str)) {
                    target = device;
                    break;
                }
            }

            //Log.d("KLGYN", String.format("%-20s%-20s", target.getName(), target.getAddress()));

            client.connect(target);
            new Thread(client).start();
        }
    }

    private void onClientDisconnect() {
        client.shutdown();
    }

    // kukunin nito ang brightness level bago ishow ang dialog
    private void onToolsBrightness() {
        client.send(Client.GET_BRIGHTNESS_LEVEL);
    }

    private void onToolsLightColor() {
        client.send(Client.GET_LIGHT_COLOR);
    }

    private void onToolsScreenTimeOut() {
        client.send(Client.GET_SCREEN_OFF_TIME_OUT);
    }

    private void onToolsBatteryLevel() {
        client.send(Client.GET_BATTERY_LEVEL);
    }

    private void onClientConnecting(Message msg) {
        toolbar.setTitle("CONNECTING ...");
    }

    private void onClientRunning(Message msg) {
        toolbar.setTitle("ONLINE");
        switch1.setEnabled(true);
    }

    private void onClientShuttingDown(Message msg) {
        toolbar.setTitle("OFFLINE");
        switch1.setEnabled(false);
    }

    // maeexecute ng switch1.setChecked() ang onCheckedChanged listener kapag natoggle ang switch
    // ang state2 ay state ng light (server)
    // ang state1 ay kasalakuyang state sng switch (client)
    private void onPowerState(Message msg) {
        int state2 = (int)msg.obj;
        int state1 = switch1.isChecked() ? Client.POWER_ON : Client.POWER_OFF;

        //Log.d("KLGYN", String.format("POWER STATE: %10d%10d", state1, state2));

        if (state1 == Client.POWER_OFF && state2 == Client.POWER_ON) {
            ignore = true;
            switch1.setChecked(true);
        } else if (state1 == Client.POWER_ON && state2 == Client.POWER_OFF) {
            ignore = true;
            switch1.setChecked(false);
        } else {
            ignore = false;
        }
    }

    private void onShowBrightnessDialog(Message msg) {

        int brightness = (int) msg.obj;

        BrightnessDialog dlg = new BrightnessDialog(this, new BrightnessDialog.OnChangeListener() {
            @Override
            public void onChange(int i) {
                client.send(Client.SET_BRIGHTNESS_LEVEL);
                client.send(i);
            }
        }, brightness);

        dlg.show(getSupportFragmentManager(), "brightness dialog");
    }

    private void onShowLightColorDialog(Message msg) {

        int color = (int) msg.obj;

        LightColorDialog dlg = new LightColorDialog(this, new LightColorDialog.OnColorChangeListener() {
            @Override
            public void onColorChange(int red, int green, int blue) {

                int color = Color.rgb(red, green, blue);

                client.send(Client.SET_LIGHT_COLOR);
                client.send(color);
            }
        }, color);

        dlg.show(getSupportFragmentManager(), "light color dialog");

    }

    private void onShowScreenTimeOutDialog(Message msg) {

        int timeout = (int) msg.obj;

        SleepDialog dlg = new SleepDialog(this, new SleepDialog.OnTimeOutChangeListener() {
            @Override
            public void onTimeOutChange(int timeout) {
                client.send(Client.SET_SCREEN_OFF_TIME_OUT);
                client.send(timeout);
            }
        }, timeout);

        dlg.show(getSupportFragmentManager(), "screen time out dialog");
    }

    private void requestPermissionBTConnect() {

        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED)
            requestPermissionBTEnability();
        else
            launcher1.launch(Manifest.permission.BLUETOOTH_CONNECT);
    }

    private void requestPermissionBTEnability() {
        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter adaptor = manager.getAdapter();

        if (adaptor != null && adaptor.isEnabled()) {
            initialize();
        } else {
            launcher2.launch(null);
        }
    }

    private void initialize() {
        access_granted = true;
        ignore = false;
        client = new Client(this, handler);
    }

}
