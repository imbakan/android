package balikbayan.box.bt_client;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class Client implements Runnable {

    private final UUID MY_UUID = UUID.fromString("6cad9819-ef95-f147-ba5d-942269f5f5bc");

    private final int BUFFER_SIZE = 16384;

    public static final int CONNECTING      = 2002;
    public static final int RUNNING         = 2003;
    public static final int SHUTTING_DOWN   = 2004;

    private final int MOVE_DATA     = 3001;
    private final int SET_ORDER     = 3002;
    private final int GET_INTEGER   = 3003;
    private final int GET_LONG      = 3004;
    private final int GET_STRING    = 3005;
    private final int GET_CLIENT_ID = 3006;
    private final int GET_BUFFER = 3007;

    private final int BUFFER                = 4001;
    public static final int STRINGS         = 4002;
    private final int COLLECT_STRING        = 4003;
    private final int COLLECT_CLIENT        = 4004;

    private final int FIRST_RUN     = 5001;
    private final int JOIN          = 5003;
    private final int CLIENT_ID     = 5004;
    private final int LEAVE         = 5005;

    private final int CLIENT            = 6001;
    private final int DEVICE            = 6002;
    public static final int DRIVE       = 6003;
    public static final int FOLDER      = 6004;
    public static final int FILE        = 6005;

    public static final int FORWARD     = 7001;

    public static final int REQUEST_DRIVE = 8001;
    public static final int REQUSET_DIRECTORY = 8002;
    public static final int REQUEST_FILE = 8003;
    public static final int REQUSET_FILE_CONTENT = 8004;

    public static final int ENUMERATE_DRIVE     = 9001;
    public static final int ENUMERATE_DIRECTORY = 9002;
    public static final int ENUMERATE_FILE      = 9003;
    public static final int ENUMERATE_FILE_CONTENT = 9004;

    public static final int POPULATE_WITH_DEVICE    = 9006;
    public static final int POPULATE_WITH_DRIVE     = 9007;
    public static final int POPULATE_WITH_FOLDER    = 9008;
    public static final int POPULATE_WITH_FILE      = 9009;
    public static final int DEPOPULATE_BY_DEVICE    = 9010;

    public static final int PREDOWNLOAD_FILE    = 9021;
    public static final int DOWNLOAD_FILE       = 9022;

    public static final int UPLOAD_FILE_CANCEL  = 9024;

    private BluetoothSocket socket;
    private BluetoothDevice device;
    private OutputStream outputstream;
    private Handler handler;

    private String name;
    private boolean running;
    private DownloadFile downloadFile;

    public Client(Context context, Handler handler, String name) {
        this.handler = handler;
        this.name = name;
        running = false;

        downloadFile = new DownloadFile(context, handler);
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

    public void cancelDownload() {
        downloadFile.cancel();
    }

    public String getName() {
        return name;
    }

    public void send(int value) {
        ByteBuffer bb;
        byte[] b;

        try {
            bb = ByteBuffer.allocate(Integer.BYTES);
            bb.order(ByteOrder.LITTLE_ENDIAN);
            bb.putInt(value);
            b = bb.array();
            outputstream.write(b);
        } catch (IOException e){
            Log.d("KLGYN", e.toString());
        }
    }

    public void send(long value) {
        ByteBuffer bb;
        byte[] b;

        try {
            bb = ByteBuffer.allocate(Long.BYTES);
            bb.order(ByteOrder.LITTLE_ENDIAN);
            bb.putLong(value);
            b = bb.array();
            outputstream.write(b);
        } catch (IOException e){
            Log.d("KLGYN", e.toString());
        }
    }

    public void send(String str) {
        byte[] b;

        send(str.length());

        try {
            b = str.getBytes(StandardCharsets.UTF_16LE);
            outputstream.write(b);
        } catch (IOException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    public void send(byte[] b, int len) {

        if (len == 0) return;

        send(len);

        try {
            outputstream.write(b, 0, len);
        } catch (IOException e) {
            Log.d("KLGYN", e.toString());
        }
    }

    private void onSetOrder(boolean[] need_data, ArrayList<Integer> order, int[] next, int msg) {

        need_data[0] = false;

        switch (msg) {

            case STRINGS:
                order.add(GET_INTEGER);
                order.add(GET_STRING);
                order.add(COLLECT_STRING);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case CLIENT_ID:
                order.add(GET_LONG);
                order.add(GET_CLIENT_ID);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case REQUEST_DRIVE:
                order.add(ENUMERATE_DRIVE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case REQUSET_DIRECTORY:
                order.add(GET_INTEGER);
                order.add(GET_BUFFER);
                order.add(ENUMERATE_DIRECTORY);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case REQUEST_FILE:
                order.add(GET_INTEGER);
                order.add(GET_BUFFER);
                order.add(ENUMERATE_FILE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case REQUSET_FILE_CONTENT:
                order.add(GET_INTEGER);
                order.add(GET_BUFFER);
                order.add(ENUMERATE_FILE_CONTENT);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case CLIENT:
                order.add(GET_LONG);
                order.add(GET_INTEGER);
                order.add(GET_STRING);
                order.add(COLLECT_CLIENT);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case DEVICE:
                order.add(POPULATE_WITH_DEVICE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case DRIVE:
                order.add(POPULATE_WITH_DRIVE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case FOLDER:
                order.add(POPULATE_WITH_FOLDER);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case FILE:
                order.add(POPULATE_WITH_FILE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case LEAVE:
                order.add(GET_LONG);
                order.add(DEPOPULATE_BY_DEVICE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case PREDOWNLOAD_FILE:
                order.add(GET_INTEGER);
                order.add(GET_STRING);
                order.add(GET_LONG);
                order.add(PREDOWNLOAD_FILE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case DOWNLOAD_FILE:
                order.add(GET_INTEGER);
                order.add(GET_BUFFER);
                order.add(DOWNLOAD_FILE);
                order.add(GET_INTEGER);
                order.add(SET_ORDER);
                break;

            case UPLOAD_FILE_CANCEL:
                order.add(UPLOAD_FILE_CANCEL);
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

    private void onMoveData(byte[] buffer, int[] index, int[] buffer_size, boolean[] need_data, ArrayList<Integer> order, int[] next) {
        int n;

        n = index[1] - index[0];

        System.arraycopy(buffer, index[0], buffer, 0, n);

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
        req_size = Integer.BYTES;

        if (avail_size < req_size) {
            order.add(0, GET_INTEGER);
            next[0] = MOVE_DATA;
            return;
        }

        bb = ByteBuffer.wrap(buffer, index[0], req_size);
        bb.order(ByteOrder.LITTLE_ENDIAN);
        value[0] = bb.getInt();

        index[0] += req_size;
        next[0] = order.remove(0);
    }

    private void onGetLong(byte[] buffer, int[] index, ArrayList<Integer> order, int[] next, long[] value) {
        ByteBuffer bb;
        int avail_size, req_size;

        avail_size = index[1] - index[0];
        req_size = Long.BYTES;

        if (avail_size < req_size) {
            order.add(0, GET_LONG);
            next[0] = MOVE_DATA;
            return;
        }

        bb = ByteBuffer.wrap(buffer, index[0], req_size);
        bb.order(ByteOrder.LITTLE_ENDIAN);
        value[0] = bb.getLong();

        index[0] += req_size;
        next[0] = order.remove(0);
    }

    private void onGetString(byte[] buffer, int[] index, ArrayList<Integer> order, int[] next, int len, String[] str) {
        int avail_size, req_size;

        avail_size = index[1] - index[0];
        req_size = len * Short.BYTES;

        if (avail_size < req_size) {
            order.add(0, GET_STRING);
            next[0] = MOVE_DATA;
            return;
        }

        str[0] = new String(buffer, index[0], req_size, StandardCharsets.UTF_16LE);

        index[0] += req_size;
        next[0] = order.remove(0);
    }

    private void onGetClientId(ArrayList<Integer> order, int[] next, long value, long[] id) {
        id[0] = value;
        next[0] = order.remove(0);
    }

    private void onGetBuffer(byte[] buffer, int[] index, ArrayList<Integer> order, int[] next, int size, ByteBuffer[] value) {
        int avail_size, req_size;

        avail_size = index[1] - index[0];
        req_size = size;
        byte[] b;

        if (avail_size < req_size) {
            order.add(0, GET_BUFFER);
            next[0] = MOVE_DATA;
            return;
        }

        value[0] = ByteBuffer.allocate(size);
        value[0].order(ByteOrder.LITTLE_ENDIAN);
        value[0].put(buffer, index[0], size);

        index[0] += req_size;
        next[0] = order.remove(0);
    }

    private void onCollectString(ArrayList<Integer> order, int[] next, ArrayList<String> array, String str) {
        array.add(str);
        next[0] = order.remove(0);
    }

    private void onCollectClient(ArrayList<Integer> order, int[] next, ArrayList<String> array1, String str, ArrayList<Long> array2, long value) {

        array1.add(str);
        array2.add(value);

        next[0] = order.remove(0);
    }

    private void onEnumerateDrive(ArrayList<Integer> order, int[] next, long id) {
        sendMessage(handler, ENUMERATE_DRIVE, id);
        next[0] = order.remove(0);
    }

    private void onEnumerateDirectory(ArrayList<Integer> order, int[] next, ByteBuffer bb, long id) {
        ArrayList<String> arrayList = new ArrayList<>();
        short i, m, n;
        byte[] b;

        bb.position(0);
        n = bb.getShort();

        for (i=0; i<n; i++) {

            m = (short) (bb.getShort() * Short.BYTES);
            b = new byte[m];
            bb.get(b, 0, m);
            String str = new String(b, 0, m, StandardCharsets.UTF_16LE);

            arrayList.add(str);
        }

        Bundle bundle = new Bundle();
        bundle.putLong("ID", id);
        bundle.putStringArrayList("PATHNAME", arrayList);

        sendMessage(handler, ENUMERATE_DIRECTORY, bundle);

        next[0] = order.remove(0);
    }

    private void onEnumerateFile(ArrayList<Integer> order, int[] next, ByteBuffer bb, long id) {
        ArrayList<String> arrayList = new ArrayList<>();
        short i, m, n;
        byte[] b;

        bb.position(0);
        n = bb.getShort();

        for (i=0; i<n; i++) {

            m = (short) (bb.getShort() * Short.BYTES);
            b = new byte[m];
            bb.get(b, 0, m);
            String str = new String(b, 0, m, StandardCharsets.UTF_16LE);

            arrayList.add(str);
        }

        Bundle bundle = new Bundle();
        bundle.putLong("ID", id);
        bundle.putStringArrayList("PATHNAME", arrayList);

        sendMessage(handler, ENUMERATE_FILE, bundle);

        next[0] = order.remove(0);
    }

    private void onEnumerateFileContent(ArrayList<Integer> order, int[] next, ByteBuffer bb, long id) {
        ArrayList<String> arrayList = new ArrayList<>();
        short i, m, n;
        byte[] b;

        bb.position(0);
        n = bb.getShort();

        for (i=0; i<n; i++) {

            m = (short) (bb.getShort() * Short.BYTES);
            b = new byte[m];
            bb.get(b, 0, m);
            String str = new String(b, 0, m, StandardCharsets.UTF_16LE);

            arrayList.add(str);
        }

        Bundle bundle = new Bundle();
        bundle.putLong("ID", id);
        bundle.putStringArrayList("FILENAME", arrayList);

        sendMessage(handler, ENUMERATE_FILE_CONTENT, bundle);

        next[0] = order.remove(0);
    }

    private void onPopulateWithDevice(ArrayList<Integer> order, int[] next, ArrayList<String> array1, ArrayList<Long> array2) {

        Bundle bundle = new Bundle();

        bundle.putStringArrayList("Array1", array1);

        int k, n = array2.size();
        long[] value = new long[n];

        k = 0;

        while (!array2.isEmpty()) {
            value[k++] = array2.remove(0);
        }

        bundle.putLongArray("Array2", value);

        sendMessage(handler, POPULATE_WITH_DEVICE, bundle);

        next[0] = order.remove(0);
    }

    private void onPopulateWithDrive(ArrayList<Integer> order, int[] next, ArrayList<String> array) {

        sendMessage(handler, POPULATE_WITH_DRIVE, array);

        next[0] = order.remove(0);
    }

    private void onPopulateWithFolder(ArrayList<Integer> order, int[] next, ArrayList<String> array) {

        sendMessage(handler, POPULATE_WITH_FOLDER, array);

        next[0] = order.remove(0);
    }

    private void onPopulateWithFile(ArrayList<Integer> order, int[] next, ArrayList<String> array) {

        sendMessage(handler, POPULATE_WITH_FILE, array);

        next[0] = order.remove(0);
    }

    private void onDepopulateByDevice(ArrayList<Integer> order, int[] next, long value) {

        sendMessage(handler, DEPOPULATE_BY_DEVICE, value);

        next[0] = order.remove(0);
    }

    private void onPreDownloadFile(ArrayList<Integer> order, int[] next, long value, String str) {
        downloadFile.preExecute(str, value);
        next[0] = order.remove(0);
    }

    private void onDownloadFile(ArrayList<Integer> order, int[] next, ByteBuffer bb) {
        downloadFile.progressUpdate(bb);
        next[0] = order.remove(0);
    }

    private void onUploadFileCancel(ArrayList<Integer> order, int[] next) {
        sendMessage(handler, UPLOAD_FILE_CANCEL, null);
        next[0] = order.remove(0);
    }

    private void onFirstRun(ArrayList<Integer> order, int[] next) {
        send(JOIN);
        send(name);
        next[0] = order.remove(0);
    }

    private void sendMessage(Handler handler, int what, Object obj) {
        Message msg;

        msg = handler.obtainMessage(what, obj);
        msg.sendToTarget();
    }

    public boolean isRunning() {
        return running;
    }

    // A B = negative       B A = positive
    private int compareString(String str1, String str2) {

        int n1, n2;
        String s1, s2;

        n1 = str1.length();
        n2 = str2.length();

        if(n1 < n2) {
            s1 = str1;
            s2 = str2.substring(0, n1);
        } else {
            s1 = str1.substring(0, n2);
            s2 = str2;
        }

        return s1.compareToIgnoreCase(s2);
    }

    private String errorString(int cmd) {
        String str;

        switch (cmd) {
            case SET_ORDER:						str = "SET_ORDER";            break;
            case MOVE_DATA:						str = "NEED_DATA";            break;
            case GET_INTEGER:					str = "GET_INTEGER";          break;
            case GET_LONG:					    str = "GET_LONG";             break;
            case GET_STRING:					str = "GET_STRING";           break;
            case GET_BUFFER:					str = "GET_BUFFERS";          break;
            case COLLECT_STRING:		        str = "COLLECT_STRING";       break;
            case GET_CLIENT_ID:		            str = "GET_CLIENT_ID";        break;
            case COLLECT_CLIENT:		        str = "COLLECT_ATTRIBUTE";    break;

            case ENUMERATE_DRIVE:				str = "ENUMERATE_DRIVE";      break;
            case ENUMERATE_DIRECTORY:				str = "ENUMERATE_FOLDER";      break;
            case ENUMERATE_FILE:				str = "ENUMERATE_FILE";      break;

            case POPULATE_WITH_DEVICE:			str = "POPULATE_WITH_DEVICE"; break;
            case POPULATE_WITH_DRIVE:			str = "POPULATE_WITH_DRIVE";  break;
            case POPULATE_WITH_FOLDER:			str = "POPULATE_WITH_FOLDER";  break;
            case POPULATE_WITH_FILE:			str = "POPULATE_WITH_FILE";  break;
            case DEPOPULATE_BY_DEVICE:			str = "DEPOPULATE_BY_DEVICE";  break;

            case FIRST_RUN:				        str = "FIRST_RUN";            break;
            default:                            str = String.format(Locale.US, "*****%d*****", cmd);
        }

        return str;
    }

    @Override
    public void run() {
        InputStream inputstream;
        ArrayList<Integer> order = new ArrayList<>();
        ArrayList<Long> ids = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        ByteBuffer[] bb = new ByteBuffer[1];
        int[] buffer_size = new int[1];
        int[] index = new int[2];
        int[] next = new int[1];
        byte[] buffer = new byte[BUFFER_SIZE];
        boolean[] need_data = new boolean[1];
        int[] ivalue = new int[1];
        long[] lvalue = new long[1];
        long[] id = new long[1];
        String[] str = new String[1];
        int count;

        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

        long tid = android.os.Process.myTid();
        Log.d("KLGYN", String.format(Locale.US, "THE CLIENT THREAD %X HAS STARTED.", tid));

        sendMessage(handler, CONNECTING, null);

        buffer_size[0] = BUFFER_SIZE;
        count = 0;
        index[0] = index[1] = 0;
        need_data[0] = false;
        next[0] = FIRST_RUN;
        order.add(GET_INTEGER);
        order.add(SET_ORDER);

        try {

            socket = device.createRfcommSocketToServiceRecord(MY_UUID);
            socket.connect();

            inputstream = socket.getInputStream();
            outputstream = socket.getOutputStream();

            sendMessage(handler, RUNNING, null);

            running = true;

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

                    if (count <= 0) break;

                    index[1] += count;
                    need_data[0] = false;
                }

                //Log.d("KLGYN", errorString(next[0]));

                switch (next[0]) {
                    case SET_ORDER:						onSetOrder(need_data, order, next, ivalue[0]);					            break;
                    case MOVE_DATA:						onMoveData(buffer, index, buffer_size, need_data, order, next);             break;
                    case GET_INTEGER:					onGetInteger(buffer, index, order, next, ivalue);				            break;
                    case GET_LONG:					    onGetLong(buffer, index, order, next, lvalue);				                break;
                    case GET_STRING:					onGetString(buffer, index, order, next, ivalue[0], str);		            break;
                    case GET_CLIENT_ID:					onGetClientId(order, next, lvalue[0], id);		                            break;
                    case GET_BUFFER:					onGetBuffer(buffer, index, order, next, ivalue[0], bb);		                break;
                    case FIRST_RUN:						onFirstRun(order, next);		                                            break;
                    case COLLECT_STRING:				onCollectString(order, next, names, str[0]);                                break;
                    case COLLECT_CLIENT:				onCollectClient(order, next, names, str[0], ids, lvalue[0]);                break;

                    case ENUMERATE_DRIVE:			    onEnumerateDrive(order, next, id[0]);		                                break;
                    case ENUMERATE_DIRECTORY:			onEnumerateDirectory(order, next, bb[0], id[0]);		                    break;
                    case ENUMERATE_FILE:			    onEnumerateFile(order, next, bb[0], id[0]);		                            break;
                    case ENUMERATE_FILE_CONTENT:		onEnumerateFileContent(order, next, bb[0], id[0]);		                    break;

                    case POPULATE_WITH_DEVICE:			onPopulateWithDevice(order, next, names, ids);		                        break;
                    case POPULATE_WITH_DRIVE:			onPopulateWithDrive(order, next, names);		                            break;
                    case POPULATE_WITH_FOLDER:			onPopulateWithFolder(order, next, names);		                            break;
                    case POPULATE_WITH_FILE:			onPopulateWithFile(order, next, names);		                                break;
                    case DEPOPULATE_BY_DEVICE:			onDepopulateByDevice(order, next, lvalue[0]);		                        break;

                    case PREDOWNLOAD_FILE:              onPreDownloadFile(order, next, lvalue[0], str[0]);		                    break;
                    case DOWNLOAD_FILE:                 onDownloadFile(order, next, bb[0]);		                                    break;

                    case UPLOAD_FILE_CANCEL:            onUploadFileCancel(order, next);		                                    break;
                }
            }

        } catch (IOException | SecurityException ignore) {
        }

        shutdown();

        running = false;

        sendMessage(handler, SHUTTING_DOWN, this);

        Log.d("KLGYN", String.format(Locale.US, "THE CLIENT THREAD %X HAS EXITED.", tid));
    }

}
