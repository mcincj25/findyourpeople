package com.findyourpeople.io;

import com.findyourpeople.model.Person;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Saves and loads Person (survey) data to ~/.findyourpeople/people.txt

public class PersonRepository {
    private static final String FILE_NAME = "people.txt";
    private static final String DIR_NAME = ".findyourpeople";

    private static Path getDataPath() {
        String home = System.getProperty("user.home");
        Path dir = Path.of(home, DIR_NAME);
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        return dir.resolve(FILE_NAME);
    }

    public void save(List<Person> people) {
        if (people == null || people.isEmpty()) return;
        Path path = getDataPath();
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(path))) {
            for (Person p : people) {
                out.println("id:" + escape(p.getId()));
                out.println("name:" + escape(p.getName()));
                out.println("accountId:" + escape(p.getAccountId()));
                for (Map.Entry<String, String> e : p.getAnswers().entrySet()) {
                    out.println("a:" + e.getKey() + ":" + escape(e.getValue()));
                }
                out.println("--");
            }
        } catch (IOException e) {
            System.err.println("Could not save people: " + e.getMessage());
        }
    }

    public List<Person> load() {
        Path path = getDataPath();
        if (!Files.exists(path)) return new ArrayList<>();
        List<Person> result = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(path)) {
            String id = null, name = null, accountId = null;
            Map<String, String> answers = new HashMap<>();
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("--")) {
                    if (id != null && name != null) {
                        result.add(new Person(id, name, new HashMap<>(answers), accountId));
                    }
                    id = null; name = null; accountId = null; answers.clear();
                    continue;
                }
                if (line.startsWith("id:")) id = unescape(line.substring(3));
                else if (line.startsWith("name:")) name = unescape(line.substring(5));
                else if (line.startsWith("accountId:")) accountId = unescape(line.substring(10));
                else if (line.startsWith("a:")) {
                    int first = line.indexOf(':', 2);
                    if (first > 0) {
                        String q = line.substring(2, first);
                        String v = unescape(line.substring(first + 1));
                        answers.put(q, v);
                    }
                }
            }
            if (id != null && name != null) {
                result.add(new Person(id, name, new HashMap<>(answers), accountId));
            }
        } catch (IOException e) {
            System.err.println("Could not load people: " + e.getMessage());
        }
        return result;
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
