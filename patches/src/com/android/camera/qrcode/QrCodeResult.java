package com.android.camera.qrcode;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.net.wifi.WifiNetworkSuggestion;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.Locale;

/** Opens a QR code decoded by the camera without Xiaomi's Scanner app. */
public final class QrCodeResult {
    private QrCodeResult() {}

    public static void open(Activity activity, String text) {
        if (activity == null || text == null || text.isEmpty()) {
            return;
        }
        if (text.regionMatches(true, 0, "WIFI:", 0, 5)) {
            // Never fall through failed/unsupported WIFI: payloads to ACTION_SEND,
            // which would expose raw Wi-Fi passwords in the share sheet.
            addWifiNetwork(activity, text);
            return;
        }

        // Only launch ACTION_VIEW for explicitly allowlisted safe URI schemes.
        Uri uri = Uri.parse(text).normalizeScheme();
        if (isAllowedScheme(uri.getScheme())) {
            Intent view = new Intent(Intent.ACTION_VIEW, uri)
                    .addCategory(Intent.CATEGORY_BROWSABLE);
            try {
                activity.startActivity(view);
                return;
            } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException e) {
                // Fall through to the share sheet
            }
        }

        // Plain text, vCard, non-allowlisted schemes, ...
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text);
        try {
            activity.startActivity(Intent.createChooser(send, null));
        } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException e) {
            // Ignore unhandleable share intents instead of crashing the camera
        }
    }

    private static boolean isAllowedScheme(String scheme) {
        if (scheme == null) {
            return false;
        }
        switch (scheme.toLowerCase(Locale.ROOT)) {
            case "http":
            case "https":
            case "mailto":
            case "tel":
            case "sms":
            case "smsto":
            case "geo":
                return true;
            default:
                return false;
        }
    }

    /**
     * Offers to save a network from a WIFI:T:WPA;S:ssid;P:password;H:false;; code
     * through the system "Save network" dialog. Returns false if the code is not
     * one that dialog can take (WEP, enterprise, malformed).
     */
    private static boolean addWifiNetwork(Activity activity, String text) {
        String type = "";
        String ssid = null;
        String password = null;
        boolean hidden = false;

        int i = 5;
        int length = text.length();
        while (i < length) {
            if (text.charAt(i) == ';') {
                i++;
                continue;
            }
            int colon = text.indexOf(':', i);
            if (colon < 0) {
                break;
            }
            String key = text.substring(i, colon);
            StringBuilder value = new StringBuilder();
            i = colon + 1;
            while (i < length) {
                char c = text.charAt(i++);
                if (c == '\\' && i < length) {
                    value.append(text.charAt(i++));
                } else if (c == ';') {
                    break;
                } else {
                    value.append(c);
                }
            }
            String v = value.toString();
            switch (key) {
                case "T":
                    type = v;
                    break;
                case "S":
                    ssid = unquote(v);
                    break;
                case "P":
                    password = unquote(v);
                    break;
                case "H":
                    hidden = "true".equalsIgnoreCase(v);
                    break;
                case "E":
                case "I":
                case "A":
                case "PH2":
                    // EAP / Enterprise Wi-Fi fields are not supported here
                    return false;
                default:
                    // Ignore unknown optional fields (e.g. R: transition-disable flag)
                    break;
            }
        }
        if (ssid == null || ssid.isEmpty()) {
            return false;
        }

        boolean noPassword = password == null || password.isEmpty();
        ArrayList<WifiNetworkSuggestion> networks = new ArrayList<>();
        try {
            WifiNetworkSuggestion.Builder builder = new WifiNetworkSuggestion.Builder()
                    .setSsid(ssid)
                    .setIsHiddenSsid(hidden);
            if ("nopass".equalsIgnoreCase(type) || (type.isEmpty() && noPassword)) {
                // Open network
            } else if (noPassword) {
                return false;
            } else if ("SAE".equalsIgnoreCase(type) || "WPA3".equalsIgnoreCase(type)) {
                builder.setWpa3Passphrase(password);
            } else if ("WPA".equalsIgnoreCase(type) || "WPA2".equalsIgnoreCase(type)
                    || type.isEmpty()) {
                builder.setWpa2Passphrase(password);
            } else {
                // WEP or unknown security type is not supported by network suggestions
                return false;
            }
            networks.add(builder.build());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return false;
        }

        Intent add = new Intent(Settings.ACTION_WIFI_ADD_NETWORKS)
                .putParcelableArrayListExtra(Settings.EXTRA_WIFI_NETWORK_LIST, networks);
        try {
            activity.startActivity(add);
            return true;
        } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    private static String unquote(String value) {
        int n = value.length();
        if (n >= 2 && value.charAt(0) == '"' && value.charAt(n - 1) == '"') {
            return value.substring(1, n - 1);
        }
        return value;
    }
}
