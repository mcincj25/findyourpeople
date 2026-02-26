package com.findyourpeople.io;

import com.findyourpeople.model.Account;
import com.findyourpeople.model.PaymentInfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//Saves and loads Account data to ~/.findyourpeople/accounts.txt

public class AccountRepository {
    private static final String FILE_NAME = "accounts.txt";
    private static final String DIR_NAME = ".findyourpeople";

    private static Path getDataPath() {
        String home = System.getProperty("user.home");
        Path dir = Path.of(home, DIR_NAME);
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        return dir.resolve(FILE_NAME);
    }

    public void save(List<Account> accounts) {
        if (accounts == null || accounts.isEmpty()) return;
        Path path = getDataPath();
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(path))) {
            for (Account a : accounts) {
                out.println("id:" + escape(a.getId()));
                out.println("name:" + escape(a.getName()));
                out.println("email:" + escape(a.getEmail()));
                out.println("password:" + escape(a.getPassword()));
                out.println("university:" + escape(a.getUniversity()));
                out.println("lastMatch:" + (a.getLastMatchDate() != null ? a.getLastMatchDate().toString() : ""));
                out.println("payLast4:" + escape(a.getPaymentInfo() != null ? a.getPaymentInfo().getCardLast4() : ""));
                out.println("payExpiry:" + escape(a.getPaymentInfo() != null ? a.getPaymentInfo().getExpiryMonth() + "/" + a.getPaymentInfo().getExpiryYear() : ""));
                out.println("paySaved:" + (a.getPaymentInfo() != null && a.getPaymentInfo().isSaved()));
                out.println("--");
            }
        } catch (IOException e) {
            System.err.println("Could not save accounts: " + e.getMessage());
        }
    }

    public List<Account> load() {
        Path path = getDataPath();
        if (!Files.exists(path)) return new ArrayList<>();
        List<Account> result = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(path)) {
            String id = null, name = null, email = null, password = null, university = "";
            LocalDate lastMatch = null;
            String payLast4 = "", payExpiry = "";
            boolean paySaved = false;
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("--")) {
                    if (id != null && email != null) {
                        PaymentInfo pi = paySaved ? parsePaymentInfo(payLast4, payExpiry) : PaymentInfo.empty();
                        result.add(new Account(id, name, email, password, university, lastMatch, pi));
                    }
                    id = null; name = null; email = null; password = null; university = "";
                    lastMatch = null; payLast4 = ""; payExpiry = ""; paySaved = false;
                    continue;
                }
                if (line.startsWith("id:")) id = unescape(line.substring(3));
                else if (line.startsWith("name:")) name = unescape(line.substring(5));
                else if (line.startsWith("email:")) email = unescape(line.substring(6));
                else if (line.startsWith("password:")) password = unescape(line.substring(9));
                else if (line.startsWith("university:")) university = unescape(line.substring(11));
                else if (line.startsWith("lastMatch:")) {
                    String s = line.substring(10).trim();
                    if (!s.isEmpty()) try { lastMatch = LocalDate.parse(s); } catch (Exception ignored) {}
                }
                else if (line.startsWith("payLast4:")) payLast4 = unescape(line.substring(9));
                else if (line.startsWith("payExpiry:")) payExpiry = unescape(line.substring(10));
                else if (line.startsWith("paySaved:")) paySaved = Boolean.parseBoolean(line.substring(9).trim());
            }
            if (id != null && email != null) {
                PaymentInfo pi = paySaved ? parsePaymentInfo(payLast4, payExpiry) : PaymentInfo.empty();
                result.add(new Account(id, name, email, password, university, lastMatch, pi));
            }
        } catch (IOException e) {
            System.err.println("Could not load accounts: " + e.getMessage());
        }
        return result;
    }

    private static PaymentInfo parsePaymentInfo(String last4, String expiry) {
        String month = "", year = "";
        if (expiry != null && expiry.contains("/")) {
            String[] parts = expiry.split("/");
            if (parts.length >= 2) { month = parts[0].trim(); year = parts[1].trim(); }
        }
        return new PaymentInfo(last4, month, year, true);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace(":", "\\:");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                sb.append(next == 'n' ? '\n' : next);
                i++;
            } else sb.append(c);
        }
        return sb.toString();
    }
}
