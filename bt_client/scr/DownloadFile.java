package balikbayan.box.bt_client;

import android.content.Context;
import android.icu.util.Calendar;
import android.os.Handler;
import android.os.Message;
import android.provider.MediaStore;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Set;

public class DownloadFile {

    public static final int DIALOG_SHOW = 9901;
    public static final int DIALOG_CLOSE = 9902;
    public static final int DIALOG_LABEL_CHANGED = 9903;
    public static final int DIALOG_PROGRESS_UPDATE = 9904;

    private long file_size, count;
    private String temporaryPathname1, downloadPathname, filename, temporaryPathname2;
    private int number, p1;
    private Handler handler;
    private boolean cancel;

    public DownloadFile(Context context, Handler handler) {
        this.handler = handler;
        temporaryPathname1 = getSDPathname(context) + "/Imbakan/Temporary";
        downloadPathname = getSDPathname(context) + "/Imbakan/Download";
    }

    private String getSDPathname(Context context) {
        Set<String> volumes;
        String[] array;
        String str = null;
        int n;

        volumes = MediaStore.getExternalVolumeNames(context);
        n = volumes.size();

        if (n > 1) {

            array = new String[n];
            volumes.toArray(array);

            str = "/storage/" + array[1].toUpperCase();
        }

        return str;
    }

    private String getUniqueName() {
        Calendar c;
        int YYYY, MM, DD, hh, mm, ss;
        String str;

        c = Calendar.getInstance();
        YYYY = c.get(Calendar.YEAR);
        MM = c.get(Calendar.MONTH) + 1;
        DD  = c.get(Calendar.DAY_OF_MONTH);
        hh  = c.get(Calendar.HOUR_OF_DAY);
        mm  = c.get(Calendar.MINUTE);
        ss  = c.get(Calendar.SECOND);

        str = String.format(Locale.US, "%d%02d%02d%02d%02d%02d",YYYY,MM,DD,hh,mm,ss);

        return str;
    }

    private String getSameExtension(String filename) {
        Calendar c;
        int YYYY, MM, DD, hh, mm, ss;
        String str;
        String extension;
        int index;

        index = filename.indexOf('.');
        extension = filename.substring(index);

        c = Calendar.getInstance();
        YYYY = c.get(Calendar.YEAR);
        MM = c.get(Calendar.MONTH) + 1;
        DD  = c.get(Calendar.DAY_OF_MONTH);
        hh  = c.get(Calendar.HOUR_OF_DAY);
        mm  = c.get(Calendar.MINUTE);
        ss  = c.get(Calendar.SECOND);

        str = String.format(Locale.US, "%d%02d%02d%02d%02d%02d%s",YYYY,MM,DD,hh,mm,ss, extension);

        return str;
    }

    private void bufferToFile(String pathname, String filename, ByteBuffer bb) {
        File file;
        FileOutputStream fos;
        byte[] b;
        int size;

        size = bb.capacity();

        b = new byte[size];
        bb.position(0);
        bb.get(b, 0, size);

        try {

            file = new File(pathname, filename);
            fos = new FileOutputStream(file);
            fos.write(b, 0, size);
            fos.close();

        } catch (IOException e) {

        }
    }

    private byte[] fileToBuffer(String pathname, String filename, int[] size) {
        File file;
        FileInputStream fis;
        byte[] buffer = null;

        try {
            file = new File(pathname, filename);
            fis = new FileInputStream(file);
            size[0] = (int)fis.getChannel().size();
            buffer = new byte[size[0]];
            fis.read(buffer);
            fis.close();

        } catch (IOException e) {

        }

        return buffer;
    }

    public void cancel() {
        cancel = true;
    }

    private void sendMessage(Handler handler, int what, Object obj) {
        Message msg;

        msg = handler.obtainMessage(what, obj);
        msg.sendToTarget();
    }

    public void preExecute(String filename, long file_size) {
        File file;
        String pathname, str;

        this.filename = filename;
        this.file_size = file_size;

        str = "Downloading ...";
        sendMessage(handler, DIALOG_SHOW, str);

        number = 1;
        p1 = 0;
        count = 0;

        cancel = false;

        pathname = getUniqueName();

        file = new File(temporaryPathname1, pathname);

        if (file.mkdirs())
            temporaryPathname2 = temporaryPathname1 + "/" + pathname;
        else
            Log.d("KLGYN", "create directory failed");
    }

    public void progressUpdate(ByteBuffer bb) {

        if (cancel) return;;

        String filename;
        int p2, size;

        filename = String.format(Locale.US, "%08d.tmp", number);
        size = bb.capacity();

        bufferToFile(temporaryPathname2, filename, bb);

        count += size;
        p2 = (int)(100.0 * ((double) count / (double)file_size));

        if (p2 > p1) {

            sendMessage(handler, DIALOG_PROGRESS_UPDATE, p2);

            p1 = p2;
        }

        ++number;

        if (count == file_size) {
            postExecute();
        }
    }

    public void postExecute() {

        if (cancel) return;;

        File file;
        FileOutputStream fos;
        int i, p1, p2;
        String tmpFilename, target;
        byte[] buffer;
        int[] size = new int[1];
        String str;

        target = getSameExtension(filename); // FOR DEBUGING ONLY

        try {

            file = new File(downloadPathname, target);
            fos = new FileOutputStream(file);

            str = "Merging ...";
            sendMessage(handler, DIALOG_LABEL_CHANGED, str);

            p1 = 0;

            for (i = 1; i < number; i++) {

                tmpFilename = String.format(Locale.US, "%08d.tmp", i);
                buffer = fileToBuffer(temporaryPathname2, tmpFilename, size);

                fos.write(buffer, 0, size[0]);

                p2 = (int)(100.0 * ((double)i / (double)number));

                if (p2 > p1) {
                    sendMessage(handler, DIALOG_PROGRESS_UPDATE, p2);
                    p2 = p1;
                }
            }

            fos.close();
/*
            str = "Cleaning up ...";
            sendMessage(handler, DIALOG_LABEL, str);

            p1 = 0;

            for (i = 1; i < number; i++) {

                tmpFilename = String.format(Locale.US, "%08d.tmp", i);

                file = new File(temporaryPathname2, tmpFilename);
                file.delete();

                p2 = (int)(100.0 * ((double)i / (double)number));

                if (p2 > p1) {
                    sendMessage(handler, DIALOG_PROGRESS_UPDATE, p2);
                    p2 = p1;
                }
            }

            file = new File(temporaryPathname2);
            file.delete();
*/
        } catch (IOException e) {

        }

        sendMessage(handler, DIALOG_CLOSE, null);
    }
}
