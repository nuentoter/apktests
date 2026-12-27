package org.nuentoter.reedloop;

import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.*;
import java.lang.ref.WeakReference;

public final class RadioService extends Service {
    static WeakReference<Main> owner=new WeakReference<>(null);
    private static final String CHANNEL="reedloop.radio";
    private static final int ID=32;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private MediaSession session;
    private AudioManager audio;
    private AudioFocusRequest focus;
    private PowerManager.WakeLock wake;
    private boolean playing,stopping,registered;
    private int epoch;
    private final Runnable stalled=()->finishRadio();
    private final Runnable expire=()->finishRadio();
    private final BroadcastReceiver unplug=new BroadcastReceiver(){
        public void onReceive(Context context,Intent intent){
            if(AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction()))pause();
        }
    };
    private final Runnable pulse=new Runnable(){
        public void run(){
            Main screen=owner.get();
            if(screen==null||!screen.radio||screen.isDestroyed()){finishRadio();return;}
            if(!playing||stopping)return;
            // Hidden WebViews may coalesce JavaScript timers. Only one native tick can be pending.
            if(screen.hidden){
                int current=epoch;
                handler.postDelayed(stalled,15000);
                screen.page.evaluateJavascript("backgroundTick()",v->{
                    if(current!=epoch||stopping)return;
                    handler.removeCallbacks(stalled);
                    if(playing)handler.postDelayed(this,95);
                });
            }else handler.postDelayed(this,240);
        }
    };
    public IBinder onBind(Intent i){return null;}
    public void onCreate(){
        super.onCreate();
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Radio playback",NotificationManager.IMPORTANCE_LOW));
        wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Reedloop:Radio");
        wake.setReferenceCounted(false);
        audio=getSystemService(AudioManager.class);
        focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setOnAudioFocusChangeListener(change->{if(change<0)pause();},handler).build();
        session=new MediaSession(this,"Reedloop");
        session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"Infinite Radio")
            .putString(MediaMetadata.METADATA_KEY_ARTIST,"Reedloop Vibe").build());
        session.setCallback(new MediaSession.Callback(){
            public void onPlay(){play();}
            public void onPause(){pause();}
            public void onStop(){finishRadio();}
        },handler);
        session.setSessionActivity(openEditor());
        session.setActive(true);
        IntentFilter filter=new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(unplug,filter,Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(unplug,filter);
        registered=true;
    }
    private PendingIntent openEditor(){
        return PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
    }
    private PendingIntent command(String action){
        return PendingIntent.getService(this,0,new Intent(this,RadioService.class).setAction(action),PendingIntent.FLAG_IMMUTABLE);
    }
    private void publish(){
        session.setPlaybackState(new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_STOP)
            .setState(playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,PlaybackState.PLAYBACK_POSITION_UNKNOWN,playing?1f:0f).build());
        Notification n=new Notification.Builder(this,CHANNEL)
            .setContentTitle("Reedloop Vibe").setContentText(playing?"Infinite Radio":"Radio paused")
            .setSmallIcon(getResources().getIdentifier("radio","drawable",getPackageName()))
            .setContentIntent(openEditor()).setOngoing(playing).setOnlyAlertOnce(true).setShowWhen(false)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(playing?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,
                playing?"Pause":"Resume",command(playing?"pause":"play"))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel,"Stop",command("stop"))
            .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1)).build();
        startForeground(ID,n);
    }
    public int onStartCommand(Intent i,int flags,int id){
        if(stopping)return START_NOT_STICKY;
        String action=i==null?null:i.getAction();
        if(action==null)publish();
        if(owner.get()==null||"stop".equals(action))finishRadio();
        else if("pause".equals(action))pause();
        else play();
        return START_NOT_STICKY;
    }
    private void play(){
        Main screen=owner.get();
        if(screen==null||playing||stopping)return;
        if(audio.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){
            screen.toast("Audio is busy. Try Radio again.");
            finishRadio();return;
        }
        handler.removeCallbacks(expire);
        playing=true;wake.acquire();
        screen.page.evaluateJavascript("mediaPause(false)",null);
        publish();handler.post(pulse);
    }
    private void pause(){
        if(!playing||stopping)return;
        playing=false;epoch++;handler.removeCallbacks(pulse);handler.removeCallbacks(stalled);
        Main screen=owner.get();
        if(screen!=null)screen.page.evaluateJavascript("mediaPause(true)",null);
        if(wake.isHeld())wake.release();
        audio.abandonAudioFocusRequest(focus);
        publish();handler.postDelayed(expire,300000);
    }
    private void finishRadio(){
        if(stopping)return;
        stopping=true;
        Main screen=owner.get();
        if(screen!=null&&screen.radio){
            screen.radio=false;
            owner.clear();
            if(!screen.isDestroyed())screen.page.evaluateJavascript("halt()",null);
        }
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    public void onDestroy(){
        stopping=true;handler.removeCallbacksAndMessages(null);
        if(registered)unregisterReceiver(unplug);
        if(wake.isHeld())wake.release();
        audio.abandonAudioFocusRequest(focus);
        session.release();
        super.onDestroy();
    }
}
