package balikbayan.box.bt_client;

import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Locale;

public class UploadFile implements Runnable {

    private final int CLUSTER_SIZE = 8192;

    private Thread thread;
    private String pathname, filename;
    private Client client;
    private long id;

    public UploadFile(Client client, long id, String pathname, String filename) {
        this.client = client;
        this.id = id;
        this.pathname = pathname;
        this.filename = filename;
    }

    public void stop() {
        thread.interrupt();
    }

    @Override
    public void run() {
        File file;
        FileInputStream fis;
        int count;
        long size, file_length;
        byte[] buffer = new byte[CLUSTER_SIZE];

        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

        thread =  Thread.currentThread();

        long tid = android.os.Process.myTid();
        Log.d("KLGYN", String.format(Locale.US, "THE UPLOAD THREAD %X HAS STARTED.", tid));

        try {

            file = new File(pathname, filename);
            fis = new FileInputStream(file);

            file_length = fis.getChannel().size();

            size = 2 * Integer.BYTES + Long.BYTES + filename.length() * Short.BYTES;

            client.send(Client.FORWARD);
            client.send(id);
            client.send(size);

            client.send(Client.PREDOWNLOAD_FILE);
            client.send(filename);
            client.send(file_length);

            while (true) {

                count = fis.read(buffer);

                if (count < 0 || thread.isInterrupted()) break;

                size = 2 * Integer.BYTES + count;

                client.send(Client.FORWARD);
                client.send(id);
                client.send(size);

                client.send(Client.DOWNLOAD_FILE);
                client.send(buffer, count);
            }

            fis.close();

        } catch (IOException ignore) {
        }

        Log.d("KLGYN", String.format(Locale.US, "THE UPLOAD THREAD %X HAS EXITED.", tid));
    }
}
