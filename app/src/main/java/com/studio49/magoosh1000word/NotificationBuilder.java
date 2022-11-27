package com.studio49.magoosh1000word;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Vibrator;
import android.support.v4.app.NotificationCompat;


@SuppressLint("NewApi")
public class NotificationBuilder extends BroadcastReceiver {


	Context context;
	private Vibrator vib;

	@Override
    public void onReceive(Context context, Intent anIntent) {
		this.context = context;
		

		int NISInfoID = anIntent.getIntExtra("NISInfoID", -1);
		int sessionReminderID = anIntent.getIntExtra("SessionReminderID", 0);
		String SessDefName = anIntent.getStringExtra("SessDefName");
		boolean playSound = anIntent.getBooleanExtra("playSound", true);

		boolean isNIS = (sessionReminderID == 0)? true : false;

		/**Checking app isRunning **/

		try {

			createNotification(SessDefName, playSound, NISInfoID, sessionReminderID,context);

 
        } catch (Throwable t) {

        }
	}

	private NotificationManager notifManager2;
	public void createNotification(String aMessage, boolean playSound, int NISInfoID, int sessionReminderID, Context context) {

		String id = "com.ullla.custom_channel";
		String title = "Word";

		NotificationCompat.Builder builder;
		if (notifManager2 == null) {
			notifManager2 = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
		}
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

			AudioAttributes attributes = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build();

			int importance = NotificationManager.IMPORTANCE_HIGH;
			NotificationChannel mChannel = notifManager2.getNotificationChannel(id);
			if (mChannel == null) {
				mChannel = new NotificationChannel(id, title, importance);
				mChannel.enableVibration(true);
				mChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
				notifManager2.createNotificationChannel(mChannel);
			}
			builder = new NotificationCompat.Builder(context, id);

			builder.setContentTitle(aMessage)
					.setSmallIcon(R.mipmap.ic_launcher_round)
					.setContentText("Access Session")
					.setDefaults(Notification.DEFAULT_ALL)
					.setAutoCancel(true)
					.setTicker(aMessage);
		}
		else {
			builder = new NotificationCompat.Builder(context, id);

			builder.setContentTitle(aMessage)
					.setSmallIcon(R.mipmap.ic_launcher_round)
					.setContentText("Access Session")
					.setDefaults(Notification.DEFAULT_ALL)
					.setAutoCancel(true)
					.setTicker(aMessage)
					.setPriority(Notification.PRIORITY_HIGH);
		}

		if(playSound) {
			builder.setVibrate(new long[]{1000, 1000, 1000, 1000, 1000});
		}

        Intent resultIntent = new Intent(context, NavigationActivity.class);
        resultIntent.putExtra("fromPage", 1);
        resultIntent.putExtra("NISInfoID", NISInfoID);
        resultIntent.putExtra("SessionReminderID", sessionReminderID);
        resultIntent.setAction(Long.toString(System.currentTimeMillis()));

		TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
		stackBuilder.addParentStack(NavigationActivity.class);
		stackBuilder.addNextIntent(resultIntent);
		PendingIntent resultPendingIntent = stackBuilder.getPendingIntent( 0, PendingIntent.FLAG_ONE_SHOT );
		builder.setContentIntent(resultPendingIntent);

		Notification notification = builder.build();

		notifManager2.notify(NISInfoID, notification);
	}

}