package org.investpro.ai;

import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.Properties;
import java.util.prefs.Preferences;

/** Reads the same saved Telegram settings as SettingsPanel without exposing credentials. */
final class AssistantTelegramSettings {
    private AssistantTelegramSettings() { }

    static String apply(Properties settings, String fallbackToken, @NonNull Preferences saved) {
        // Disabled is an explicit choice; do not restore environment or onboarding credentials.
        if (!saved.getBoolean("telegramEnabled", true)) return "";

        // SettingsPanel writes camelCase keys. Retain compatibility with previously
        // stored uppercase configuration but never dereference a missing preference.
        String token = firstNonBlank(saved.get("telegramBotToken", ""),
                saved.get("TELEGRAM_TOKEN", ""), fallbackToken);
        String chat = firstNonBlank(saved.get("telegramChatId", ""),
                saved.get("TELEGRAM_CHAT_ID", ""));
        if (!chat.isBlank()) {
            settings.setProperty("telegram.chat_id", chat);
            settings.setProperty("TELEGRAM_CHAT_ID", chat);
        }
        // A preferred chat is not an allow-list or verified destination. Preserve
        // explicit legacy restrictions without broadening the configured policy.
        String legacyAllowedChats = firstNonBlank(saved.get("TELEGRAM_ALLOWED_CHAT_IDS", ""));
        if (!legacyAllowedChats.isBlank()) {
            String configured = firstNonBlank(settings.getProperty("telegram.allowed_chat_ids"),
                    settings.getProperty("TELEGRAM_ALLOWED_CHAT_IDS"));
            Set<String> allowed = ids(legacyAllowedChats);
            if (!configured.isBlank()) allowed.retainAll(ids(configured));
            // Zero can never be a valid chat ID, even when the lists do not intersect.
            String restriction = allowed.isEmpty() ? "0" : String.join(",", allowed);
            settings.setProperty("telegram.allowed_chat_ids", restriction);
            settings.setProperty("TELEGRAM_ALLOWED_CHAT_IDS", restriction);
        }
        return token;
    }

    private static Set<String> ids(String values) {
        Set<String> result = new LinkedHashSet<>();
        Arrays.stream(values.split(",")).map(String::trim)
                .filter(value -> value.matches("-?\\d+") && !value.equals("0"))
                .forEach(result::add);
        return result;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            String normalized = Objects.toString(value, "").trim();
            if (!normalized.isBlank()) return normalized;
        }
        return "";
    }
}
