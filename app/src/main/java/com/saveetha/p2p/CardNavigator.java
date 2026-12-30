package com.saveetha.p2p;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public final class CardNavigator {
    public static final String EXTRA_CARD_JSON = "extra_card_json";

    private CardNavigator() {
    }

    public static void open(Context context, AppConfig.CardItem card) {
        if (card == null) return;

        switch (card.type) {
            case "webview":
                if (card.url.isEmpty()) {
                    Toast.makeText(context, "Missing URL for " + card.name, Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent webIntent = new Intent(context, WebViewActivity.class);
                webIntent.putExtra(EXTRA_CARD_JSON, card.rawJson);
                context.startActivity(webIntent);
                break;

            case "custom_tab":
                if (card.url.isEmpty()) {
                    Toast.makeText(context, "Missing URL for " + card.name, Toast.LENGTH_SHORT).show();
                    return;
                }
                CustomTabsHelper.openUrl(context, card.url);
                break;

            case "submenu":
                Intent menuIntent = new Intent(context, SubMenuActivity.class);
                menuIntent.putExtra(EXTRA_CARD_JSON, card.rawJson);
                context.startActivity(menuIntent);
                break;

            case "activity":
                launchBuiltInActivity(context, card.target);
                break;

            case "dial":
                if (!card.phone.isEmpty()) {
                    context.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + card.phone)));
                }
                break;

            case "external_url":
                if (!card.url.isEmpty()) {
                    context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(card.url)));
                }
                break;

            case "coming_soon":
                Intent soonIntent = new Intent(context, ComingSoonActivity.class);
                soonIntent.putExtra(EXTRA_CARD_JSON, card.rawJson);
                context.startActivity(soonIntent);
                break;

            default:
                Toast.makeText(context, "Unsupported card type: " + card.type, Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private static void launchBuiltInActivity(Context context, String target) {
        Class<?> destination;
        switch (target) {
            case "cgpa_calculator":
                destination = manualcalculation.class;
                break;
            case "notes":
                destination = webviewnotes.class;
                break;
            case "coding_profiles":
                destination = Coding.class;
                break;
            case "attendance":
                destination = AttendanceActivity.class;
                break;
            case "timetable":
                destination = TimetableActivity.class;
                break;
            case "reminders":
                destination = RemindersActivity.class;
                break;
            case "bus":
                destination = BusActivity.class;
                break;
            case "hostel":
                destination = HostelActivity.class;
                break;
            default:
                Toast.makeText(context, "Unknown screen: " + target, Toast.LENGTH_SHORT).show();
                return;
        }
        context.startActivity(new Intent(context, destination));
    }
}
