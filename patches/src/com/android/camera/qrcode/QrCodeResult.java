package com.android.camera.qrcode;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.net.wifi.WifiNetworkSuggestion;
import android.provider.Settings;

import java.util.ArrayList;

/** Opens a QR code decoded by the camera without Xiaomi's Scanner app. */
public final class QrCodeResult {
    private QrCodeResult() {}

    public static void open(Activity activity, String text) {
        if (text.regionMatches(true, 0, "WIFI:", 0, 5) && addWifiNetwork(activity, text)) {
            return;
        }

        // Treat it like a link tapped in a browser: only apps that accept the
        // scheme as BROWSABLE (browser, dialer, mail, maps, ...) can take it.
        Uri uri = Uri.parse(text);
        if (uri.getScheme() != null) {
            Intent view = new Intent(Intent.ACTION_VIEW, uri)
                    .addCategory(Intent.CATEGORY_BROWSABLE);
            try {
                activity.startActivity(view);
                return;
            } catch (ActivityNotFoundException e) {
                // Fall through to the share sheet
            }
        }

        // Plain text, vCard, unsupported Wi-Fi codes, ...
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text);
        activity.startActivity(Intent.createChooser(send, null));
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
                default:
                    if (!key.isEmpty()) {
                        // EAP fields (E:, A:, I:, ...) are not supported here
                        return false;
                    }
            }
        }
        if (ssid == null || ssid.isEmpty()) {
            return false;
        }

        WifiNetworkSuggestion.Builder builder = new WifiNetworkSuggestion.Builder()
                .setSsid(ssid)
                .setIsHiddenSsid(hidden);
        boolean noPassword = password == null || password.isEmpty();
        if ("nopass".equalsIgnoreCase(type) || (type.isEmpty() && noPassword)) {
            // Open network
        } else if (noPassword) {
            return false;
        } else if ("SAE".equalsIgnoreCase(type)) {
            builder.setWpa3Passphrase(password);
        } else if ("WPA".equalsIgnoreCase(type) || "WPA2".equalsIgnoreCase(type)
                || type.isEmpty()) {
            builder.setWpa2Passphrase(password);
        } else {
            // WEP is not supported by network suggestions
            return false;
        }

        ArrayList<WifiNetworkSuggestion> networks = new ArrayList<>();
        try {
            networks.add(builder.build());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return false;
        }
        Intent add = new Intent(Settings.ACTION_WIFI_ADD_NETWORKS)
                .putParcelableArrayListExtra(Settings.EXTRA_WIFI_NETWORK_LIST, networks);
        try {
            activity.startActivity(add);
            return true;
        } catch (ActivityNotFoundException e) {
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
