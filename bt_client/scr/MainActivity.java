
// Client-Server Network for Bluetooth
// Client Side
// Android 13 API 33

package balikbayan.box.bt_client;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.icu.text.SimpleDateFormat;
import android.icu.util.Calendar;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerView1, recyclerView2;
    private EditText editText1, editText2;
    private Handler handler;
    private Client client;
    private boolean access_granted, item_selected;
    private ProgressDialog dlg;
    private UploadFile uploadFile;

    private ArrayList<String> storage_path = new ArrayList<>();
    private ArrayList<String> storage_name = new ArrayList<>();

    // Reply sa requestPermissionStorage.
    StorageContract contract1 = new StorageContract();
    ActivityResultLauncher<Void> launcher1 = registerForActivityResult(contract1, new ActivityResultCallback<Boolean>() {
        @Override
        public void onActivityResult(Boolean o) {
            if(o)
                requestPermissionImageMedia();
            else
                access_granted = false;
        }
    });

    // Reply sa requestPermissionImageMedia.
    ActivityResultLauncher<String> launcher2 = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            requestPermissionAudioMedia();
        else
            access_granted = false;
    });

    // Reply sa requestPermissionAudioMedia.
    ActivityResultLauncher<String> launcher3 = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            requestPermissionVideoMedia();
        else
            access_granted = false;
    });

    // Reply sa requestPermissionVideoMedia.
    ActivityResultLauncher<String> launcher4 = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            requestPermissionBTConnect();
        else
            access_granted = false;
    });

    // Reply sa requestPermissionBTConnect.
    ActivityResultLauncher<String> launcher5 = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted)
            requestPermissionBTEnability();
        else
            access_granted = false;
    });

    // Reply sa requestPermissionBTEnability.
    BluetoothContract contract6 = new BluetoothContract();
    ActivityResultLauncher<Void> launcher6 = registerForActivityResult(contract6, new ActivityResultCallback<Boolean>() {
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
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("OFFLINE");
        setSupportActionBar(toolbar);

        editText1 = findViewById(R.id.editText1);
        editText1.setText("");
        editText1.setKeyListener(null);

        //  +------------------------------------------------------------------------+
        //  |                             Tree View                                  |
        //  +------------------------------------------------------------------------+

        TreeViewAdapter adapter1 = new TreeViewAdapter(this, new TreeViewAdapter.EventListener() {
            @Override
            public void onItemChanged(TreeViewItem item) {
                ArrayList<String> arrayList = new ArrayList<>();
                long id, size;
                int depth;
                byte[] buffer;

                depth = item.getDepth();
                id = item.getId();

                if (depth == 0) {

                    // Magrequest ng mga storage.
                    size = Integer.BYTES;

                    client.send(Client.FORWARD);
                    client.send(id);
                    client.send(size);

                    client.send(Client.REQUEST_DRIVE);

                } else {

                    // Magrequest ng mga directory.
                    getPathName(item, arrayList);
                    buffer = arrayListToByteArray(arrayList);

                    size = 2 * Integer.BYTES + buffer.length;

                    client.send(Client.FORWARD);
                    client.send(id);
                    client.send(size);

                    client.send(Client.REQUSET_DIRECTORY);
                    client.send(buffer, buffer.length);
                }
            }

            @Override
            public void onItemSelected(TreeViewItem item) {
                ListViewAdapter adapter;
                ArrayList<String> arrayList = new ArrayList<>();
                long id, size1;
                int n;
                byte[] buffer;
                String pathname;

                pathname = getPathName(item);
                editText1.setText(pathname);

                // Clear List RecyclerView.
                adapter = (ListViewAdapter) recyclerView2.getAdapter();
                adapter.unhighlight(recyclerView2);
                n = adapter.getItemCount();
                adapter.clear();
                adapter.notifyItemRangeRemoved(0, n);

                //  Ilagay sa editText1 ang client id at ArrayList pathname
                // Ito ay gagamitin sa menu onFileCopy.
                id = item.getId();
                getPathName(item, arrayList);

                editText1.setTag(R.id.client_id, id);
                editText1.setTag(R.id.pathname, arrayList);

                // Magrequest ng mga file.
                buffer = arrayListToByteArray(arrayList);

                size1 = 2 * Integer.BYTES + buffer.length;

                client.send(Client.FORWARD);
                client.send(id);
                client.send(size1);

                client.send(Client.REQUEST_FILE);
                client.send(buffer, buffer.length);
            }

            @Override
            public void onItemUnselected() {

            }
        });

        recyclerView1 = findViewById(R.id.recyclerTView);
        recyclerView1.setLayoutManager(new LinearLayoutManager(this));
        recyclerView1.setAdapter(adapter1);

        //  +------------------------------------------------------------------------+
        //  |                             List View                                  |
        //  +------------------------------------------------------------------------+

        ListViewAdapter adapter2 = new ListViewAdapter(this, new ListViewAdapter.EventListener() {
            @Override
            public void onItemSelected(ListViewItem item) {
                item_selected = true;
            }

            @Override
            public void onItemUnselected() {
                item_selected = false;
            }
        });

        recyclerView2 = findViewById(R.id.recyclerLView);
        recyclerView2.setLayoutManager(new LinearLayoutManager(this));
        recyclerView2.setAdapter(adapter2);

        //  +------------------------------------------------------------------------+
        //  |                          handler message                               |
        //  +------------------------------------------------------------------------+

        handler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(@NonNull Message msg) {

                switch (msg.what) {
                    case Client.CONNECTING:             onConnecting(msg);          break;
                    case Client.RUNNING:                onRunning(msg);             break;
                    case Client.SHUTTING_DOWN:          onShuttingDown(msg);        break;

                    case Client.ENUMERATE_DRIVE:        onEnumerateDrive(msg);          break;
                    case Client.ENUMERATE_DIRECTORY:    onEnumerateDirectory(msg);      break;
                    case Client.ENUMERATE_FILE:         onEnumerateFile(msg);           break;
                    case Client.ENUMERATE_FILE_CONTENT: onEnumerateFileContent(msg);    break;

                    case Client.POPULATE_WITH_DEVICE:   onPopulateWithDevice(msg);              break;
                    case Client.POPULATE_WITH_DRIVE:    onPopulateWithDrive(msg);               break;
                    case Client.POPULATE_WITH_FOLDER:   onPopulateWithFolder(msg);              break;
                    case Client.POPULATE_WITH_FILE:     onPopulateWithFile(msg);                break;
                    case Client.DEPOPULATE_BY_DEVICE:   onDepopulateByDevice(msg);              break;

                    case DownloadFile.DIALOG_SHOW:              onDialogShow(msg);              break;
                    case DownloadFile.DIALOG_CLOSE:             onDialogClose(msg);             break;
                    case DownloadFile.DIALOG_LABEL_CHANGED:     onDialogLabelChanged(msg);      break;
                    case DownloadFile.DIALOG_PROGRESS_UPDATE:   onDialogProgressUpdate(msg);    break;

                    case Client.UPLOAD_FILE_CANCEL: onUploadFileCancel(msg);                    break;

                    default:
                        super.handleMessage(msg);
                }
            }
        };

        //  +------------------------------------------------------------------------+
        //  |                       Progress Dialog                                  |
        //  +------------------------------------------------------------------------+

        dlg = new ProgressDialog(this, new ProgressDialog.OnEventListener() {
            @Override
            public void onCancel() {
                long id = (long )editText1.getTag(R.id.client_id);
                long size;

                client.cancelDownload();

                // Magrequest to cancel upload.
                size = Integer.BYTES;

                client.send(Client.FORWARD);
                client.send(id);
                client.send(size);

                client.send(Client.UPLOAD_FILE_CANCEL);
            }
        });

        //  +------------------------------------------------------------------------+
        //  |                            permission                                  |
        //  +------------------------------------------------------------------------+
        // access order:
        // 1. storage
        // 2. image media
        // 3. audio media
        // 4. video media
        // 5. other device
        // 6. bluetooth

        requestPermissionStorage();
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
        menu.findItem(R.id.mnuCopy).setEnabled(access_granted && running && item_selected);

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.mnuConnect)
            onClientConnect();
        else if (id == R.id.mnuDisconnect)
            onClientDisconnect();
        else if (id == R.id.mnuCopy)
            onFileCopy();
        else
            return super.onOptionsItemSelected(item);

        return true;
    }

    private void onClientConnect() {
        ConnectDialog dlg = new ConnectDialog(this, new ConnectDialog.OnClickListener() {
            @Override
            public void onClick(BluetoothDevice device) {
                client.connect(device);
                new Thread(client).start();
            }
        });

        dlg.show(getSupportFragmentManager(), "device dialog");
    }

    private void onClientDisconnect() {
        client.shutdown();
    }

    private void onFileCopy() {
        ListViewAdapter adapter;
        ArrayList<String> arrayList1;
        ArrayList<String> arrayList2 = new ArrayList<>();
        long id, size;
        byte[] buffer;
        String str;

        // Kunin ang client id at ArrayList pathname na nasa editText.
        // Gumamit ako ng bagong ArrayList kasi ang arraylist arraylist1 ay nakapoint sa editText1.
        id = (long )editText1.getTag(R.id.client_id);
        arrayList1 = (ArrayList<String>) editText1.getTag(R.id.pathname);
        arrayList2.addAll(arrayList1);

        // Idagdag sa ArrayList arrayList2 ang filename.
        adapter = (ListViewAdapter) recyclerView2.getAdapter();
        str = adapter.getItem().getString1();
        arrayList2.add(0, str);

        // Magrequest ng content ng file.
        buffer = arrayListToByteArray(arrayList2);

        size = 2 * Integer.BYTES + buffer.length;

        client.send(Client.FORWARD);
        client.send(id);
        client.send(size);

        client.send(Client.REQUSET_FILE_CONTENT);
        client.send(buffer, buffer.length);
    }

    private void requestPermissionStorage() {

        if(Environment.isExternalStorageManager())
            requestPermissionImageMedia();
        else
            launcher1.launch(null);
    }

    private void requestPermissionImageMedia() {

        if (checkSelfPermission(android.Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED)
            requestPermissionAudioMedia();
        else
            launcher2.launch(android.Manifest.permission.READ_MEDIA_IMAGES);
    }

    private void requestPermissionAudioMedia() {

        if (checkSelfPermission(android.Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED)
            requestPermissionVideoMedia();
        else
            launcher3.launch(android.Manifest.permission.READ_MEDIA_AUDIO);
    }

    private void requestPermissionVideoMedia() {

        if (checkSelfPermission(android.Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED)
            requestPermissionBTConnect();
        else
            launcher4.launch(android.Manifest.permission.READ_MEDIA_VIDEO);
    }

    private void requestPermissionBTConnect() {

        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED)
            requestPermissionBTEnability();
        else
            launcher5.launch(Manifest.permission.BLUETOOTH_CONNECT);
    }

    private void requestPermissionBTEnability() {
        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter adaptor = manager.getAdapter();

        if (adaptor != null && adaptor.isEnabled()) {
            initialize();
        } else {
            launcher6.launch(null);
        }
    }

    private void initialize() {
        access_granted = true;
        String name = Build.MANUFACTURER.toString().toUpperCase() + " " + Build.MODEL.toString();
        client = new Client(this, handler, name);
    }

    // compare string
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

    // compare object
    private int compareObject(ListViewItem item1, ListViewItem item2) {
        String str1, str2;

        str1 = item1.getString1();
        str2 = item2.getString1();

        return compareString(str1, str2);
    }

    //      ArrayList          byte[]
    //     -----------        -----------
    //      string 1           string1 length
    //      string 2           string1
    //      string 3           string2 length
    //                         string2
    //                         string3 length
    //                         string3
    //
    byte[] arrayListToByteArray(ArrayList<String> arrayList) {
        int total, count, len;
        ByteBuffer bb;

        total = 0;

        for (String str : arrayList)
            total += str.getBytes(StandardCharsets.UTF_16LE).length;

        count = arrayList.size();
        total += ((count + 1) * Short.BYTES);

        bb = ByteBuffer.allocate(total);
        bb.order(ByteOrder.LITTLE_ENDIAN);
        bb.putShort((short) count);

        for (String str1 : arrayList) {

            len = str1.length();

            bb.putShort((short)len);
            bb.put(str1.getBytes(StandardCharsets.UTF_16LE));
        }

        return bb.array();
    }

    // Ilagay sa array list ang mga folder name.
    // Ito ay kukunin mula child folder papuntang parent folder.
    //
    // Tree View
    // ------------------
    // Device
    //   Drive
    //     Directory 1
    //       Directory 2
    //         Directory 3  <--- dito magsisimula ang pagkuha
    //
    // kaya ang laman ng ArrayList ay
    //
    // Directory 3
    // Directory 2
    // Directory 1
    // Drive
    // Device

    private void getPathName(TreeViewItem item, ArrayList<String> arrayList) {
        TreeViewItem parent;

        parent = item;

        while (parent != null) {

            arrayList.add(parent.getString());
            parent = parent.getParent();
        }
    }

    // Gawing string ang pathname na nasa ArrayList.
    private String getPathName(ArrayList<String> storage_path, ArrayList<String> storage_name, ArrayList<String> arrayList) {
        StringBuilder sb;
        int i, m, n;
        String str, str1, str2, str3;

        // Kunin ang storage name na nasa ArrayList.
        // Ilagay ito sa variable str1.
        n = arrayList.size();
        str1 = arrayList.get(n-1);

        // Palitan ng pathname ang storage name na nakuha sa itaas.
        // Ilagay ito sa variable str3.
        m = storage_name.size();

        str3 = "";

        for (i=0; i<m; i++) {

            str2 = storage_name.get(i);

            if (str1.compareTo(str2) == 0) {
                str3 = storage_path.get(i);
                break;
            }
        }

        // Buuin ang pathname at ireturn ito.
        sb = new StringBuilder(str3);

        for (i=n-2; i>-1; --i) {
            str = arrayList.get(i);
            sb.append("/").append(str);
        }

        return sb.toString();
    }

    // Gawing string ang pathname na nasa ArrayList para display.
    private String getPathName(TreeViewItem item) {
        TreeViewItem parent;
        ArrayList<String> arrayList = new ArrayList<>();
        StringBuilder sb;
        int i, n;
        String str1, str2;

        // Ilagay sa array list ang mga folder name.
        // Ito ay kukunin mula child folder papuntang parent folder.
        parent = item;

        while (parent != null)  {
            arrayList.add(parent.getString());
            parent = parent.getParent();
        }

        // Buuin ang mga ito at ireturn.
        n = arrayList.size();
        str2 = arrayList.get(n-1);

        sb = new StringBuilder(str2);

        for (i=n-2; i>-1; --i) {
            str1 = arrayList.get(i);
            sb.append(" ► ").append(str1);
        }

        return sb.toString();
    }

    // Ilagay sa ArrayList storage_path at ArrayList storage_name ang pangalan at path ng mga storage.
    private void fillArrayWithStorage(ArrayList<String> storage_path, ArrayList<String> storage_name, Context context, long[] size) {
        File file;
        String[] str = new String[2];

        size[0] = 0L;

        storage_path.clear();
        storage_name.clear();

        // internal storage
        file = Environment.getExternalStorageDirectory();

        str[0] = file.toString();
        str[1] = "Internal Storage";

        size[0] += (str[1].getBytes(StandardCharsets.UTF_16LE).length + Integer.BYTES);

        storage_path.add(str[0]);
        storage_name.add(str[1]);

        // external storage
        Set<String> volumes = MediaStore.getExternalVolumeNames(context);
        int n = volumes.size();

        if (n > 1) {

            String[] array = new String[n];
            volumes.toArray(array);

            str[0] = "/storage/" + array[1].toUpperCase();
            str[1] = "External Storage";

            size[0] += (str[1].getBytes(StandardCharsets.UTF_16LE).length + Integer.BYTES);

            storage_path.add(str[0]);
            storage_name.add(str[1]);
        }

        size[0] += ((long) (storage_name.size() + 1) * Integer.BYTES);
    }

    // Ilagay sa ArrayList arrayList ang mga directory under directory pathname.
    private void fillArrayWithDirectory(ArrayList<String> arrayList, String pathname, long[] size) {
        File file;
        File[] files;
        int count;
        String str;

        file = new File(pathname);
        files = file.listFiles();

        // error checking
        if(files == null) return;

        // Ilagay sa ArrayList ang mga directory.
        size[0] = 0L;

        for (File file1 : files)
            if (file1.isDirectory()) {
                str = file1.getName();
                arrayList.add(str);
                size[0] += (str.getBytes(StandardCharsets.UTF_16LE).length + Integer.BYTES);
            }

        count = arrayList.size();
        size[0] += ((long) (count + 1) * Integer.BYTES);

        // Isort ang ArrayList.
        arrayList.sort(new Comparator<String>() {
            @Override
            public int compare(String s, String t1) {
                return compareString(s, t1);
            }
        });
    }

    // Ilagay sa ArrayList arrayList ang mga file under directory pathname.
    private void fillArrayWithFile(ArrayList<ListViewItem> arrayList, String pathname, long[] size) {
        File file;
        File[] files;
        Calendar c;
        SimpleDateFormat sdf;
        long date;
        int count;
        String str1, str2, str3;

        file = new File(pathname);
        files = file.listFiles();

        // error checking
        if(files == null) return;

        // Ilagay sa ArrayList ang mga file.
        c = Calendar.getInstance();

        size[0] = 0L;

        for (File file1 : files)
            if (!file1.isDirectory()) {

                str1 = file1.getName();

                c.setTimeInMillis(file1.lastModified());
                date = c.getTimeInMillis();
                sdf = new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US);
                str2 = sdf.format(date);

                str3 = String.format(Locale.US, "%,d", file1.length());

                size[0] += (str1.getBytes(StandardCharsets.UTF_16LE).length + Integer.BYTES);
                size[0] += (str2.getBytes(StandardCharsets.UTF_16LE).length + Integer.BYTES);
                size[0] += (str3.getBytes(StandardCharsets.UTF_16LE).length + Integer.BYTES);

                arrayList.add(new ListViewItem(str1, str2, str3));
            }

        count = 3 * arrayList.size();
        size[0] += ((long) (count + 1) * Integer.BYTES);

        // Isort ang ArrayList.
        arrayList.sort(new Comparator<ListViewItem>() {
            @Override
            public int compare(ListViewItem s, ListViewItem t1) {
                return compareObject(s, t1);
            }
        });
    }

    // Ilagay sa Tree RecyclerView ang laman ng ArrayList under TreeViewItem item.
    private void populateTreeViewWithArray(RecyclerView recyclerView, TreeViewItem item, ArrayList<String> arrayList, int icon, long id) {
        TreeViewAdapter adapter;
        adapter = (TreeViewAdapter) recyclerView.getAdapter();
        adapter.expand(item, arrayList, icon, id);
    }

    // Ilagay sa List RecyclerView ang laman ng ArrayList.
    private void populateListViewWithArray(RecyclerView recyclerView, ArrayList<String> arrayList) {
        ListViewAdapter adapter;
        int n;
        String str1, str2, str3;

        adapter = (ListViewAdapter) recyclerView.getAdapter();

        n = 0;

        while (!arrayList.isEmpty()) {

            str1 = arrayList.remove(0);
            str2 = arrayList.remove(0);
            str3 = arrayList.remove(0);

            adapter.add(new ListViewItem(str1, str2, str3));

            ++n;
        }

        adapter.notifyItemRangeInserted(0, n);
    }

    private void onConnecting(Message msg) {
        toolbar.setTitle("CONNECTING ...");
    }

    private void onRunning(Message msg) {
        toolbar.setTitle("ONLINE");
    }

    private void onShuttingDown(Message msg) {
        TreeViewAdapter adapter1;
        ListViewAdapter adapter2;
        int n;

        toolbar.setTitle("OFFLINE");

        editText1.setText("");

        adapter1 = (TreeViewAdapter) recyclerView1.getAdapter();
        n = adapter1.getItemCount();
        adapter1.clear();
        adapter1.notifyItemRangeRemoved(0, n);

        adapter2 = (ListViewAdapter) recyclerView2.getAdapter();
        n = adapter2.getItemCount();
        adapter2.clear();
        adapter2.notifyItemRangeRemoved(0, n);
    }

    // Ito ang response sa request ng storage.
    private void onEnumerateDrive(Message msg) {
        long id = (long) msg.obj;
        long[] size = new long[1];

        fillArrayWithStorage(storage_path, storage_name, this, size);

        if (storage_name.isEmpty()) return;

        client.send(Client.FORWARD);
        client.send(id);
        client.send(size[0]);

        for (String str : storage_name) {

            client.send(Client.STRINGS);
            client.send(str);
        }

        client.send(Client.DRIVE);
    }

    // Ito ang response sa request ng directory.
    private void onEnumerateDirectory(Message msg) {
        Bundle bundle = (Bundle) msg.obj;
        long id = bundle.getLong("ID");
        ArrayList<String> arrayList1 = bundle.getStringArrayList("PATHNAME");
        ArrayList<String> arrayList2 = new ArrayList<>();
        String pathname, str;
        long[] size = new long[1];

        // Kunin ang pathname mula sa ArrayList arrayList1.
        arrayList1.remove(arrayList1.size() - 1);
        pathname = getPathName(storage_path, storage_name, arrayList1);

        // Ilagay sa ArrayList arrayList2 ang mga directory under directory pathname.
        fillArrayWithDirectory(arrayList2, pathname, size);

        if (arrayList2.isEmpty()) return;

        // Isend response sa requesting client.
        client.send(Client.FORWARD);
        client.send(id);
        client.send(size[0]);

        while (!arrayList2.isEmpty()) {

            str = arrayList2.remove(0);

            client.send(Client.STRINGS);
            client.send(str);
        }

        client.send(Client.FOLDER);
    }

    // Ito ang response sa request ng file.
    private void onEnumerateFile(Message msg) {
        Bundle bundle = (Bundle) msg.obj;
        long id = bundle.getLong("ID");
        ArrayList<String> arrayList1 = bundle.getStringArrayList("PATHNAME");
        ArrayList<ListViewItem> arrayList2 = new ArrayList<>();
        ListViewItem item;
        String pathname;
        long[] size = new long[1];

        // Kunin ang pathname mula sa ArrayList arrayList1.
        arrayList1.remove(arrayList1.size() - 1);
        pathname = getPathName(storage_path, storage_name, arrayList1);

        // Ilagay sa ArrayList arrayList2 ang mga file under directory pathname.
        fillArrayWithFile(arrayList2, pathname, size);

        if (arrayList2.isEmpty()) return;

        // Isend response sa requesting client.
        client.send(Client.FORWARD);
        client.send(id);
        client.send(size[0]);

        while (!arrayList2.isEmpty()) {

            item = arrayList2.remove(0);

            client.send(Client.STRINGS);
            client.send(item.getString1());

            client.send(Client.STRINGS);
            client.send(item.getString2());

            client.send(Client.STRINGS);
            client.send(item.getString3());

        }

        client.send(Client.FILE);
    }

    // Ito ang response sa request ng content ng file.
    private void onEnumerateFileContent(Message msg) {
        Bundle bundle = (Bundle) msg.obj;
        ArrayList<String> arrayList = bundle.getStringArrayList("FILENAME");
        long id = bundle.getLong("ID");
        String pathname, filename;

        // Kunin ang pathname at filename sa ArrayList arrayList.
        arrayList.remove(arrayList.size() - 1);
        filename = arrayList.remove(0);
        pathname = getPathName(storage_path, storage_name, arrayList);

        // Isend response sa requesting client.
       uploadFile = new UploadFile(client, id, pathname, filename);
       new Thread(uploadFile).start();
    }

    // lagyan ng mga pangalan ng device ang Tree RecyclerView
    private void onPopulateWithDevice(Message msg) {
        Bundle bundle = (Bundle) msg.obj;
        ArrayList<String> array1 = bundle.getStringArrayList("Array1");
        long[] array2 = bundle.getLongArray("Array2");

        TreeViewAdapter adapter = (TreeViewAdapter) recyclerView1.getAdapter();

        int pos = adapter.getItemCount();

        String str;
        int k, n;

        n = array1.size();
        k = 0;

        while (!array1.isEmpty()) {

            str = array1.remove(0);

            adapter.add(new TreeViewItem(null, str, R.drawable.baseline_computer_24, 0, 0, array2[k++]));
        }

        adapter.notifyItemRangeInserted(pos, n);
    }

    // lagyan ng mga pangalan ng storage ang Tree RecyclerView
    private void onPopulateWithDrive(Message msg) {
        ArrayList<String> arrayList = (ArrayList<String>) msg.obj;

        TreeViewAdapter adapter = (TreeViewAdapter) recyclerView1.getAdapter();
        TreeViewItem item = adapter.getItemClicked();
        long id = item.getId();

        populateTreeViewWithArray(recyclerView1, item, arrayList, R.drawable.outline_hard_drive_24, id);
    }

    // lagyan ng mga pangalan ng directory ang Tree RecyclerView
    private void onPopulateWithFolder(Message msg) {
        ArrayList<String> arrayList = (ArrayList<String>) msg.obj;

        TreeViewAdapter adapter = (TreeViewAdapter) recyclerView1.getAdapter();
        TreeViewItem item = adapter.getItemClicked();
        long id = item.getId();

        populateTreeViewWithArray(recyclerView1, item, arrayList, R.drawable.outline_folder_24, id);
    }

    // lagyan ng mga pangalan ng file ang List RecyclerView
    private void onPopulateWithFile(Message msg) {
        ArrayList<String> arrayList = (ArrayList<String>) msg.obj;
        populateListViewWithArray(recyclerView2, arrayList);
    }

    // alisin ang pangalan ng device sa Tree RecyclerView
    private void onDepopulateByDevice(Message msg) {
        long id = (long) msg.obj;
        TreeViewItem item;
        int i, n;

        TreeViewAdapter adapter1 = (TreeViewAdapter) recyclerView1.getAdapter();

        // Hanapin ang device na ireremove sa Tree RecyclerView.
        item = null;

        n = adapter1.getItemCount();

        for (i=0; i < n; i++) {

            item = adapter1.getItem(i);

            if (item.getDepth() != 0) continue;

            if (item.getId() == id) break;
        }

        // Icollapse kung di nakacollapse.
        if (item.isExpanded())
            adapter1.collapse(item);

        // Tapos iremove ang device.
        i = adapter1.getPosition(item);
        adapter1.remove(i);
        adapter1.notifyItemRemoved(i);

        // Clear List RecyclerView.
        try {
            ListViewAdapter adapter2;
            String str1, str2, str;

            str1 = item.getString();
            str = editText1.getText().toString();
            i = str.indexOf(" ► ");
            str2 = str.substring(0, i);

            if (str1.compareTo(str2) == 0) {

                editText1.setText("");

                adapter2 = (ListViewAdapter) recyclerView2.getAdapter();
                adapter2.unhighlight(recyclerView2);
                n = adapter2.getItemCount();
                adapter2.clear();
                adapter2.notifyItemRangeRemoved(0, n);

            }

        } catch (IndexOutOfBoundsException ignore) {
        }

    }

    private void onDialogShow(Message msg) {
        String str = (String) msg.obj;
        dlg.setInitText(str);
        dlg.show(getSupportFragmentManager(), "progress dialog");
    }

    private void onDialogClose(Message msg) {
            dlg.dismiss();
    }

    private void onDialogLabelChanged(Message msg) {
        String str = (String) msg.obj;
        dlg.setText(str);
    }

    private void onDialogProgressUpdate(Message msg) {
        int percent = (int) msg.obj;
        dlg.setProgress(percent);
    }

    private void onUploadFileCancel(Message msg) {
        uploadFile.stop();
    }

}