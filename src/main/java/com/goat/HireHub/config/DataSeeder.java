package com.goat.HireHub.config;

import com.goat.HireHub.company.Industry;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Date;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final int COMPANIES = 3_000;
    private static final int USERS = 50_000;
    private static final int JOBS = 50_000;
    private static final int BATCH = 1_000;

    private static final String[] FIRST = {"Amina","Brian","Cynthia","David","Esther","Felix","Grace","Hassan","Irene","James","Kevin","Lucy","Mark","Nancy","Omar","Peter"};
    private static final String[] LAST = {"Mwangi","Otieno","Kamau","Wanjiru","Ochieng","Njoroge","Achieng","Kiptoo","Mutua","Hussein","Naliaka","Kariuki"};
    private static final String[] TITLES = {"Software Engineer","Backend Developer","Frontend Developer","Data Analyst","Data Scientist","DevOps Engineer","Product Manager","QA Engineer","UI/UX Designer","Mobile Developer","Accountant","Sales Executive","Marketing Manager","HR Officer","Project Manager"};
    private static final String[] LEVELS = {"Junior","Mid-level","Senior","Lead","Intern"};
//    private static final String[] INDUSTRIES = {"fintech","healthcare","logistics","e-commerce","education","agritech","telecom","energy"};
    private static final String[] LOCATIONS = {"Nairobi","Kampala","Arusha","Lagos","Cairo","Washington","LA","San francisco"};
    private static final int CANDIDATES = 10_000;
    private static final String[] SEARCH_STATUS = {"ACTIVELY_LOOKING", "OPEN_TO_OFFERS", "NOT_LOOKING"};
    private static final String[] EMPLOYMENT_TYPE = {"PART_TIME","CONTRACT","INTERNSHIP","FULL_TIME","VOLUNTEER"};
    private static final String[] Experience_LEVEL = {"ENTRY_LEVEL","SENIOR","MANAGER","DIRECTOR","EXECUTIVE"};
    private static final String[] WORKPLACE_TYPE = {"HYBRID","ON_SITE","REMOTE"};

    private static final String RESPONSIBILITY = "RESPONSIBILITY";
    private static final String QUALIFICATION  = "QUALIFICATION";
    private static final String NICE_TO_HAVE   = "NICE_TO_HAVE";

    private static final String[] RESPONSIBILITIES = {
            "Deliver high-quality work and meet agreed deadlines",
            "Collaborate with colleagues across teams to solve problems",
            "Take ownership of tasks from planning through delivery",
            "Document your work and share knowledge with the team",
            "Take part in reviews and help improve how the team works",
            "Communicate progress and risks clearly to stakeholders"
    };

    // Plain requirement sentences per role. Keys must match TITLES exactly.
    // These are only text for the job_requirements table.
    private static final Map<String, List<String>> QUALIFICATIONS_BY_ROLE = Map.ofEntries(
            Map.entry("Software Engineer", List.of("3+ years building backend services in Java and Spring Boot", "Strong SQL skills with PostgreSQL", "Experience designing and consuming REST APIs", "Comfortable working with Docker and Git")),
            Map.entry("Backend Developer", List.of("Experience building microservices with Java and Spring Boot", "Solid knowledge of PostgreSQL and Redis", "Experience with REST API design", "Familiarity with message brokers such as Kafka")),
            Map.entry("Frontend Developer", List.of("Strong JavaScript and TypeScript skills", "Production experience with React", "Solid HTML and CSS fundamentals", "Experience using Git in a team")),
            Map.entry("Data Analyst", List.of("Advanced SQL for querying and reporting", "Experience building dashboards in Tableau or Power BI", "Strong Excel skills", "Working knowledge of Python for data analysis")),
            Map.entry("Data Scientist", List.of("Strong Python skills with Pandas and NumPy", "Experience training machine learning models", "Solid grounding in statistics", "Good SQL skills")),
            Map.entry("DevOps Engineer", List.of("Experience with Docker and Kubernetes", "Hands-on experience with AWS", "Infrastructure as code using Terraform", "Experience building CI/CD pipelines")),
            Map.entry("Product Manager", List.of("Experience owning a product roadmap", "Comfortable working in Agile teams", "Strong stakeholder management", "Ability to analyse product data and run A/B tests")),
            Map.entry("QA Engineer", List.of("Experience writing automated tests with Selenium", "Knowledge of API testing with Postman", "Experience with JUnit", "Comfortable using Jira to track defects")),
            Map.entry("UI/UX Designer", List.of("Strong portfolio built with Figma", "Experience creating wireframes and prototypes", "Experience running user research", "Knowledge of design systems")),
            Map.entry("Mobile Developer", List.of("Experience building Android apps in Kotlin", "Experience with Flutter", "Experience integrating REST APIs", "Familiarity with Firebase")),
            Map.entry("Accountant", List.of("Solid bookkeeping experience", "Proficiency in QuickBooks", "Experience preparing financial reports", "Knowledge of tax compliance")),
            Map.entry("Sales Executive", List.of("Proven record in lead generation", "Experience managing accounts in a CRM", "Strong negotiation skills", "Confident presenting to clients")),
            Map.entry("Marketing Manager", List.of("Experience running SEO and content marketing", "Proficiency in Google Analytics", "Experience managing social media campaigns", "Strong brand strategy skills")),
            Map.entry("HR Officer", List.of("Experience with recruitment and onboarding", "Knowledge of payroll processing", "Understanding of labor law", "Strong employee relations skills")),
            Map.entry("Project Manager", List.of("Experience delivering projects with Scrum", "Strong risk management skills", "Experience managing budgets", "Proficiency in Jira"))
    );

    private static final Map<String, List<String>> NICE_TO_HAVE_BY_ROLE = Map.ofEntries(
            Map.entry("Software Engineer", List.of("Experience with Kubernetes", "Exposure to cloud platforms such as AWS")),
            Map.entry("Backend Developer", List.of("Experience with AWS", "Knowledge of Kubernetes")),
            Map.entry("Frontend Developer", List.of("Experience with Tailwind CSS", "Knowledge of accessibility standards")),
            Map.entry("Data Analyst", List.of("Familiarity with R", "Exposure to data warehousing")),
            Map.entry("Data Scientist", List.of("Experience with TensorFlow", "Knowledge of big data tools such as Spark")),
            Map.entry("DevOps Engineer", List.of("Experience with Jenkins", "Knowledge of Ansible")),
            Map.entry("Product Manager", List.of("Experience with Figma", "Background in fintech")),
            Map.entry("QA Engineer", List.of("Experience with Cypress", "Knowledge of performance testing")),
            Map.entry("UI/UX Designer", List.of("Experience with Adobe XD", "Basic knowledge of HTML and CSS")),
            Map.entry("Mobile Developer", List.of("Experience with Swift", "Knowledge of CI/CD for mobile apps")),
            Map.entry("Accountant", List.of("Experience with SAP", "Knowledge of IFRS")),
            Map.entry("Sales Executive", List.of("Experience with HubSpot", "Fluency in Swahili")),
            Map.entry("Marketing Manager", List.of("Experience with email automation tools", "Knowledge of paid advertising")),
            Map.entry("HR Officer", List.of("Experience with HR software", "Knowledge of performance management frameworks")),
            Map.entry("Project Manager", List.of("PMP certification", "Experience with Confluence"))
    );

    // Skill names per role (each max 50 chars, each list has at least 5 entries
    // because every job gets 3 to 5 of them). Keys must match TITLES exactly.
    private static final Map<String, List<String>> SKILLS_BY_ROLE = Map.ofEntries(
            Map.entry("Software Engineer", List.of("Java", "Spring Boot", "PostgreSQL", "REST APIs", "Docker", "Git")),
            Map.entry("Backend Developer", List.of("Java", "Spring Boot", "PostgreSQL", "Redis", "REST APIs", "Kafka", "Microservices")),
            Map.entry("Frontend Developer", List.of("JavaScript", "TypeScript", "React", "HTML", "CSS", "Git", "Tailwind CSS")),
            Map.entry("Data Analyst", List.of("SQL", "Tableau", "Power BI", "Excel", "Python", "Data Warehousing")),
            Map.entry("Data Scientist", List.of("Python", "Pandas", "NumPy", "Machine Learning", "Statistics", "SQL", "TensorFlow")),
            Map.entry("DevOps Engineer", List.of("Docker", "Kubernetes", "AWS", "Terraform", "CI/CD", "Jenkins", "Ansible")),
            Map.entry("Product Manager", List.of("Product Roadmapping", "Agile", "Stakeholder Management", "A/B Testing", "Figma", "Data Analysis")),
            Map.entry("QA Engineer", List.of("Selenium", "Postman", "JUnit", "Jira", "Cypress", "Test Automation")),
            Map.entry("UI/UX Designer", List.of("Figma", "Wireframing", "Prototyping", "User Research", "Design Systems", "Adobe XD")),
            Map.entry("Mobile Developer", List.of("Kotlin", "Android", "Flutter", "REST APIs", "Firebase", "Swift")),
            Map.entry("Accountant", List.of("Bookkeeping", "QuickBooks", "Financial Reporting", "Tax Compliance", "IFRS", "SAP")),
            Map.entry("Sales Executive", List.of("Lead Generation", "CRM", "Negotiation", "Presentation Skills", "HubSpot", "Account Management")),
            Map.entry("Marketing Manager", List.of("SEO", "Content Marketing", "Google Analytics", "Social Media Marketing", "Brand Strategy", "Paid Advertising")),
            Map.entry("HR Officer", List.of("Recruitment", "Onboarding", "Payroll Processing", "Labor Law", "Employee Relations", "HR Software")),
            Map.entry("Project Manager", List.of("Scrum", "Risk Management", "Budget Management", "Jira", "Agile", "Confluence"))
    );


    private static final Industry[] INDUSTRIES = Industry.values();

    private static final String[] COMPANY_PREFIXES = {
            "Safiri", "Savanna", "Kilimanjaro", "RiftValley", "Nexus", "Apex", "Nova", "Vanguard",
            "Pinnacle", "Horizon", "Stratos", "Aether", "Cobalt", "Vertex", "Pulse", "Zuri",
            "Jambo", "Kazi", "Tala", "Mobi", "CloudNine", "ByteCraft", "DataFlow", "FinEdge",
            "AfriPay", "Solaris", "Meridian", "Quantum", "Synergy", "Atlas", "Orion", "Catalyst",
            "Summit", "Harbor", "Beacon", "Pathway", "BridgePoint", "CoreStack", "SwiftLogix", "MedCore",
            "GreenGrid", "EduSpark", "CyberShield", "LinkWave", "PrimeNet", "Optima", "Elevate", "Terra",
            "Kibo", "Mara", "Victoria", "Amani", "Upendo", "Umoja", "Baraka", "Imara", "Fahari", "Nyota", "Twiga", "Simba"
    };

    private static final String[] COMPANY_SUFFIXES = {
            "Technologies", "Systems", "Labs", "Solutions", "Group", "Holdings", "Digital", "Networks",
            "Ventures", "Dynamics", "Analytics", "Partners", "Interactive", "Cloud", "Global", "Africa",
            "Innovations", "Enterprises", "Software", "Capital", "Health", "Logistics", "Connect", "Works",
            "Studio", "Corp", "Inc", "Limited", "Hub", "Wave", "Scale", "Forge", "Logic", "Pulse",
            "Stream", "Grid", "Bridge", "Point", "Base", "Edge", "Core", "Link", "Net", "Tech",
            "Pay", "Data", "AI", "Security", "Consulting", "Media"
    };

    private static final String[] UNIVERSITIES = {
            "University of Nairobi",
            "Kenyatta University",
            "Strathmore University",
            "Jomo Kenyatta University of Agriculture and Technology",
            "Moi University",
            "Makerere University",
            "University of Dar es Salaam",
            "University of Lagos",
            "American University in Cairo",
            "United States International University Africa"
    };

    private static final String[] DEGREES = {"BSc", "BA", "BCom", "MSc", "Diploma"};

    private static final Map<String, String> FIELD_BY_ROLE = Map.ofEntries(
            Map.entry("Software Engineer", "Computer Science"),
            Map.entry("Backend Developer", "Software Engineering"),
            Map.entry("Frontend Developer", "Information Technology"),
            Map.entry("Data Analyst", "Statistics and Data Science"),
            Map.entry("Data Scientist", "Applied Mathematics and Data Science"),
            Map.entry("DevOps Engineer", "Computer Engineering"),
            Map.entry("Product Manager", "Business Information Technology"),
            Map.entry("QA Engineer", "Computer Science"),
            Map.entry("UI/UX Designer", "Interactive Media Design"),
            Map.entry("Mobile Developer", "Computer Science"),
            Map.entry("Accountant", "Accounting and Finance"),
            Map.entry("Sales Executive", "Commerce and Marketing"),
            Map.entry("Marketing Manager", "Marketing and Communications"),
            Map.entry("HR Officer", "Human Resource Management"),
            Map.entry("Project Manager", "Project Planning and Management")
    );


    private final JdbcTemplate jdbc;
    private final Random rnd = new Random(42);
    private final String PASSWORD_HASH;

    public DataSeeder(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.PASSWORD_HASH = passwordEncoder.encode("password");
    }

    @Override
    @Transactional
    public void run(String... args) {
        Long existing = jdbc.queryForObject("SELECT count(*) FROM companies", Long.class);
        if (existing != null && existing > 0) {
            System.out.println("Seed skipped: data already exists.");
            return;
        }
        long start = System.currentTimeMillis();

        seedCompanies();
        seedUsers();
        seedSkills();              // must run before profiles and jobs (both need skill ids)
        seedProfiles();            // every user: headline, summary, status, skills
        seedMemberships();
        seedJobs();                // also seeds requirements and job_skills
        jdbc.execute("ANALYZE");   // refresh planner statistics
        System.out.println("Seeding done in " + (System.currentTimeMillis() - start) + " ms");
    }

    private void seedCompanies() {
        List<Object[]> rows = new ArrayList<>();
        List<String> companyNames = new ArrayList<>(COMPANIES);
        for (String prefix : COMPANY_PREFIXES) {
            for (String suffix : COMPANY_SUFFIXES) {
                companyNames.add(prefix + " " + suffix);
            }
        }
        Collections.shuffle(companyNames, rnd);

        for (int i = 0; i < COMPANIES; i++) {
            String name = companyNames.get(i);
            Industry industry = INDUSTRIES[rnd.nextInt(INDUSTRIES.length)];
            String location = LOCATIONS[rnd.nextInt(LOCATIONS.length)];
            String readableIndustry = industry.name().toLowerCase().replace("_", " ");

            String tagline = (rnd.nextInt(5) == 0)
                    ? null
                    : "Building modern " + readableIndustry + " solutions across " + location;

            String description = name + " is a leading " + readableIndustry
                    + " organization headquartered in " + location
                    + ", focused on delivering scalable, reliable products to customers worldwide.";

            rows.add(new Object[]{name, tagline, industry.name(), location, description});
        }
        batch(
                "INSERT INTO companies(company_name, tagline, industry, location, company_description) VALUES (?, ?, ?, ?, ?)",
                rows
        );
    }

    private void seedUsers() {
        List<Object[]> rows = new ArrayList<>();
        for (int i = 1; i <= USERS; i++) {
            rows.add(new Object[]{
                    "user" + i + "@example.com",        // unique
                    FIRST[rnd.nextInt(FIRST.length)],
                    LAST[rnd.nextInt(LAST.length)],
                    "user" + i,                         // unique
                    PASSWORD_HASH
            });
        }
        batch("INSERT INTO users(email, first_name, last_name, username, password_hash) VALUES (?, ?, ?, ?, ?)", rows);
    }

    // Every user gets a profile with a headline, a summary, a search status
    // (about 50% actively looking, 30% open to offers, 20% not looking) and 3 to 6 skills.
    private void seedProfiles() {
        List<Long> userIds = jdbc.queryForList("SELECT user_id FROM users ORDER BY user_id", Long.class);
        List<Long> companyIds = jdbc.queryForList("SELECT company_id FROM companies ORDER BY company_id", Long.class);
        Map<String, Long> skillIds = loadSkillIds();

        List<Object[]> profileRows = new ArrayList<>();
        List<Object[]> skillRows = new ArrayList<>();
        List<Object[]> experienceRows = new ArrayList<>();
        List<Object[]> educationRows = new ArrayList<>();

        LocalDate today = LocalDate.now();

        for (Long userId : userIds) {
            String role = TITLES[rnd.nextInt(TITLES.length)];
            String level = LEVELS[rnd.nextInt(LEVELS.length)];
            int years = yearsFor(level);
            String status = pickStatus();

            List<String> pool = new ArrayList<>(SKILLS_BY_ROLE.get(role));
            Collections.shuffle(pool, rnd);
            List<String> picked = pool.subList(0, Math.min(3 + rnd.nextInt(4), pool.size()));

            String headline = level + " " + role;
            profileRows.add(new Object[]{userId, headline, summary(headline, years, picked, status), status});

            for (String s : picked) {
                skillRows.add(new Object[]{userId, skillIds.get(s.toLowerCase())});
            }

            // 1. Seed Education
            String school = UNIVERSITIES[rnd.nextInt(UNIVERSITIES.length)];
            String degree = DEGREES[rnd.nextInt(DEGREES.length)];
            String field = FIELD_BY_ROLE.getOrDefault(role, "Computer Science");
            LocalDate eduEnd = today.minusYears(years + 1).withMonth(7).withDayOfMonth(15);
            LocalDate eduStart = eduEnd.minusYears(degree.equals("Diploma") ? 2 : 4).withMonth(9).withDayOfMonth(1);

            educationRows.add(new Object[]{
                    userId, school, degree, field, Date.valueOf(eduStart), Date.valueOf(eduEnd)
            });

            // 2. Seed Work Experience
            if (years == 0 && rnd.nextBoolean()) {
                Long compId = companyIds.get(rnd.nextInt(companyIds.size()));
                String loc = LOCATIONS[rnd.nextInt(LOCATIONS.length)];
                LocalDate start = today.minusMonths(3 + rnd.nextInt(4));
                experienceRows.add(new Object[]{
                        userId, "Intern " + role, compId, null, loc, Date.valueOf(start), null, true,
                        "Assisting the team with " + role.toLowerCase() + " tasks, code reviews, and feature delivery."
                });
            } else if (years >= 1 && years <= 2) {
                Long compId = companyIds.get(rnd.nextInt(companyIds.size()));
                String loc = LOCATIONS[rnd.nextInt(LOCATIONS.length)];
                LocalDate start = today.minusYears(years).minusMonths(rnd.nextInt(6));
                experienceRows.add(new Object[]{
                        userId, headline, compId, null, loc, Date.valueOf(start), null, true,
                        "Working as a " + headline + " focusing on " + joinNatural(picked) + "."
                });
            } else if (years > 2) {
                int pastDuration = Math.max(1, years / 2);
                int currentDuration = years - pastDuration;

                Long pastCompId = companyIds.get(rnd.nextInt(companyIds.size()));
                String pastLoc = LOCATIONS[rnd.nextInt(LOCATIONS.length)];
                LocalDate pastStart = today.minusYears(years).minusMonths(2);
                LocalDate pastEnd = today.minusYears(currentDuration).minusMonths(1);

                experienceRows.add(new Object[]{
                        userId, "Junior " + role, pastCompId, null, pastLoc,
                        Date.valueOf(pastStart), Date.valueOf(pastEnd), false,
                        "Built and maintained core features as a Junior " + role + " using " + joinNatural(picked) + "."
                });

                Long currCompId = companyIds.get(rnd.nextInt(companyIds.size()));
                String currLoc = LOCATIONS[rnd.nextInt(LOCATIONS.length)];
                LocalDate currStart = today.minusYears(currentDuration);

                experienceRows.add(new Object[]{
                        userId, headline, currCompId, null, currLoc,
                        Date.valueOf(currStart), null, true,
                        "Leading technical initiatives and delivering production systems as a " + headline + "."
                });
            }
        }

        batch("INSERT INTO candidate_profiles(profile_id, headline, summary, search_status) VALUES (?, ?, ?, ?)", profileRows);
        batch("INSERT INTO profile_skills(profile_id, skill_id) VALUES (?, ?)", skillRows);
        batch("INSERT INTO educations(profile_id, institution_name, degree_type, field_of_study, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?)", educationRows);
        batch("INSERT INTO experiences(profile_id, job_title, company_id, company_name_raw, location, start_date, end_date, is_current, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", experienceRows);
    }
    private Map<String, Long> loadSkillIds() {
        Map<String, Long> skillIds = new HashMap<>();
        jdbc.query("SELECT skill_id, skill_name FROM skills",
                (RowCallbackHandler) rs ->
                        skillIds.put(rs.getString("skill_name").toLowerCase(), rs.getLong("skill_id")));
        return skillIds;
    }

    private int yearsFor(String level) {
        return switch (level) {
            case "Intern" -> 0;
            case "Junior" -> 1 + rnd.nextInt(2);       // 1 to 2
            case "Mid-level" -> 3 + rnd.nextInt(3);    // 3 to 5
            case "Senior" -> 6 + rnd.nextInt(4);       // 6 to 9
            default -> 10 + rnd.nextInt(5);            // Lead: 10 to 14
        };
    }

    private String pickStatus() {
        int r = rnd.nextInt(10);
        if (r < 5) return SEARCH_STATUS[0];   // ACTIVELY_LOOKING
        if (r < 8) return SEARCH_STATUS[1];   // OPEN_TO_OFFERS
        return SEARCH_STATUS[2];              // NOT_LOOKING
    }

    private String summary(String headline, int years, List<String> skills, String status) {
        String experience = years == 0
                ? "no professional experience yet but a strong drive to learn"
                : years + (years == 1 ? " year" : " years") + " of experience";
        String statusLine = switch (status) {
            case "ACTIVELY_LOOKING" -> "Actively looking for a new role.";
            case "OPEN_TO_OFFERS" -> "Open to the right opportunity.";
            default -> "Happy in the current role and not looking right now.";
        };
        return headline + " with " + experience + ". Skilled in " + joinNatural(skills) + ". " + statusLine;
    }

    private static String joinNatural(List<String> items) {
        if (items.size() == 1) return items.get(0);
        return String.join(", ", items.subList(0, items.size() - 1))
                + " and " + items.get(items.size() - 1);
    }

    private void seedMemberships() {
        List<Long> companyIds = jdbc.queryForList(
                "SELECT company_id FROM companies ORDER BY company_id", Long.class);
        List<Long> userIds = jdbc.queryForList(
                "SELECT user_id FROM users ORDER BY user_id OFFSET ?", Long.class, CANDIDATES);

        List<Object[]> rows = new ArrayList<>();
        for (int c = 0; c < companyIds.size(); c++) {
            int base = c * 3;
            if (base + 2 >= userIds.size()) break;      // ran out of users
            rows.add(new Object[]{userIds.get(base),     companyIds.get(c), "ADMIN"});
            rows.add(new Object[]{userIds.get(base + 1), companyIds.get(c), "RECRUITER"});
            rows.add(new Object[]{userIds.get(base + 2), companyIds.get(c), "RECRUITER"});
        }
        batch("INSERT INTO company_memberships(user_id, company_id, role) VALUES (?, ?, ?)", rows);
    }

    private void seedSkills() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        SKILLS_BY_ROLE.values().forEach(names::addAll);

        List<Object[]> rows = new ArrayList<>();
        for (String n : names) {
            rows.add(new Object[]{n});
        }
        // ON CONFLICT without a target also covers the LOWER(skill_name) unique index
        batch("INSERT INTO skills(skill_name) VALUES (?) ON CONFLICT DO NOTHING", rows);
    }

    private void seedJobs() {
        List<Long> companyIds = jdbc.queryForList("SELECT company_id FROM companies", Long.class);
        List<Object[]> jobRows = new ArrayList<>();
        List<String> rolesPerJob = new ArrayList<>();   // same order as the jobs
        for (int i = 1; i <= JOBS; i++) {
            String role = TITLES[rnd.nextInt(TITLES.length)];
            rolesPerJob.add(role);
            String title = LEVELS[rnd.nextInt(LEVELS.length)] + " " + role;
            String experience = Experience_LEVEL[rnd.nextInt(Experience_LEVEL.length)];
            String employmentType = EMPLOYMENT_TYPE[rnd.nextInt(EMPLOYMENT_TYPE.length)];
            String workPlaceType = WORKPLACE_TYPE[rnd.nextInt(WORKPLACE_TYPE.length)];
            String url = "https://example.com/jobs/" + i;
            String location = LOCATIONS[rnd.nextInt(LOCATIONS.length)];
            BigDecimal salary = rnd.nextInt(10) == 0
                    ? null
                    : BigDecimal.valueOf(30_000 + rnd.nextInt(220_000));
            jobRows.add(new Object[]{
                    title,
                    "We are hiring a " + title + ". Join our team and help us deliver great work. Ref " + i,
                    salary,
                    companyIds.get(rnd.nextInt(companyIds.size())),
                    location,
                    experience,
                    employmentType,
                    workPlaceType,
                    url
            });
        }
        batch("INSERT INTO jobs(job_title, job_description, salary, company_id, location, experience_level, employment_type, workplace_type, job_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", jobRows);

        List<Long> jobIds = jdbc.queryForList("SELECT job_id FROM jobs ORDER BY job_id", Long.class);
        seedRequirements(jobIds, rolesPerJob);
        seedJobSkills(jobIds, rolesPerJob);
    }

    private void seedRequirements(List<Long> jobIds, List<String> rolesPerJob) {
        List<Object[]> rows = new ArrayList<>();

        for (int k = 0; k < jobIds.size(); k++) {
            Long jobId = jobIds.get(k);
            String role = rolesPerJob.get(k);
            int order = 1;                                   // one counter per job, all types

            // responsibilities: 1 role line + 2 random generic ones
            rows.add(new Object[]{jobId, order++, RESPONSIBILITY,
                    "Own the day-to-day responsibilities of the " + role + " role"});
            List<String> general = new ArrayList<>(Arrays.asList(RESPONSIBILITIES));
            Collections.shuffle(general, rnd);
            for (String r : general.subList(0, 2)) {
                rows.add(new Object[]{jobId, order++, RESPONSIBILITY, r});
            }

            // qualifications: 3 of the 4 sentences written for this role
            List<String> quals = new ArrayList<>(QUALIFICATIONS_BY_ROLE.get(role));
            Collections.shuffle(quals, rnd);
            for (String q : quals.subList(0, 3)) {
                rows.add(new Object[]{jobId, order++, QUALIFICATION, q});
            }

            // nice to have: 1 or 2 sentences written for this role
            List<String> nice = new ArrayList<>(NICE_TO_HAVE_BY_ROLE.get(role));
            Collections.shuffle(nice, rnd);
            for (String n : nice.subList(0, 1 + rnd.nextInt(2))) {
                rows.add(new Object[]{jobId, order++, NICE_TO_HAVE, n});
            }
        }

        batch("INSERT INTO job_requirements(job_id, display_order, requirement_type, content) VALUES (?, ?, ?, ?)",
                rows);
    }

    // Every job gets 3 to 5 skills from its role's pool.
    private void seedJobSkills(List<Long> jobIds, List<String> rolesPerJob) {
        Map<String, Long> skillIds = loadSkillIds();

        List<Object[]> rows = new ArrayList<>();
        for (int k = 0; k < jobIds.size(); k++) {
            Long jobId = jobIds.get(k);
            List<String> pool = new ArrayList<>(SKILLS_BY_ROLE.get(rolesPerJob.get(k)));
            Collections.shuffle(pool, rnd);
            int count = 3 + rnd.nextInt(3);                  // 3, 4 or 5
            for (String s : pool.subList(0, Math.min(count, pool.size()))) {
                rows.add(new Object[]{jobId, skillIds.get(s.toLowerCase())});
            }
        }
        batch("INSERT INTO job_skills(job_id, skill_id) VALUES (?, ?)", rows);
    }

    private void batch(String sql, List<Object[]> rows) {
        jdbc.batchUpdate(sql, rows, BATCH, (ps, row) -> {
            for (int i = 0; i < row.length; i++) {
                ps.setObject(i + 1, row[i]);
            }
        });
    }
}