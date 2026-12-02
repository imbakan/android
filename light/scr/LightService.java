package balikbayan.box.light;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;

import androidx.annotation.Nullable;

public class LightService extends Service {

    private IBinder binder;
    private Server server;
    private Messenger messenger;
    private boolean running;

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d("KLGYN", "Service::onCreate");

        running = false;
        binder = new LightBinder();
        server = new Server(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        Log.d("KLGYN", "Service::onDestroy");

        running = false;

        if (server.isClientRunning())
            server.shutdownClient();

        if (server.isServerRunning())
            server.shutdown();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        Log.d("KLGYN", "Service::onStartCommand");

        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);

        Notification notification = new Notification.Builder(this)
                .setContentTitle("Light")
                .setContentText("It is running in the background")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .build();

        startForeground(1, notification);

        // hanggang dito ang code para sa service
        // ang susunod dito ay ang ipaprocess ng service

        messenger = intent.getParcelableExtra("MESSENGER");
        running = true;

        server.setMessenger(messenger);

        if (!server.isServerRunning())
            new Thread(server).start();

        return START_NOT_STICKY;
    }

    public boolean isServiceRunning() {
        return running;
    }

    public void setServiceRunning(boolean running) {
        this.running = running;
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

    // gagamitin ng MainActivity ang service object para maaccess ang mga method nito
    public class LightBinder extends Binder {
        public LightService getService() {
            return LightService.this;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {

        Log.d("KLGYN", "Service::onBind");

        return binder;
    }
}
