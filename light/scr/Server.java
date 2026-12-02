package balikbayan.box.light;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Messenger;
import android.util.Log;

import java.io.IOException;
import java.util.UUID;

public class Server implements Runnable {

    private final String NAME = "Light";

    private final UUID MY_UUID = UUID.fromString("a410648a-27f8-6644-86a1-adb3f7f0910d");

    private BluetoothServerSocket server_socket = null;
    private Context context;
    private Client client;
    private boolean running;
    private Messenger messenger;

    public Server(Context context) {
        this.context = context;
        client = null;
        running = false;
    }

    public void shutdown() {
        try {
            server_socket.close();
        } catch (IOException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    public void setMessenger(Messenger messenger) {
        this.messenger = messenger;
    }

    public boolean isServerRunning() {
        return running;
    }

    public boolean isClientRunning() {
        if (client == null) return false;
        return client.isRunning();
    }

    public void shutdownClient() {
        client.shutdown();
    }

    @Override
    public void run() {
        BluetoothManager manager;
        BluetoothAdapter adapter;
        BluetoothSocket socket = null;

        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

        long tid = android.os.Process.myTid();
        Log.d("KLGYN", String.format("Server thread %d has started.", tid));

        try {

            manager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
            adapter = manager.getAdapter();

            server_socket = adapter.listenUsingRfcommWithServiceRecord(NAME, MY_UUID);

            running = true;

            while (true) {

                socket = server_socket.accept();

                if (socket != null) {

                    if (client != null)
                        if (client.isRunning())
                            client.shutdown();

                    client = new Client(context, socket, messenger);
                    new Thread(client).start();

                }
            }
        } catch (IOException | SecurityException ignore) {
            //Log.d("KLGYN", ignore.toString());
        }

        shutdown();

        running = false;

        Log.d("KLGYN", String.format("Server thread %d has exited.", tid));
    }
}
