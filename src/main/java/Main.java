import java.util.*;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, User> users = new LinkedHashMap<>();
        Map<String, Job> jobs = new LinkedHashMap<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank()) continue;
            String[] parts = line.split(" ");
            String command = parts[0];
            if (command.equals("user")) {
                if (parts.length < 2) continue;
                String name = parts[1];
                Map<String, String> argsMap = parsingCLI(parts);
                Set<String> skills = new TreeSet<>(Arrays.asList(argsMap.get("skills").split(",")));
                long exp = Long.parseLong(argsMap.get("exp"));
                users.putIfAbsent(name, new User(name, skills, exp));
            }
            if (command.equals("job")) {
                if (parts.length < 2) continue;
                String title = parts[1];
                Map<String, String> argsMap = parsingCLI(parts);
                String company = argsMap.get("company");
                List<String> tags = Arrays.asList(argsMap.get("tags").split(","));
                long exp = Long.parseLong(argsMap.get("exp"));
                jobs.putIfAbsent(title, new Job(title, company, tags, exp));
            }
            if (command.equals("suggest")) {
                if (parts.length < 2) continue;
                suggest(parts[1], users, jobs);
            }
            if (command.equals("user-list")) {
                users.values().forEach(System.out::println);
            }
            if (command.equals("job-list")) {
                jobs.values().forEach(System.out::println);
            }
            if (command.equals("exit")) {
                System.exit(0);
            }
        }
    }
    static class User {
        String name;
        Set<String> skills;
        long experience;


        public User(String name, Set<String> skills, long experience) {
            this.name = name;
            this.skills = skills;
            this.experience = experience;
        }

        @Override
        public String toString() {
            return name + " " + String.join(",", skills) + " " + experience;
        }
    }

    static class Job {
        String title;
        String company;
        List<String> tags;
        long experience;

        public Job(String title, String company, List<String> tags, long experience) {
            this.title = title;
            this.company = company;
            this.tags = tags;
            this.experience = experience;
        }

        @Override
        public String toString() {
            return title + " at " + company;
        }

        double calculateMatch(User user) {
            double match = 0;
            for (String tag : tags) {
                if (user.skills.contains(tag)) {
                    match++;
                }
            }
            if (user.experience < this.experience) {
                match /= 2.0;
            }
            return match;
        }
    }

    static class Match {
        Job job;
        double score;

        public Match(Job job, double score) {
            this.job = job;
            this.score = score;
        }

        public double score() {
            return this.score;
        }

        public Job job() {
            return this.job;
        }
    }

    private static Map<String, String> parsingCLI(String[] args) {
        Map<String, String> agrsMap = new HashMap<>();
        for (String a : args) {
            if (a.startsWith("--")) {
                String[] kv = a.substring(2).split("=");
                agrsMap.put(kv[0], kv[1]);
            }
        }
        return agrsMap;
    }

    private static void suggest(String username, Map<String, User> users, Map<String, Job> jobs) {
        User user = users.get(username);
        if (user == null) {
            return;
        }
        List<Match> matches = new ArrayList<>();
        for (Job job : jobs.values()) {
            double score = job.calculateMatch(user);
            if (score > 0) {
                matches.add(new Match(job, score));
            }
        }
        matches.sort((m1, m2) -> Double.compare(m2.score(), m1.score()));
        matches.stream().limit(2).forEach(m -> System.out.println(m.job().toString()));
    }
}