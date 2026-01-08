package xyz.tolite.greatTPA.managers;

import xyz.tolite.greatTPA.database.DatabaseManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class HomeMailManager {

    public static class HomeMail {
        private final String title;
        private final List<String> lore;

        public HomeMail(String title, List<String> lore) {
            this.title = title;
            this.lore = new ArrayList<>(lore);
        }

        public String getTitle() {
            return title;
        }

        public List<String> getLore() {
            return new ArrayList<>(lore);
        }
    }

    private final DatabaseManager databaseManager;

    public HomeMailManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void addMail(UUID playerUUID, String title, List<String> lore) {
        List<String> extendedLore = new ArrayList<>(lore);
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        extendedLore.add("&7请求时间: &e" + time);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < extendedLore.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(extendedLore.get(i));
        }
        databaseManager.addHomeMail(playerUUID, title, sb.toString(), System.currentTimeMillis());
    }

    public List<HomeMail> getMails(UUID playerUUID) {
        List<String[]> raw = databaseManager.getHomeMails(playerUUID);
        List<HomeMail> result = new ArrayList<>();
        for (String[] row : raw) {
            String title = row[0];
            String content = row[1] != null ? row[1] : "";
            List<String> lore = content.isEmpty() ? new ArrayList<>() : Arrays.asList(content.split("\n"));
            result.add(new HomeMail(title, lore));
        }
        return result;
    }

    public void clearMails(UUID playerUUID) {
        databaseManager.clearHomeMails(playerUUID);
    }

    public void clearAllMails() {
        databaseManager.clearAllHomeMails();
    }
}
