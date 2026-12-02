package de.sofacockpit.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;
import android.view.View;

/** One strong, finite confirmation for a click. No proximity tracking,
 * PCM output, repeated effects or fallback audio. Optional on every device. */
final class RemoteKeyFeedback {
    static final long DURATION_MS=45;
    static final int AMPLITUDE=230;
    private final Context context;

    RemoteKeyFeedback(Context context){this.context=context;}
    void confirm(View view){
        try{
            if(!view.isHapticFeedbackEnabled()||Settings.System.getInt(context.getContentResolver(),
                Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)return;
            Vibrator motor;
            if(Build.VERSION.SDK_INT>=31){
                VibratorManager manager=context.getSystemService(VibratorManager.class);
                motor=manager==null?null:manager.getDefaultVibrator();
            }else motor=context.getSystemService(Vibrator.class);
            if(motor==null||!motor.hasVibrator())return;
            VibrationEffect effect=VibrationEffect.createOneShot(DURATION_MS,
                motor.hasAmplitudeControl()?AMPLITUDE:VibrationEffect.DEFAULT_AMPLITUDE);
            if(Build.VERSION.SDK_INT>=33){
                motor.vibrate(effect,new android.os.VibrationAttributes.Builder()
                    .setUsage(android.os.VibrationAttributes.USAGE_TOUCH).build());
            }else{
                motor.vibrate(effect,new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build());
            }
        }catch(RuntimeException|LinkageError ignored){
            // Unsupported hardware or system policy must never break a click.
        }
    }
}
