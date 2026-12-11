package com.example.codelearn.data.sample

import com.example.codelearn.domain.model.*

/**
 * Bundled sample catalog. Ratings, student counts, prices and instructors are fictional sample data.
 * The video URL is a public test clip; replace it with your own hosted lesson videos.
 */
object SampleData {
    private const val VIDEO_URL = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"

    private class QS(val t: String, val o: List<String>, val c: Int, val e: String)
    private class Ex(val title: String, val desc: String, val lang: String, val starter: String, val tests: List<Pair<String, String>>)

    val instructors = listOf(
        Instructor("i1", "Dr. Sokha Chan", "Web Platform Engineer", "Builds accessible web apps and teaches the web platform from first principles."),
        Instructor("i2", "Maya Patel", "Backend and Data Engineer", "Ten years designing APIs, databases and data pipelines."),
        Instructor("i3", "Liam Carter", "Mobile Developer", "Ships Android apps used by millions and mentors new developers."),
        Instructor("i4", "Sophea Lim", "Product Designer", "Designs inclusive, multilingual user experiences."),
        Instructor("i5", "Elena Rossi", "Computer Science Lecturer", "Teaches algorithms, systems and the fundamentals of computing.")
    )

    val categories = listOf(
        Category("web", "Web Development", "web"),
        Category("prog", "Programming Languages", "code"),
        Category("mobile", "Mobile Development", "android"),
        Category("data", "Data and Databases", "storage"),
        Category("design", "Design", "brush"),
        Category("cs", "Computer Science", "school")
    )

    private fun q(t: String, o: List<String>, c: Int, e: String) = QS(t, o, c, e)

    private fun course(
        id: String, title: String, cat: String, ins: String, level: Level, hours: Double, price: Double,
        rating: Double, students: Int, c1: Long, c2: Long, icon: String, desc: String,
        obj: List<String>, lessons: List<Triple<String, Int, String>>, quiz: List<QS>, ex: Ex
    ) = Course(
        id = id, title = title, categoryId = cat, instructorId = ins, description = desc, level = level,
        durationHours = hours, priceUsd = price, rating = rating, studentCount = students,
        colorStart = c1, colorEnd = c2, iconKey = icon, objectives = obj,
        lessons = lessons.mapIndexed { i, l ->
            Lesson("${id}_l${i + 1}", id, l.first, if (i == 0) LessonType.VIDEO else LessonType.READING, l.second, l.third, if (i == 0) VIDEO_URL else null)
        },
        quizzes = listOf(
            Quiz("${id}_quiz", id, "$title quiz", quiz.mapIndexed { i, x -> Question("${id}_q${i + 1}", x.t, x.o, x.c, x.e) })
        ),
        exercises = listOf(
            CodingExercise("${id}_ex1", id, ex.title, ex.desc, ex.lang, ex.starter, ex.tests.map { TestCase(it.first, it.second) })
        )
    )

    val courses: List<Course> = listOf(
        course(
            "html", "HTML Fundamentals", "web", "i1", Level.BEGINNER, 6.0, 0.0, 4.8, 18420, 0xFFF97316, 0xFFEA580C, "html",
            "Learn the language that structures every web page, from headings and links to forms and semantic layout.",
            listOf("Write valid HTML documents", "Use semantic elements", "Build accessible forms"),
            listOf(
                Triple("What is HTML?", 10, "HTML (HyperText Markup Language) describes the structure of a web page using elements such as headings, paragraphs and links."),
                Triple("Anatomy of a page", 8, "Every page has a doctype, an html element, a head and a body.\n```\n<!DOCTYPE html>\n<html lang='en'>\n  <head><title>My page</title></head>\n  <body><h1>Hello</h1></body>\n</html>\n```"),
                Triple("Semantic elements and forms", 12, "Use nav, main, section and footer to give meaning to your layout. Forms collect input with label, input and button elements; always connect each label to its input.")
            ),
            listOf(
                q("Which tag creates the largest heading?", listOf("<h1>", "<h6>", "<head>", "<title>"), 0, "h1 is the top-level heading."),
                q("Which attribute provides alternative text for an image?", listOf("src", "title", "alt", "href"), 2, "alt is read by screen readers and shown if the image fails to load."),
                q("Which element marks primary navigation links?", listOf("<nav>", "<span>", "<div>", "<aside>"), 0, "nav is a semantic landmark for navigation.")
            ),
            Ex("Wrap text in a heading", "Read one line of text and print it wrapped in an h1 element, for example <h1>Hello Web</h1>.", "javascript",
                "const lines = require('fs').readFileSync(0, 'utf8').split('\\n');\nconst text = lines[0].trim();\n// Print the text wrapped in an <h1> element\n",
                listOf("Hello Web" to "<h1>Hello Web</h1>", "CodeLearn" to "<h1>CodeLearn</h1>"))
        ),
        course(
            "css", "CSS Styling and Layout", "web", "i1", Level.BEGINNER, 8.0, 0.0, 4.7, 15210, 0xFF0EA5E9, 0xFF2563EB, "css",
            "Style modern, responsive pages with the box model, Flexbox and Grid.",
            listOf("Apply selectors and the cascade", "Lay out pages with Flexbox", "Make designs responsive"),
            listOf(
                Triple("How CSS works", 10, "CSS rules select elements and set properties. The cascade decides which rule wins when several match."),
                Triple("The box model", 9, "Every element is a box: content, padding, border and margin.\n```\n.card {\n  padding: 16px;\n  border: 1px solid #cbd5e1;\n  margin: 8px;\n}\n```"),
                Triple("Flexbox basics", 12, "Set display: flex on a container, then use justify-content and align-items to arrange children in one dimension.")
            ),
            listOf(
                q("Which property changes the text color?", listOf("font-color", "text-style", "color", "fg"), 2, "color sets the foreground text color."),
                q("Which layout module arranges items in one dimension?", listOf("Float", "Flexbox", "Table", "Marquee"), 1, "Flexbox is built for one-dimensional layout."),
                q("The box model consists of...", listOf("only margin", "content, padding, border, margin", "width only", "color and font"), 1, "These four layers make up every element box.")
            ),
            Ex("Hex to RGB", "Read a hex color such as #2563EB and print it as rgb(r, g, b), for example rgb(37, 99, 235).", "javascript",
                "const lines = require('fs').readFileSync(0, 'utf8').split('\\n');\nconst hex = lines[0].trim();\n// Convert the hex color to rgb(r, g, b)\n",
                listOf("#2563EB" to "rgb(37, 99, 235)", "#000000" to "rgb(0, 0, 0)"))
        ),
        course(
            "js", "JavaScript Essentials", "web", "i1", Level.BEGINNER, 14.0, 19.99, 4.8, 32100, 0xFFFACC15, 0xFFF59E0B, "js",
            "Master variables, functions, arrays and asynchronous code in the world's most used language.",
            listOf("Use variables, functions and arrays", "Handle events and asynchronous code", "Write clean modern JavaScript"),
            listOf(
                Triple("Welcome to JavaScript", 11, "JavaScript runs in every browser and on servers with Node.js. You will write your first program in minutes."),
                Triple("Variables and functions", 12, "Use const by default and let when a value changes.\n```\nconst greet = (name) => 'Hello ' + name;\nconsole.log(greet('World'));\n```"),
                Triple("Arrays and loops", 14, "Arrays store ordered values. Methods like map, filter and reduce transform them without manual loops.")
            ),
            listOf(
                q("Which keyword declares a block-scoped variable?", listOf("var", "let", "define", "dim"), 1, "let and const are block scoped; var is function scoped."),
                q("What does === compare?", listOf("Value only", "Type only", "Value and type", "Reference only"), 2, "Strict equality checks both value and type."),
                q("Which method adds an item to the end of an array?", listOf("pop", "shift", "push", "slice"), 2, "push appends to the end.")
            ),
            Ex("Sum the numbers", "Read one line of space separated integers and print their sum.", "javascript",
                "const lines = require('fs').readFileSync(0, 'utf8').split('\\n');\nconst nums = lines[0].trim().split(' ').map(Number);\n// Print the sum of nums\n",
                listOf("1 2 3" to "6", "10 20" to "30"))
        ),
        course(
            "python", "Python for Beginners", "prog", "i2", Level.BEGINNER, 12.0, 14.99, 4.9, 48990, 0xFF2563EB, 0xFF16A34A, "python",
            "A friendly introduction to Python: syntax, data structures, functions and problem solving.",
            listOf("Write Python programs from scratch", "Use lists, dicts and tuples", "Solve problems with functions"),
            listOf(
                Triple("Hello, Python", 9, "Python is known for readable syntax. Install it, open a REPL and run your first line."),
                Triple("Data structures", 13, "Lists are mutable, tuples are not, and dicts map keys to values.\n```\nscores = {'Ana': 90, 'Sok': 85}\nfor name, s in scores.items():\n    print(name, s)\n```"),
                Triple("Functions and modules", 12, "Functions package reusable logic. Use def, return values, and import modules from the standard library.")
            ),
            listOf(
                q("Which symbol starts a single-line comment?", listOf("//", "#", "--", "/*"), 1, "Python comments start with #."),
                q("Which built-in type is immutable?", listOf("list", "dict", "set", "tuple"), 3, "Tuples cannot be changed after creation."),
                q("What does len('abc') return?", listOf("2", "3", "4", "Error"), 1, "The string has three characters.")
            ),
            Ex("Reverse a string", "Read one line and print it reversed.", "python",
                "text = input()\n# Print the reversed text\n",
                listOf("hello" to "olleh", "CodeLearn" to "nraeLedoC"))
        ),
        course(
            "java", "Java Programming", "prog", "i3", Level.INTERMEDIATE, 20.0, 24.99, 4.6, 21400, 0xFFDC2626, 0xFFEA580C, "java",
            "Object-oriented programming with Java: classes, collections, exceptions and more.",
            listOf("Model problems with classes", "Use collections and generics", "Handle exceptions"),
            listOf(
                Triple("Java at a glance", 12, "Java compiles to bytecode that runs on the JVM, so the same program runs on many platforms."),
                Triple("Classes and objects", 15, "A class is a blueprint, an object is an instance.\n```\nclass Student {\n  String name;\n  Student(String name) { this.name = name; }\n}\n```"),
                Triple("Collections", 14, "ArrayList, HashMap and HashSet cover most everyday needs. Prefer interfaces such as List and Map in declarations.")
            ),
            listOf(
                q("Which keyword creates an object?", listOf("make", "create", "new", "alloc"), 2, "new allocates and initializes an object."),
                q("Which is the program entry point?", listOf("void start()", "public static void main(String[] args)", "static int main()", "public main()"), 1, "The JVM looks for this exact signature."),
                q("Which of these is a primitive type?", listOf("String", "Integer", "List", "int"), 3, "int is primitive; the others are reference types.")
            ),
            Ex("Factorial", "Read an integer n and print n! (factorial).", "java",
                "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        // Print n factorial\n    }\n}\n",
                listOf("5" to "120", "7" to "5040"))
        ),
        course(
            "kotlin", "Kotlin Fundamentals", "prog", "i3", Level.BEGINNER, 10.0, 17.99, 4.7, 9800, 0xFF7C3AED, 0xFFDB2777, "kotlin",
            "Learn the modern, concise language behind Android development.",
            listOf("Use val, var and null safety", "Write functions and lambdas", "Work with collections"),
            listOf(
                Triple("Why Kotlin?", 9, "Kotlin is concise, safe and fully interoperable with Java. It is Google's preferred language for Android."),
                Triple("Null safety", 11, "Types are non-null by default. Add ? to allow null and use ?. and ?: to handle it.\n```\nval name: String? = null\nprintln(name?.length ?: 0)\n```"),
                Triple("Collections and lambdas", 13, "map, filter and fold let you transform lists in a single readable expression.")
            ),
            listOf(
                q("Which keyword declares a read-only variable?", listOf("var", "val", "let", "const var"), 1, "val cannot be reassigned."),
                q("How do you declare a nullable String?", listOf("String!", "?String", "String?", "Nullable<String>"), 2, "A trailing ? makes the type nullable."),
                q("Which function prints a line?", listOf("echo", "println", "print_line", "console.log"), 1, "println prints and adds a newline.")
            ),
            Ex("Even or odd", "Read an integer and print even or odd.", "kotlin",
                "fun main() {\n    val n = readLine()!!.trim().toInt()\n    // Print \"even\" or \"odd\"\n}\n",
                listOf("7" to "odd", "10" to "even"))
        ),
        course(
            "php", "PHP and MySQL Basics", "web", "i2", Level.BEGINNER, 11.0, 14.99, 4.4, 8700, 0xFF6366F1, 0xFF4338CA, "php",
            "Build dynamic server-side pages with PHP and connect them to a database.",
            listOf("Write PHP scripts", "Process form data safely", "Query a database"),
            listOf(
                Triple("Server-side basics", 10, "PHP runs on the server and sends HTML to the browser. Variables start with a dollar sign."),
                Triple("Forms and requests", 12, "Form data arrives in \$_GET and \$_POST. Always validate and escape user input before using it."),
                Triple("Talking to MySQL", 14, "Use PDO with prepared statements to prevent SQL injection.")
            ),
            listOf(
                q("PHP variables start with which character?", listOf("@", "#", "\$", "%"), 2, "Every PHP variable begins with a dollar sign."),
                q("Which construct outputs text?", listOf("say", "echo", "write_out", "show"), 1, "echo prints one or more strings."),
                q("Which superglobal holds POST form data?", listOf("\$_GET", "\$_FILES", "\$_ENV", "\$_POST"), 3, "\$_POST contains data sent with the POST method.")
            ),
            Ex("Count vowels", "Read a word and print how many vowels (a, e, i, o, u) it contains.", "php",
                "<?php\n\$line = trim(fgets(STDIN));\n// Print the number of vowels\n",
                listOf("hello" to "2", "education" to "5"))
        ),
        course(
            "laravel", "Laravel: Build Web Apps", "web", "i2", Level.INTERMEDIATE, 16.0, 29.99, 4.7, 7600, 0xFFEF4444, 0xFFB91C1C, "laravel",
            "Create full-stack applications with routing, Blade templates, Eloquent ORM and authentication.",
            listOf("Structure a Laravel project", "Use Eloquent models", "Build authenticated apps"),
            listOf(
                Triple("Meet Laravel", 11, "Laravel is a PHP framework with an expressive syntax and a rich ecosystem. Artisan is its command line tool."),
                Triple("Routing and Blade", 13, "Routes live in routes/web.php and return views rendered by the Blade template engine."),
                Triple("Eloquent ORM", 15, "Eloquent maps database tables to PHP classes so you can query with readable methods.")
            ),
            listOf(
                q("What is Laravel's command line tool called?", listOf("artisan", "composer-run", "ng", "rails"), 0, "php artisan runs Laravel commands."),
                q("Which template engine does Laravel use?", listOf("Twig", "Blade", "Jinja", "Pug"), 1, "Blade templates end with .blade.php."),
                q("Where are web routes defined?", listOf("app/Web.php", "config/routes.php", "routes/web.php", "public/index.html"), 2, "routes/web.php holds browser routes.")
            ),
            Ex("Make a URL slug", "Read a title and print a slug: lowercase with spaces replaced by dashes.", "php",
                "<?php\n\$title = trim(fgets(STDIN));\n// Print the slug\n",
                listOf("Hello World From Laravel" to "hello-world-from-laravel", "Global CodeLearn" to "global-codelearn"))
        ),
        course(
            "react", "React: Modern UI", "web", "i1", Level.INTERMEDIATE, 15.0, 24.99, 4.8, 26500, 0xFF06B6D4, 0xFF0E7490, "react",
            "Build interactive interfaces with components, props, state and hooks.",
            listOf("Compose UIs from components", "Manage state with hooks", "Fetch and show data"),
            listOf(
                Triple("Thinking in components", 10, "React builds UIs from small, reusable components that describe what the screen should look like."),
                Triple("State and props", 13, "Props flow down, state lives inside a component.\n```\nconst [count, setCount] = useState(0);\n```"),
                Triple("Effects and data", 14, "useEffect runs side effects such as data fetching after render. Always list its dependencies.")
            ),
            listOf(
                q("Which hook stores component state?", listOf("useFetch", "useState", "useStore", "useVar"), 1, "useState returns the value and a setter."),
                q("What does JSX stand for?", listOf("JavaScript XML", "Java Syntax Extension", "JSON XML", "JavaScript Extra"), 0, "JSX is an XML-like syntax extension for JavaScript."),
                q("How is data passed to a child component?", listOf("cookies", "props", "globals", "imports"), 1, "Props are the inputs to a component.")
            ),
            Ex("Counter reducer", "Read actions separated by spaces (inc or dec) and print the final counter value starting at 0.", "javascript",
                "const lines = require('fs').readFileSync(0, 'utf8').split('\\n');\nconst actions = lines[0].trim().split(' ');\n// Print the final counter value\n",
                listOf("inc inc dec inc" to "2", "dec dec" to "-2"))
        ),
        course(
            "cpp", "C++ Programming", "prog", "i5", Level.INTERMEDIATE, 22.0, 24.99, 4.6, 14900, 0xFF1D4ED8, 0xFF1E293B, "cpp",
            "Understand memory, pointers and the standard library with modern C++.",
            listOf("Write efficient C++ code", "Understand pointers and references", "Use the STL"),
            listOf(
                Triple("Getting started with C++", 12, "C++ is compiled to native code, giving you speed and control. Start with iostream and main."),
                Triple("Pointers and references", 16, "A pointer stores a memory address; a reference is an alias for an existing variable."),
                Triple("The STL", 15, "vector, map and algorithms like sort save you from writing common code yourself.")
            ),
            listOf(
                q("Which header provides cout?", listOf("<stdio>", "<iostream>", "<cout>", "<string>"), 1, "iostream declares cin and cout."),
                q("What does a pointer store?", listOf("A string", "A memory address", "A function name", "A file"), 1, "Pointers hold addresses."),
                q("Which operator releases memory created with new?", listOf("free", "remove", "delete", "drop"), 2, "delete frees memory allocated with new.")
            ),
            Ex("Largest of three", "Read three integers and print the largest.", "cpp",
                "#include <iostream>\nusing namespace std;\n\nint main() {\n    int a, b, c;\n    cin >> a >> b >> c;\n    // Print the largest of the three numbers\n    return 0;\n}\n",
                listOf("3 9 4" to "9", "-1 -5 -3" to "-1"))
        ),
        course(
            "sql", "SQL for Data", "data", "i2", Level.BEGINNER, 9.0, 0.0, 4.8, 30300, 0xFF0D9488, 0xFF0F766E, "sql",
            "Query, filter and summarize data with SQL.",
            listOf("Write SELECT queries", "Filter and sort results", "Aggregate with GROUP BY"),
            listOf(
                Triple("What is SQL?", 8, "SQL is the standard language for talking to relational databases."),
                Triple("SELECT and WHERE", 11, "SELECT chooses columns, WHERE filters rows.\n```\nSELECT name, score FROM students WHERE score > 80;\n```"),
                Triple("Aggregates", 12, "COUNT, SUM, AVG, MIN and MAX summarize many rows into one value; GROUP BY does it per group.")
            ),
            listOf(
                q("Which clause filters rows?", listOf("ORDER BY", "WHERE", "GROUP", "INTO"), 1, "WHERE keeps only rows that match."),
                q("Which statement adds rows to a table?", listOf("APPEND", "ADD ROW", "INSERT", "PUT"), 2, "INSERT INTO adds rows."),
                q("Which function counts rows?", listOf("SUM", "COUNT", "TOTAL", "LEN"), 1, "COUNT(*) counts rows.")
            ),
            Ex("Top scorer", "The table students(name, score) is created for you. Select the name and score of the student with the highest score.", "sql",
                "CREATE TABLE students (name TEXT, score INTEGER);\nINSERT INTO students VALUES ('Alice', 88), ('Bob', 95), ('Cara', 79);\n-- Select the name and score of the top scorer\n",
                listOf("" to "Bob|95"))
        ),
        course(
            "dbms", "Database Management", "data", "i2", Level.INTERMEDIATE, 13.0, 19.99, 4.5, 11200, 0xFF475569, 0xFF0F172A, "dbms",
            "Design reliable databases: keys, normalization, indexes and transactions.",
            listOf("Design normalized schemas", "Use keys and indexes", "Understand transactions"),
            listOf(
                Triple("Relational design", 12, "Tables, rows, columns and keys form the relational model. Every table needs a primary key."),
                Triple("Normalization", 13, "Normalization removes redundancy so each fact is stored once, preventing update anomalies."),
                Triple("Transactions and ACID", 14, "A transaction groups operations that must all succeed or all fail: Atomicity, Consistency, Isolation, Durability.")
            ),
            listOf(
                q("A primary key must be...", listOf("Optional", "Unique and not null", "Text only", "Repeated"), 1, "It uniquely identifies each row."),
                q("Normalization mainly reduces...", listOf("Security", "Indexes", "Redundancy", "Tables to one"), 2, "Less redundancy means fewer anomalies."),
                q("In ACID, the letter I stands for...", listOf("Indexing", "Integration", "Inheritance", "Isolation"), 3, "Isolation keeps concurrent transactions from interfering.")
            ),
            Ex("Large orders", "The table orders(id, amount) is created for you. Print how many orders have an amount greater than 50.", "sql",
                "CREATE TABLE orders (id INTEGER PRIMARY KEY, amount INTEGER);\nINSERT INTO orders (amount) VALUES (10), (60), (70), (20), (80);\n-- Count the orders with amount greater than 50\n",
                listOf("" to "3"))
        ),
        course(
            "android", "Android Development with Kotlin", "mobile", "i3", Level.ADVANCED, 24.0, 34.99, 4.8, 12800, 0xFF16A34A, 0xFF065F46, "android",
            "Build modern Android apps with Jetpack Compose, MVVM, Room and Firebase.",
            listOf("Build UIs with Jetpack Compose", "Apply MVVM and clean architecture", "Persist and sync data"),
            listOf(
                Triple("The Android toolchain", 12, "Android Studio, Gradle and the emulator are the core of your workflow."),
                Triple("Jetpack Compose", 16, "Compose describes UI with Kotlin functions marked @Composable; state changes trigger recomposition."),
                Triple("Architecture", 15, "A ViewModel holds UI state, a repository hides data sources, and the UI observes state flows.")
            ),
            listOf(
                q("Which UI toolkit does this app use?", listOf("Swing", "JavaFX", "Jetpack Compose", "Tkinter"), 2, "Compose is Android's modern declarative UI toolkit."),
                q("Which file declares components and permissions?", listOf("build.gradle", "AndroidManifest.xml", "strings.xml", "proguard.txt"), 1, "The manifest describes the app to the system."),
                q("A ViewModel survives...", listOf("nothing", "configuration changes", "app updates", "device reboots"), 1, "It outlives rotation and similar changes.")
            ),
            Ex("Completion percent", "Read two integers: lessons done and total lessons. Print the completion percentage rounded down to an integer.", "kotlin",
                "fun main() {\n    val (done, total) = readLine()!!.trim().split(\" \").map { it.toInt() }\n    // Print the completion percentage (rounded down)\n}\n",
                listOf("3 4" to "75", "1 3" to "33"))
        ),
        course(
            "uiux", "UI/UX Design Foundations", "design", "i4", Level.BEGINNER, 10.0, 19.99, 4.7, 16400, 0xFFDB2777, 0xFF7C3AED, "uiux",
            "Design usable, accessible interfaces: research, wireframes, visual hierarchy and prototyping.",
            listOf("Run simple user research", "Create wireframes and prototypes", "Apply accessibility guidelines"),
            listOf(
                Triple("What is UX?", 9, "User experience design is about how a product feels and works, not just how it looks."),
                Triple("Layout and spacing", 11, "Use a consistent spacing scale such as an 8-point grid, and group related items with proximity."),
                Triple("Accessible color", 10, "WCAG AA asks for a contrast ratio of at least 4.5:1 for normal text. Never rely on color alone to convey meaning.")
            ),
            listOf(
                q("Minimum WCAG AA contrast ratio for normal text?", listOf("1.1:1", "2:1", "4.5:1", "10:1"), 2, "4.5:1 is the AA requirement for normal text."),
                q("A wireframe is...", listOf("a final design", "a low-fidelity layout sketch", "a database", "a font"), 1, "Wireframes show structure before visual design."),
                q("Which principle groups related items?", listOf("Latency", "Entropy", "Proximity", "Recursion"), 2, "Items close together are perceived as related.")
            ),
            Ex("Snap to the 8-point grid", "Read a pixel value and print the nearest multiple of 8.", "python",
                "n = int(input())\n# Print the nearest multiple of 8\n",
                listOf("13" to "16", "30" to "32"))
        ),
        course(
            "cs", "Computer Science Foundations", "cs", "i5", Level.BEGINNER, 18.0, 0.0, 4.9, 35700, 0xFF334155, 0xFF2563EB, "cs",
            "Core ideas every developer should know: binary, data structures, algorithms and complexity.",
            listOf("Convert between number systems", "Choose the right data structure", "Reason about algorithm efficiency"),
            listOf(
                Triple("How computers think", 12, "Computers store everything as bits. Eight bits make a byte, and binary numbers use powers of two."),
                Triple("Data structures", 15, "Stacks are last-in first-out, queues are first-in first-out, and hash tables give near constant-time lookups."),
                Triple("Algorithms and Big-O", 16, "Big-O describes how running time grows with input size. Binary search is O(log n); scanning a list is O(n).")
            ),
            listOf(
                q("Binary 101 equals which decimal number?", listOf("3", "5", "6", "7"), 1, "1*4 + 0*2 + 1*1 = 5."),
                q("Which structure is last-in first-out?", listOf("Queue", "Array", "Stack", "Graph"), 2, "A stack pops the most recent item first."),
                q("What is the complexity of binary search?", listOf("O(n)", "O(n^2)", "O(1)", "O(log n)"), 3, "It halves the search space each step.")
            ),
            Ex("Decimal to binary", "Read a non-negative integer and print its binary representation.", "python",
                "n = int(input())\n# Print n in binary (no prefix)\n",
                listOf("10" to "1010", "255" to "11111111"))
        )
    )

    fun course(id: String): Course? = courses.firstOrNull { it.id == id }
    fun lesson(id: String): Lesson? = courses.flatMap { it.lessons }.firstOrNull { it.id == id }
    fun quiz(id: String): Quiz? = courses.flatMap { it.quizzes }.firstOrNull { it.id == id }
    fun exercise(id: String): CodingExercise? = courses.flatMap { it.exercises }.firstOrNull { it.id == id }
    fun instructor(id: String): Instructor? = instructors.firstOrNull { it.id == id }
    fun category(id: String): Category? = categories.firstOrNull { it.id == id }
}
