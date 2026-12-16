package ma.voie.app;
import android.app.*;
import android.content.*;
import org.json.*;
import java.util.Calendar;
public class Reminders extends BroadcastReceiver {
  static JSONArray load(Context c) {
    try { return new JSONArray(c.getSharedPreferences("r", 0).getString("j", "[]")); }
    catch (JSONException e) { return new JSONArray(); }
  }
  static PendingIntent pi(Context c, int id) {
    return PendingIntent.getBroadcast(c, id, new Intent(c, Reminders.class).putExtra("id", id),
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }
  static void save(Context c, String json) {
    AlarmManager am = c.getSystemService(AlarmManager.class);
    JSONArray old = load(c);
    for (int i = 0; i < old.length(); i++) am.cancel(pi(c, old.optJSONObject(i).optInt("id")));
    c.getSharedPreferences("r", 0).edit().putString("j", json).commit();
    JSONArray a = load(c);
    for (int i = 0; i < a.length(); i++) schedule(c, a.optJSONObject(i));
  }
  static void schedule(Context c, JSONObject o) {
    if (!o.optBoolean("on")) return;
    String[] t = o.optString("t").split(":");
    if (t.length < 2) return;
    for (int d = 0; d < 63; d++) {
      Calendar k = Calendar.getInstance();
      k.add(Calendar.DATE, d);
      k.set(Calendar.HOUR_OF_DAY, Integer.parseInt(t[0]));
      k.set(Calendar.MINUTE, Integer.parseInt(t[1]));
      k.set(Calendar.SECOND, 0);
      int dom = o.optInt("dom");
      boolean match = dom > 0 ? k.get(Calendar.DAY_OF_MONTH) == dom
        : o.optString("days").contains("" + k.get(Calendar.DAY_OF_WEEK));
      if (match && k.getTimeInMillis() > System.currentTimeMillis() + 1000) {
        c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, k.getTimeInMillis(), pi(c, o.optInt("id")));
        return;
      }
    }
  }
  @Override public void onReceive(Context c, Intent in) {
    JSONArray a = load(c);
    for (int i = 0; i < a.length(); i++) {
      JSONObject o = a.optJSONObject(i);
      if (in.getAction() != null) { schedule(c, o); continue; }
      if (o.optInt("id") != in.getIntExtra("id", -1)) continue;
      NotificationManager nm = c.getSystemService(NotificationManager.class);
      nm.createNotificationChannel(new NotificationChannel("v", "Reminders", NotificationManager.IMPORTANCE_HIGH));
      PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
      nm.notify(o.optInt("id"), new Notification.Builder(c, "v").setSmallIcon(R.drawable.small)
        .setContentTitle(o.optString("n")).setContentText(o.optString("m")).setContentIntent(open).setAutoCancel(true).build());
      schedule(c, o);
    }
  }
}
