# Smart City Madanapalli

A city guide web app for Madanapalli, Andhra Pradesh. Visitors sign up and log in, then browse schools, colleges, hospitals and tourist spots. They can also apply for school or college admission and register a hospital visit online.

Built with **Java Servlets (Jakarta EE 10)** on **Apache Tomcat 10.1**, with a **MySQL** database and a static HTML/CSS/JS front end (Bootstrap 5 + Font Awesome).

## Features

| Page | What it does |
|---|---|
| Landing (`index.html`) | Welcome screen with sign up / log in |
| Register & log in | Accounts stored in MySQL with hashed passwords (PBKDF2). Log in with **email or username**; both are unique |
| Home (`home.html`) | City overview with links to each section |
| Education (`education.html`) | Schools and colleges, plus online admission forms |
| Hospitals (`hospitals.html`) | Hospitals, plus a patient registration form |
| Tourism (`tourism.html`) | Places to visit, shopping, and highway routes with Google Maps links |

The city pages and forms are only available after logging in (`AuthFilter`). Sessions expire after 30 minutes of inactivity.

## Running it

### Option A: `run.sh` (no NetBeans needed)

Requirements: JDK 11 or newer, plus Tomcat 10.1, MySQL 8 and (on Ubuntu) `libaio`, all inside `~/smart-city-runtime`:

```
~/smart-city-runtime/
├── tomcat/        Apache Tomcat 10.1
├── mysql/         MySQL 8.0 "minimal" Linux tarball
├── mysql-data/    created with: mysqld --initialize-insecure --datadir=...
└── libaio/        libaio1 / libncurses5 / libtinfo5 .deb files extracted (apt download + dpkg -x)
```

Then:

```bash
./run.sh start    # starts MySQL, creates the database, builds and starts Tomcat
./run.sh build    # rebuilds and redeploys after you change the code
./run.sh stop     # stops Tomcat and MySQL
```

Open **http://localhost:8080/scm/**.

Use a different folder by setting `RUNTIME=/path/to/runtime ./run.sh start`.

### Option B: NetBeans + your own Tomcat/MySQL

1. Create the database: `mysql -u root -p < db/schema.sql`
2. Set the MySQL user and password in [`src/java/Db.java`](src/java/Db.java) (default `root` / `iiits123`).
3. In NetBeans, point the project at your Tomcat 10.1 (Project → Properties → Run). Then fix the MySQL connector jar path under Libraries; `nbproject/project.properties` still contains the original author's paths.
4. Run the project. The context path is `/scm`.

## Project structure

```
db/schema.sql            Database tables (register, schools, colleges, hospitals)
run.sh                   Build & run script
src/java/
  AuthFilter.java        Blocks the city pages until the user logs in
  Db.java                MySQL connection settings
  Passwords.java         PBKDF2 password hashing
  Page.java              Renders the confirmation / error pages after a form
  register_succ.java     POST /register_succ  - sign up
  login_succ.java        POST /login_succ     - log in with email or username (starts a session)
  logout.java            GET  /logout         - log out
  me.java                GET  /me             - current user's name (for the nav greeting)
  education.java         POST /education      - school admission
  colleges.java          POST /colleges       - college admission
  hospital.java          POST /hospital       - patient registration
web/
  site.css, site.js      Shared design and behaviour for every page
  *.html                 Pages
  images/                Photos (copied to the app root at build time)
  WEB-INF/web.xml        Servlets, login filter, sessions, error pages
```

### Editing content

The schools, colleges and hospitals are defined in a short list at the bottom of `education.html` and `hospitals.html`. Each entry has a name, photos, rating, description, location, timings and a link. Add or change entries there and the cards update automatically.

## Security notes

- **Passwords:** stored as salted PBKDF2-SHA256 hashes. Accounts created before hashing are upgraded automatically on their next successful login.
- **Database:** every query uses parameterised SQL (`PreparedStatement`), which prevents SQL injection.
- **Input shown on pages:** everything a user typed is HTML-escaped before it is displayed.
- **Sessions:** the session id is renewed on login. The cookie is `HttpOnly`, and logged-in pages are sent with `Cache-Control: no-store`.
- **Database password:** the MySQL credentials are in `Db.java`. For anything beyond local development, move them to environment variables or a Tomcat `<Resource>`.
