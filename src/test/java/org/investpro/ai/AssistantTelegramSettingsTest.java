package org.investpro.ai;

import org.junit.jupiter.api.Test;
import java.util.Properties;
import java.util.prefs.Preferences;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AssistantTelegramSettingsTest {
    private static Preferences saved(String token, String chat, boolean enabled) {
        var prefs = mock(Preferences.class);
        when(prefs.get("telegramBotToken", "")).thenReturn(token);
        when(prefs.get("telegramChatId", "")).thenReturn(chat);
        when(prefs.getBoolean("telegramEnabled", true)).thenReturn(enabled);
        return prefs;
    }

    @Test void savedSettingsConfigureTheSharedAssistantAndOverrideFallbacks() {
        var settings = new Properties();
        settings.setProperty("TELEGRAM_CHAT_ID", "99");
        settings.setProperty("TELEGRAM_ALLOWED_USER_IDS", "123");
        var token = AssistantTelegramSettings.apply(settings, "old-token", saved(" saved-token ", " 123 ", true));
        try (var runtime = new AssistantRuntime(settings, token, "")) {
            assertEquals("saved-token", runtime.notifier().getBotToken());
            assertEquals("123", runtime.notifier().getPreferredChatId());
            assertTrue(runtime.notifier().isEnabled());
            assertEquals(java.util.Set.of("123"), runtime.notifier().getAllowedUsers());
        }
    }

    @Test void missingSavedCredentialsPreserveEnvironmentAndOnboardingConfiguration() {
        var settings = new Properties(); settings.setProperty("TELEGRAM_CHAT_ID", "99");
        assertEquals("environment-token", AssistantTelegramSettings.apply(settings, "environment-token", saved("", "", true)));
        assertEquals("99", settings.getProperty("TELEGRAM_CHAT_ID"));
        assertNull(settings.getProperty("telegram.chat_id"));
    }

    @Test void disabledSettingDoesNotStartTelegramEvenWithEnvironmentCredentials() {
        assertEquals("", AssistantTelegramSettings.apply(new Properties(), "environment-token", saved("saved-token", "123", false)));
    }

    @Test void canonicalPreferencesWinWithoutExpandingAuthorization() {
        var settings = new Properties();
        settings.setProperty("telegram.chat_id", "99");
        settings.setProperty("TELEGRAM_ALLOWED_USER_IDS", "123");
        settings.setProperty("TELEGRAM_ALLOWED_CHAT_IDS", "456");
        var prefs = saved(" canonical-token ", " 123 ", true);
        when(prefs.get("TELEGRAM_TOKEN", "")).thenReturn("legacy-token");
        when(prefs.get("TELEGRAM_CHAT_ID", "")).thenReturn("99");
        assertEquals("canonical-token", AssistantTelegramSettings.apply(settings, "env-token", prefs));
        assertEquals("123", settings.getProperty("telegram.chat_id"));
        assertEquals("123", settings.getProperty("TELEGRAM_CHAT_ID"));
        assertEquals("123", settings.getProperty("TELEGRAM_ALLOWED_USER_IDS"));
        assertEquals("456", settings.getProperty("TELEGRAM_ALLOWED_CHAT_IDS"));
    }

    @Test void legacyPreferencesRemainCompatibleAndAbsentTokenIsEmpty() {
        var settings = new Properties();
        var prefs = saved("", "", true);
        when(prefs.get("TELEGRAM_TOKEN", "")).thenReturn(" legacy-token ");
        when(prefs.get("TELEGRAM_CHAT_ID", "")).thenReturn(" 456 ");
        when(prefs.get("TELEGRAM_ALLOWED_CHAT_IDS", "")).thenReturn("456");
        assertEquals("legacy-token", AssistantTelegramSettings.apply(settings, null, prefs));
        assertEquals("456", settings.getProperty("TELEGRAM_CHAT_ID"));
        assertEquals("456", settings.getProperty("TELEGRAM_ALLOWED_CHAT_IDS"));
        assertEquals("", AssistantTelegramSettings.apply(new Properties(), null, saved("", "", true)));
    }

    @Test void historicalChatRestrictionsNeverExpandTheConfiguredAllowList() {
        var settings = new Properties();
        settings.setProperty("telegram.allowed_chat_ids", "123,456");
        var prefs = saved("", "", true);
        when(prefs.get("TELEGRAM_ALLOWED_CHAT_IDS", "")).thenReturn("456,789");
        AssistantTelegramSettings.apply(settings, "fallback", prefs);
        assertEquals("456", settings.getProperty("telegram.allowed_chat_ids"));
        assertEquals("456", settings.getProperty("TELEGRAM_ALLOWED_CHAT_IDS"));
        when(prefs.get("TELEGRAM_ALLOWED_CHAT_IDS", "")).thenReturn("789");
        AssistantTelegramSettings.apply(settings, "fallback", prefs);
        assertEquals("0", settings.getProperty("telegram.allowed_chat_ids"));
    }
}
