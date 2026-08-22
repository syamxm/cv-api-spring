-- Repeatable migration: CV content is file-driven. Edit the INSERTs and restart;
-- Flyway detects the checksum change and replaces every row.

TRUNCATE profile, experience, education, skills, projects, awards, languages, traits
  RESTART IDENTITY CASCADE;

INSERT INTO profile (name, title, location, address, email, phone, github, linkedin, website, summary) VALUES (
  'Ahmad Syamim bin Mohd Nizam',
  'Computer Science Student · DevOps & Infrastructure · DevOps Intern',
  'Shah Alam, Selangor, Malaysia',
  'No 28 Jalan Palma 1/3 Bandar Hillpark',
  'ahmadsyamim200@gmail.com',
  '+60177967290',
  'https://github.com/syamxm',
  'https://www.linkedin.com/in/syamxm',
  'https://syamxm.com',
  'Final-year CS student at UiTM Shah Alam specialising in DevOps. I build automated CI/CD pipelines and containerised deployments, and run a self-hosted Debian server with 40+ Docker containers behind a hardened Nginx stack and Cloudflare Tunnel, monitored with Prometheus and Grafana. Strong security foundation: my pipelines integrate SAST and container scanning. I also take on remote freelance DevOps and fullstack work on weekday evenings and nights, and all day at weekends, contact details above.'
);

INSERT INTO experience (company, role, location, start_date, end_date, bullets, resume_bullet, sort_order, in_resume) VALUES
(
  'Community Tuition Group',
  'Exam Invigilator',
  'Selangor',
  'May 2025',
  'May 2025',
  ARRAY[
    'Supervised an exam hall of 20+ students independently, managed seating, distributed materials, and maintained order throughout'
  ],
  'Supervised an exam hall of 20+ students independently, managing seating and order throughout.',
  1,
  true
),
(
  'Subway',
  'Part-time Crew Member',
  'Eco Grandeur, Puncak Alam',
  'April 2022',
  'July 2022',
  ARRAY[
    'Handled high-volume peak operations from opening to closing with consistent accuracy and speed',
    'Coordinated with team members to keep daily operations running during peak hours'
  ],
  'Handled high-volume peak operations from opening to closing.',
  2,
  true
);

INSERT INTO education (institution, degree, field, location, start_date, end_date, gpa, achievements, sort_order) VALUES
(
  'Universiti Teknologi MARA (UiTM)',
  'Bachelor of Computer Science (Honours)',
  NULL,
  'Shah Alam, Selangor',
  'October 2023',
  'Expected March 2027',
  '3.66',
  ARRAY[
    'Dean''s List every semester',
    'Final Year Project: C-Aegis, Android parental monitoring app'
  ],
  1
),
(
  'Universiti Teknologi MARA (UiTM)',
  'Foundation in Engineering',
  NULL,
  'Dengkil, Selangor',
  'August 2022',
  'June 2023',
  '3.81',
  ARRAY[
    'Top 10% of faculty cohort',
    'Ranked 1st in cohort during 2nd semester'
  ],
  2
),
(
  'SMK Saujana Utama',
  'SPM (Malaysian Certificate of Education)',
  NULL,
  'Saujana Utama, Selangor',
  '2022',
  '2022',
  NULL,
  ARRAY[
    'Achieved 8A out of 9 subjects'
  ],
  3
);

INSERT INTO skills (category, category_order, name, sort_order) VALUES
('Infrastructure & DevOps', 1, 'Docker',                                                1),
('Infrastructure & DevOps', 1, 'Linux',                                                 2),
('Infrastructure & DevOps', 1, 'CI/CD (GitHub Actions)',                                3),
('Infrastructure & DevOps', 1, 'Self-hosted Infrastructure',                            4),
('Infrastructure & DevOps', 1, 'Network Security (UFW, Fail2ban, CrowdSec, Tailscale)', 5),
('Infrastructure & DevOps', 1, 'Nginx',                                                 6),
('Infrastructure & DevOps', 1, 'Cloudflare',                                            7),
('Infrastructure & DevOps', 1, 'Git / GitHub',                                          8),
('Infrastructure & DevOps', 1, 'Observability (Prometheus, Grafana, Loki)',             9),

('Security', 2, 'Nmap',                  1),
('Security', 2, 'SAST (Semgrep)',        2),
('Security', 2, 'Trivy (SCA/Image/IaC)', 3),
('Security', 2, 'Gitleaks',              4),

('Frameworks & Tools', 3, 'Express.js / Node.js', 1),
('Frameworks & Tools', 3, 'FastAPI',              2),
('Frameworks & Tools', 3, 'Spring Boot',          3),
('Frameworks & Tools', 3, 'React',                4),
('Frameworks & Tools', 3, 'PostgreSQL',           5),
('Frameworks & Tools', 3, 'MongoDB',              6),
('Frameworks & Tools', 3, 'Flutter',              7),
('Frameworks & Tools', 3, 'Android',              8),
('Frameworks & Tools', 3, 'Firebase',             9),
('Frameworks & Tools', 3, 'REST API Design',     10),
('Frameworks & Tools', 3, 'JWT Authentication',  11),
('Frameworks & Tools', 3, 'MERN Stack',          12),
('Frameworks & Tools', 3, 'Postman',             13),

('Languages', 4, 'JavaScript', 1),
('Languages', 4, 'Python',     2),
('Languages', 4, 'Java',       3),
('Languages', 4, 'Go',         4),
('Languages', 4, 'C++',        5),
('Languages', 4, 'Kotlin',     6),
('Languages', 4, 'Dart',       7),
('Languages', 4, 'SQL',        8),
('Languages', 4, 'Bash',       9),
('Languages', 4, 'HTML / CSS', 10);

INSERT INTO projects (name, description, tech_stack, status, github_url, demo_url, private_repo, sort_order, in_resume, resume_description) VALUES
(
  'Debian Homeserver',
  'Self-hosted Debian homeserver running 40+ Docker containers behind layered network security (UFW, Fail2ban, CrowdSec), a Tailscale VPN for private remote access, and a Cloudflare Tunnel publishing select services on a custom domain with zero open inbound ports. A hardened Nginx reverse proxy fronts every service with per-domain routing, security headers (HSTS, CSP, referrer and permissions policies), real-IP detection, and WebSocket support. Hosts tools including Vaultwarden for password management and a Prometheus, Grafana, and Loki observability stack, kept current with automated unattended upgrades.',
  ARRAY['Debian Linux', 'Docker', 'Nginx', 'UFW', 'Fail2ban', 'CrowdSec', 'Tailscale', 'Cloudflare', 'Vaultwarden', 'Prometheus', 'Grafana', 'Loki', 'Umami', 'Bash'],
  'Maintained',
  'https://github.com/syamxm',
  NULL,
  false,
  1,
  true,
  'Self-hosted Debian server running 40+ Docker containers behind a hardened Nginx reverse proxy and layered network security, with private VPN access, observability via Prometheus, Grafana, and Loki, and a Cloudflare Tunnel exposing zero inbound ports.'
),
(
  'Final Year Project - C-Aegis',
  'Built an Android parental monitoring app (Final Year Project) focused on location and on-device control: a parent/child dashboard, real-time geofence alerts via the Radar API, and app-usage enforcement using the Device Admin API and AccessibilityService to resist tampering.',
  ARRAY['Kotlin', 'XML', 'Firebase', 'Google Maps API'],
  'In Development',
  NULL,
  NULL,
  true,
  4,
  false,
  'Android parental monitoring app (Final Year Project): parent/child dashboard, real-time geofence alerts, and tamper-resistant app-usage enforcement.'
),
(
  'BeanThere',
  'Built a coffee shop web app in plain PHP with online ordering, loyalty rewards, and an AI drink recommender, backed by a full CI/CD pipeline: linting, secret scanning, and static analysis in CI, with Dockerised deployment to a self-hosted server.',
  ARRAY['PHP', 'MariaDB', 'TailwindCSS', 'Docker'],
  'Maintained',
  'https://github.com/syamxm/BeanThere',
  'https://beanthere.syamxm.com',
  false,
  8,
  true,
  'Coffee shop web app: online ordering, loyalty rewards, AI drink recommender, and a full CI/CD pipeline with security scanning on a self-hosted server.'
),
(
  'Student Reminder System',
  'Built a Flutter app that lets UiTM students manage class timetables and receive local push notifications for deadlines, backed by a FastAPI + Redis API with rate-limited login, deployed in Docker on a self-hosted Debian server and served over a CDN.',
  ARRAY['Flutter', 'Dart', 'Python', 'FastAPI', 'Redis', 'Docker'],
  'Maintained',
  'https://github.com/syamxm/student_reminder_system',
  NULL,
  false,
  5,
  true,
  'Flutter timetable and push-notification app for UiTM students, backed by a Dockerised FastAPI service.'
),
(
  'TaskFlow',
  'Self-hosted MERN task manager with a security-gated CI/CD pipeline. Every push and pull request runs Gitleaks across the full git history, Semgrep SAST (OWASP Top Ten, JavaScript and Node rulesets), and Trivy over repo misconfiguration plus CVE scans of freshly built backend and frontend images; the deploy job only runs once all of them pass, over Tailscale to the homeserver. Application security covers JWT pinned to HS256 in httpOnly SameSite cookies, bcrypt hashing with per-account lockout after repeated failed logins, AES-256-GCM encryption of GitHub tokens at rest, MongoDB-backed per-route rate limiting, express-validator input validation, and membership-scoped authorization. Containers run non-root on Alpine across an internal Docker network with only a hardened Nginx reverse proxy exposed. The app provides per-project Kanban boards with priorities and due dates, shared projects with invites and task assignees, an admin role and console, and GitHub repo integration.',
  ARRAY['MongoDB', 'Express', 'React', 'Node.js', 'Docker', 'Nginx', 'GitHub Actions', 'Semgrep', 'Trivy', 'Gitleaks', 'JWT'],
  'Maintained',
  'https://github.com/syamxm/taskflow',
  'https://taskflow.syamxm.com',
  false,
  2,
  true,
  'MERN task manager with a security-gated CI/CD pipeline: Gitleaks secret scanning, Semgrep SAST, and Trivy misconfiguration and image CVE scans all block deploy on HIGH or CRITICAL findings.'
),
(
  'Portfolio Website',
  'Built a data-driven CV and one-page resume served from a single PostgreSQL-backed REST API (Node.js/Express), so a content update is just a SQL change. Set up a GitHub Actions CI/CD pipeline that auto-deploys on push to main, connecting to the homeserver over Tailscale and rebuilding the Docker stack via SSH. Published on a custom domain (cv.syamxm.com) through a Cloudflare Tunnel, with no inbound ports opened on the server.',
  ARRAY['Node.js', 'Express', 'PostgreSQL', 'Docker', 'GitHub Actions', 'Tailscale', 'Cloudflare', 'CI/CD'],
  'Maintained',
  'https://github.com/syamxm/cv-api',
  'https://cv.syamxm.com',
  false,
  3,
  true,
  'Data-driven CV and one-page resume served from a single REST API, auto-deployed by a GitHub Actions pipeline to a self-hosted server and published through a Cloudflare Tunnel.'
),
(
  'Enigma-Java',
  'CLI implementation of the World War II Enigma cipher machine in Java. Supports custom rotor and reflector configuration via external config files, allowing users to replicate historical encryption setups.',
  ARRAY['Java'],
  'Complete',
  'https://github.com/syamxm/enigma-java',
  NULL,
  false,
  7,
  false,
  NULL
);

-- no awards: honors are listed under education

INSERT INTO languages (name, level) VALUES
('English', 'Fluent'),
('Malay',   'Native');

INSERT INTO traits (name, sort_order) VALUES
('Willing to learn',  1),
('Persistent',        2),
('Easy going',        3),
('Good listener',     4),
('Multitasking',      5),
('Has own transport', 6);
