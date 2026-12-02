package balikbayan.box.switch_13;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import androidx.fragment.app.FragmentActivity;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class Client implements Runnable {

    private final UUID MY_UUID = UUID.fromString("a410648a-27f8-6644-86a1-adb3f7f0910d");

    private final int BUFFER_SIZE = 1024;

    public static final int CONNECTING      = 2001;
    public static final int RUNNING         = 2002;
    public static final int SHUTTING_DOWN   = 2003;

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
    public static final int SHOW_BATTERY_LEVEL_DIALOG = 4015;

    private BluetoothSocket socket;
    private BluetoothDevice device;
    private OutputStream outputstream;
    private Handler handler;
    private Context context;
    private boolean running;

    public Client(Context context, Handler handler) {
        this.context = context;
        this.handler = handler;
        running = false;
    }

    public void shutdown() {
        try {
            socket.close();
        } catch (IOException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    public void connect(BluetoothDevice device) {
        this.device = device;
    }

    public void send(int value) {
        ByteBuffer bb;
        byte[] b;

        try {
            bb = ByteBuffer.allocate(Integer.BYTES);
            bb.putInt(value);
            b = bb.array();
            outputstream.write(b);
        } catch (IOException e){
            Log.d("KLGYN", e.toString());
        }
    }

    private void sendMessage(Handler handler, int what, Object obj) {
        Message msg;

        msg = handler.obtainMessage(what, obj);
        handler.sendMessage(msg);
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

            case SHOW_BRIGHTNESS_DIALOG:
                order.add(GET_INTEGER);
                order.add(SHOW_BRIGHTNESS_DIALOG);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case SHOW_LIGHT_COLOR_DIALOG:
                order.add(GET_INTEGER);
                order.add(SHOW_LIGHT_COLOR_DIALOG);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case SHOW_SCREEN_OFF_TIME_OUT_DIALOG:
                order.add(GET_INTEGER);
                order.add(SHOW_SCREEN_OFF_TIME_OUT_DIALOG);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case SHOW_BATTERY_LEVEL_DIALOG:
                order.add(GET_INTEGER);
                order.add(SHOW_BATTERY_LEVEL_DIALOG);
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

    private void onFirstRun(ArrayList<Integer> order, int[] next) {
        next[0] = order.remove(0);
    }

    private void onPowerState(ArrayList<Integer> order, int[] next, int value) {
        sendMessage(handler, POWER_STATE, value);
        next[0] = order.remove(0);
    }

    private void onShowBrightnessDialog(ArrayList<Integer> order, int[] next, int value) {
        sendMessage(handler, SHOW_BRIGHTNESS_DIALOG, value);
        next[0] = order.remove(0);
    }

    private void onShowLightColorDialog(ArrayList<Integer> order, int[] next, int value) {
        sendMessage(handler, SHOW_LIGHT_COLOR_DIALOG, value);
        next[0] = order.remove(0);
    }

    private void onShowScreenTimeOutDialog(ArrayList<Integer> order, int[] next, int value) {
        sendMessage(handler, SHOW_SCREEN_OFF_TIME_OUT_DIALOG, value);
        next[0] = order.remove(0);
    }

    private void onShowBatteryLevelDialog(ArrayList<Integer> order, int[] next, int value) {
        String text = String.format(Locale.US,"%d %%", value);
        String caption = "Battery Charge";
        MessageBox dlg = new MessageBox(context, text, caption);
        dlg.show(((FragmentActivity) context).getSupportFragmentManager(), "message box");

        next[0] = order.remove(0);
    }

    @Override
    public void run() {
        InputStream inputstream;
        ArrayList<Integer> order = new ArrayList<>();
        int[] buffer_size = new int[1];
        int[] index = new int[2];
        int[] next = new int[1];
        int[] value_i = new int[1];
        byte[] buffer = new byte[BUFFER_SIZE];
        boolean[] need_data = new boolean[1];
        int count;

        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

        long tid = android.os.Process.myTid();
        Log.d("KLGYN", String.format("Client thread %d has started.", tid));

        sendMessage(handler, CONNECTING, null);

        try {

            socket = device.createRfcommSocketToServiceRecord(MY_UUID);
            socket.connect();

            inputstream = socket.getInputStream();
            outputstream = socket.getOutputStream();

            sendMessage(handler, RUNNING, null);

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

                    if (count <= 0)
                        break;

                    index[1] += count;
                    need_data[0] = false;
                }

                switch (next[0]) {
                    case SET_ORDER:		                    onSetOrder(need_data, order, next, value_i[0]);					break;
                    case NEED_DATA:		                    onNeedData(buffer, index, buffer_size, need_data, order, next); break;
                    case GET_INTEGER:	                    onGetInteger(buffer, index, order, next, value_i);				break;
                    case FIRST_RUN:	                        onFirstRun(order, next);				                        break;
                    case POWER_STATE:	                    onPowerState(order, next, value_i[0]);				            break;
                    case SHOW_BRIGHTNESS_DIALOG:            onShowBrightnessDialog(order, next, value_i[0]);				break;
                    case SHOW_LIGHT_COLOR_DIALOG:           onShowLightColorDialog(order, next, value_i[0]);                break;
                    case SHOW_SCREEN_OFF_TIME_OUT_DIALOG:   onShowScreenTimeOutDialog(order, next, value_i[0]);             break;
                    case SHOW_BATTERY_LEVEL_DIALOG:                onShowBatteryLevelDialog(order, next, value_i[0]);              break;
                }
            }

        } catch (IOException | SecurityException e) {

        }

        running = false;

        shutdown();

        sendMessage(handler, SHUTTING_DOWN, null);

        Log.d("KLGYN", String.format("Client thread %d has exited.", tid));
    }
}
