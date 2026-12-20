package balikbayan.box.bt_server;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import java.io.IOException;
import java.util.UUID;

public class Server implements Runnable {

    private final String NAME = "Bluetooth Server";
    private final UUID MY_UUID = UUID.fromString("6cad9819-ef95-f147-ba5d-942269f5f5bc");

    public static final int RUNNING         = 1002;
    public static final int SHUTTING_DOWN   = 1003;
    public static final int CREATE_CLIENT   = 1004;

    private BluetoothServerSocket server_socket = null;
    private Handler handler;
    private Context context;
    private boolean running;

    public Server(Handler handler, Context context) {
        this.handler = handler;
        this.context = context;
        running = false;
    }

    public void shutdown() {
        try {
            server_socket.close();
        } catch (IOException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    private void sendMessage(Handler handler, int what, Object obj) {
        Message msg;

        msg = handler.obtainMessage(what, obj);
        msg.sendToTarget();
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void run() {
        BluetoothManager manager;
        BluetoothAdapter adapter;
        BluetoothSocket socket = null;

        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

        long tid = android.os.Process.myTid();
        Log.d("KLGYN", String.format("THE SERVER THREAD %X HAS STARTED.", tid));

        sendMessage(handler, RUNNING, null);

        try {

            manager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
            adapter = manager.getAdapter();
            server_socket = adapter.listenUsingRfcommWithServiceRecord(NAME, MY_UUID);

            running = true;

            while (true) {

                socket = server_socket.accept();

                if (socket != null)
                    sendMessage(handler, CREATE_CLIENT, socket);
            }

        } catch (IOException | SecurityException e) {
        }

        shutdown();

        running = false;

        sendMessage(handler, SHUTTING_DOWN, null);

        Log.d("KLGYN", String.format("THE SERVER THREAD %X HAS EXITED.", tid));
    }
}
