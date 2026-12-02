package balikbayan.box.light;

import android.app.admin.DevicePolicyManager;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import android.os.PowerManager;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;

public class Client implements Runnable {

    private final int BUFFER_SIZE = 1024;

    private final int NEED_DATA     = 3001;
    private final int SET_ORDER     = 3002;
    private final int GET_INTEGER   = 3003;

    public static final int FIRST_RUN    = 4001;

    public static final int POWER_STATE = 4002;
    public static final int POWER_ON    = 4003;
    public static final int POWER_OFF    = 4004;

    public static final int SET_BRIGHTNESS_LEVEL    = 4005;
    public static final int GET_BRIGHTNESS_LEVEL    = 4006;

    public static final int SHOW_BRIGHTNESS_DIALOG  = 4007;

    public static final int SET_LIGHT_COLOR   = 4008;
    public static final int GET_LIGHT_COLOR    = 4009;

    public static final int SHOW_LIGHT_COLOR_DIALOG  = 4010;

    public static final int SET_SCREEN_OFF_TIME_OUT   = 4011;
    public static final int GET_SCREEN_OFF_TIME_OUT    = 4012;

    public static final int SHOW_SCREEN_OFF_TIME_OUT_DIALOG  = 4013;

    public static final int GET_BATTERY_LEVEL    = 4014;
    public static final int SHOW_BATTERY_LEVEL    = 4015;

    private BluetoothSocket socket;
    private OutputStream outputstream;
    private Context context;
    private Messenger messenger;
    private boolean running, ignore;

    // ito ay event para malaman kung ang screen ay on o off
    private BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            // ignore kung galing sa client (onPowerState) ang pag on/off ng light
            if (ignore) {
                ignore = false;
                return;
            }

            String action = intent.getAction();
            int state  = 0;

            if (Intent.ACTION_SCREEN_ON.equals(action))
                state = POWER_ON;
            else if (Intent.ACTION_SCREEN_OFF.equals(action))
                state = POWER_OFF;

            Log.d("KLGYN", String.format("%10d", state));

            send(POWER_STATE);
            send(state);
        }
    };

    public Client(Context context, BluetoothSocket socket, Messenger messenger) {
        this.context = context;
        this.socket = socket;
        this.messenger = messenger;

        running = ignore = false;
    }

    public void shutdown() {
        try {
            socket.close();
        } catch (IOException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    public void send(int value) {
        ByteBuffer bb;
        byte[] b;

        try {
            bb = ByteBuffer.allocate(Integer.SIZE / 8);
            bb.putInt(value);
            b = bb.array();
            outputstream.write(b);
        } catch (IOException e){
            Log.d("KLGYN", e.toString());
        }
    }

    public boolean isRunning() {
        return running;
    }

    private void onSetOrder(boolean[] need_data, ArrayList<Integer> order, int[] next, int task) {

        need_data[0] = false;

        switch (task) {

            case POWER_STATE:
                order.add(GET_INTEGER);
                order.add(POWER_STATE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case GET_BRIGHTNESS_LEVEL:
                order.add(GET_BRIGHTNESS_LEVEL);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case SET_BRIGHTNESS_LEVEL:
                order.add(GET_INTEGER);
                order.add(SET_BRIGHTNESS_LEVEL);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case GET_LIGHT_COLOR:
                order.add(GET_LIGHT_COLOR);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case SET_LIGHT_COLOR:
                order.add(GET_INTEGER);
                order.add(SET_LIGHT_COLOR);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case GET_SCREEN_OFF_TIME_OUT:
                order.add(GET_SCREEN_OFF_TIME_OUT);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case SET_SCREEN_OFF_TIME_OUT:
                order.add(GET_INTEGER);
                order.add(SET_SCREEN_OFF_TIME_OUT);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case GET_BATTERY_LEVEL:
                order.add(GET_BATTERY_LEVEL);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            default:
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
        }

        next[0] = order.remove(0);
    }

    //   |<--------------------------------- BUFFER_SIZE ------------------------------->|
    //             |<------------ on hand ----------->|<---------- buffer size --------->|
    //   +----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+
    //   |  0 |  1 |  2 |  3 |  4 |  5 |  6 |  7 |  8 |  9 | 10 | 11 | 12 | 13 | 14 | 15 |
    //   +----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+
    //                ^                                  ^
    //                |                                  |
    //             index[0]                           index[1]

    private void onNeedData(byte[] buffer, int[] index, int[] buffer_size, boolean[] need_data, ArrayList<Integer> order, int[] next) {
        int i, k, n;

        n = index[1] - index[0];
        k = index[0];
        for (i = 0; i < n; i++)
            buffer[i] = buffer[k++];

        index[0] = 0;
        index[1] = n;

        buffer_size[0] = BUFFER_SIZE - index[1];
        need_data[0] = true;

        next[0] = order.remove(0);
    }

    private void onGetInteger(byte[] buffer, int[] index, ArrayList<Integer> order, int[] next, int[] value) {
        ByteBuffer bb;
        int avail_size, req_size;

        avail_size = index[1] - index[0];
        req_size = Integer.SIZE / 8;

        if (avail_size < req_size) {
            order.add(0, GET_INTEGER);
            next[0] = NEED_DATA;
            return;
        }

        bb = ByteBuffer.wrap(buffer, index[0], req_size);
        value[0] = bb.getInt();

        index[0] += req_size;
        next[0] = order.remove(0);
    }

    // ito ay kapag ang client ay kumonekta sa server
    // isend sa client kung ang light ay naka-on o naka-off
    private void onFirstRun(ArrayList<Integer> order, int[] next) {
        PowerManager manager;
        boolean screen_on;

        manager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        screen_on = manager.isInteractive();

        send(POWER_STATE);

        if (screen_on)
            send(POWER_ON);
        else
            send(POWER_OFF);

        next[0] = order.remove(0);
    }

    private void onPowerState(ArrayList<Integer> order, int[] next, int state) {

        // i on ang device
        if (state == POWER_ON) {

            ignore = true;

            PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            PowerManager.WakeLock wakeLock = powerManager.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,"MyApp:MyWakelockTag");
            wakeLock.acquire();
            wakeLock.release();
        }

        // i off ang device
        if (state == POWER_OFF) {

            ignore = true;

            DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            devicePolicyManager.lockNow();
        }

        next[0] = order.remove(0);
    }

    // isend sa client ang remining battery charge ng device
    private void onGetBatteryLevel1(ArrayList<Integer> order, int[] next) {
        BatteryManager manager;
        int level;

        manager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);

        level = 0;

        if (manager != null)
            level =  manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);

        send(SHOW_BATTERY_LEVEL);
        send(level);

        next[0] = order.remove(0);
    }

    // isend sa client ang remining battery charge ng device
    private void onGetBatteryLevel2(ArrayList<Integer> order, int[] next) {
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = context.registerReceiver(null, filter);

        int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

        int percentage =   (int)(((float) level / (float) scale) * 100.0f);

        next[0] = order.remove(0);
    }

    private void onSetBrightnessLevel(ArrayList<Integer> order, int[] next, int value) {
        ContentResolver contentResolver = context.getContentResolver();
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, value);

        next[0] = order.remove(0);
    }

    private void onGetBrightnessLevel(ArrayList<Integer> order, int[] next) {
        int brightness = Settings.System.getInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 0);

        send(SHOW_BRIGHTNESS_DIALOG);
        send(brightness);

        next[0] = order.remove(0);
    }

    private void onSetLightColor(ArrayList<Integer> order, int[] next, int value) {
        sengMessage(messenger, SET_LIGHT_COLOR, value);
        next[0] = order.remove(0);
    }

    private void onGetLightColor(ArrayList<Integer> order, int[] next) {
        sengMessage(messenger, GET_LIGHT_COLOR, this);
        next[0] = order.remove(0);
    }

    // update the screen timeout (in milliseconds)
    private void onSetScreenOffTimeOut(ArrayList<Integer> order, int[] next, int value) {

        Settings.System.putInt(context.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, value);

        next[0] = order.remove(0);
    }

    private void onGetScreenOffTimeOut(ArrayList<Integer> order, int[] next) {

        int timeout = Settings.System.getInt(context.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 2000);

        send(SHOW_SCREEN_OFF_TIME_OUT_DIALOG);
        send(timeout);

        next[0] = order.remove(0);
    }

    private void sengMessage(Messenger messenger, int what, Object obj) {
        Message msg = Message.obtain();
        msg.what = what;
        msg.obj = obj;

        try {
            messenger.send(msg);
        } catch (RemoteException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    @Override
    public void run() {
        InputStream inputstream;
        ArrayList<Integer> order = new ArrayList<>();
        int[] buffer_size = new int[1];
        int[] index = new int[2];
        int[] next = new int[1];
        int[] value_i = new int[1];
        long[] value_l = new long[1];
        String[] str = new String[1];
        byte[] buffer = new byte[BUFFER_SIZE];
        boolean[] need_data = new boolean[1];
        int count;

        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

        long tid = android.os.Process.myTid();
        Log.d("KLGYN", String.format("Client thread %d has started.", tid));

        // Register the receiver
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        context.registerReceiver(broadcastReceiver, filter);

        try {

            inputstream = socket.getInputStream();
            outputstream = socket.getOutputStream();

            running = true;

            buffer_size[0] = BUFFER_SIZE;
            count = 0;
            index[0] = index[1] = 0;
            need_data[0] = false;
            next[0] = FIRST_RUN;
            order.add(GET_INTEGER);
            order.add(SET_ORDER);

            while (true) {


                //   |<--------------------------------- BUFFER_SIZE ------------------------------->|
                //                                                |<---------- buffer size --------->|
                //             |<------------ on hand ----------->|<------ received------->|
                //   +----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+
                //   |  0 |  1 |  2 |  3 |  4 |  5 |  6 |  7 |  8 |  9 | 10 | 11 | 12 | 13 | 14 | 15 |
                //   +----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+----+
                //                ^                                  ^
                //                |                                  |
                //             index[0]                           index[1]

                if (need_data[0]) {

                    count = inputstream.read(buffer, index[1], buffer_size[0]);

                    //Log.d("KLGYN", String.format("%10d bytes", count));

                    if (count <= 0) break;

                    index[1] += count;
                    need_data[0] = false;
                }

                switch (next[0]) {
                    case SET_ORDER:		            onSetOrder(need_data, order, next, value_i[0]);					break;
                    case NEED_DATA:		            onNeedData(buffer, index, buffer_size, need_data, order, next); break;
                    case GET_INTEGER:	            onGetInteger(buffer, index, order, next, value_i);				break;
                    case FIRST_RUN:	                onFirstRun(order, next);				                        break;
                    case POWER_STATE:	            onPowerState(order, next, value_i[0]);				            break;
                    case SET_BRIGHTNESS_LEVEL:      onSetBrightnessLevel(order, next, value_i[0]);                  break;
                    case GET_BRIGHTNESS_LEVEL:      onGetBrightnessLevel(order, next);                              break;
                    case SET_LIGHT_COLOR:           onSetLightColor(order, next, value_i[0]);                       break;
                    case GET_LIGHT_COLOR:           onGetLightColor(order, next);                                   break;
                    case SET_SCREEN_OFF_TIME_OUT:   onSetScreenOffTimeOut(order, next, value_i[0]);                 break;
                    case GET_SCREEN_OFF_TIME_OUT:   onGetScreenOffTimeOut(order, next);                             break;
                    case GET_BATTERY_LEVEL:         onGetBatteryLevel1(order, next);                                break;
                }
            }

        } catch (IOException | SecurityException ignore) {

        }

        shutdown();

        running = false;

        // Unregister the receiver
        context.unregisterReceiver(broadcastReceiver);

        Log.d("KLGYN", String.format("Client thread %d has exited.", tid));
    }
}
