package cz.sumwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class SumWidgetProvider extends AppWidgetProvider {

    public static final String PREFS_NAME = "SumWidgetPrefs";
    public static final String PREF_SUM = "sum_value";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    public static void updateWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int sum = prefs.getInt(PREF_SUM, 0);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
        views.setTextViewText(R.id.widget_sum, String.valueOf(sum));

        // Klepnutí na widget otevře hlavní aktivitu
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_sum, pendingIntent);
        views.setOnClickPendingIntent(R.id.widget_label, pendingIntent);
        views.setOnClickPendingIntent(R.id.widget_hint, pendingIntent);

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        android.content.ComponentName component = new android.content.ComponentName(context, SumWidgetProvider.class);
        int[] widgetIds = manager.getAppWidgetIds(component);
        for (int id : widgetIds) {
            updateWidget(context, manager, id);
        }
    }
}
