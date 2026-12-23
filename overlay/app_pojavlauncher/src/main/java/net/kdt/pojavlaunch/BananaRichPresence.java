package net.kdt.pojavlaunch;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * Discord Rich Presence integration point for Banana Client.
 *
 * Honest limit: Discord has no official mobile RPC SDK for third-party
 * Android apps. Desktop RPC works over a local IPC socket to the Discord
 * desktop client, which does not exist on Android. Real status updates
 * therefore need one of:
 *   1. A Discord application ID (discord.com/developers) + a gateway
 *      connection with the user's own token (self-bot style, against
 *      Discord ToS for automation - not shipped), or
 *   2. A companion desktop bridge that receives the status and sets RPC.
 * This stub stores the toggle + app ID and logs the intended presence
 * ("Playing Banana Client" / server name) so a bridge can be wired in
 * without changing the UI. See README-BANANA.md.
 */
public final class BananaRichPresence {
    private static final String TAG = "BananaRPC";

    private BananaRichPresence() {}

    public static void update(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(
                BananaCosmeticsActivity.PREFS, Context.MODE_PRIVATE);
        String appId = prefs.getString("discord_app_id", "");
        if (!enabled) {
            Log.i(TAG, "Rich Presence off");
            return;
        }
        String details = "Playing Banana Client";
        String state = "Puffer SMP • " + BananaCosmeticsActivity.PUFFER_SMP;
        Log.i(TAG, "Rich Presence requested appId=" + appId
                + " details=" + details + " state=" + state
                + " (bridge not connected - see README-BANANA.md)");
    }
}
