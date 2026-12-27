<div dir="rtl">

# השאלת ציוד – מחסן המכללה

מערכת להשאלת ציוד לסטודנטים: סטודנט בודק מה פנוי בתאריכים שלו ומזמין, ומנהל המחסן רושם מסירה והחזרה, מטפל באיחורים ומנהל את הקטלוג.

| תיקייה | מה יש בה |
|---|---|
| [`server`](server) | שרת Java 21 ו-Spring Boot: REST API, JPA/Hibernate, Lombok, Spring Security |
| [`client`](client) | לקוח נפרד ב-React ו-Vite, בעברית |
| [`database`](database) | סקריפטים ל-MySQL: מבנה הטבלאות ונתוני דמה |
| [`postman`](postman) | אוסף בקשות לכל נקודות הקצה, עם בדיקה אוטומטית בכל בקשה |
| [`docs`](docs/documentation.md) | תרשים ERD, נקודות קצה, הרשאות, טבלת עקיבות, בדיקות וצילומי מסך |

## מה נדרש לבדיקה

| # | נדרש | איפה |
|---|---|---|
| 1 | תרשים ישויות (Schema) של מסד הנתונים | [תיעוד, פרק 2](docs/documentation.md#erd) |
| 2 | רשימת נקודות קצה | [תיעוד, פרק 4](docs/documentation.md#api) |
| 3 | טבלת הרשאות | [תיעוד, פרק 5](docs/documentation.md#security) |
| 4 | סקריפטים למבנה מסד הנתונים, עם נתוני דמה | [`database/1-schema.sql`](database/1-schema.sql) ואחריו [`database/2-mock-data.sql`](database/2-mock-data.sql) ([איך מריצים](docs/documentation.md#sql)) |
| 5 | טבלת עקיבות | [תיעוד, פרק 6](docs/documentation.md#requirements) |

## הפעלה

צריך: Java 21, MySQL 8 שפועל על המחשב, ו-Node.js גרסה 22.12 ומעלה.

1. לוחצים פעמיים על `start-server-demo.cmd`. אם אין עדיין סיסמה ל-MySQL, נפתח הקובץ `server/.env`. כותבים בו את הסיסמה אחרי <code dir="ltr">DB_PASSWORD=</code>, שומרים, ומפעילים שוב.
2. מחכים לשורה `Started LoansApplication`.
3. לוחצים פעמיים על `start-client.cmd`. הדפדפן נפתח בכתובת <http://localhost:5173>. אם השרת עדיין לא עלה, החלון מחכה לו.

שני החלונות צריכים להישאר פתוחים כל זמן שמשתמשים באתר.

- הקובץ `start-server-demo.cmd` מוחק בכל הפעלה את הטבלאות של `college_equipment` וטוען נתוני הדגמה חדשים, עם תאריכים יחסיים להיום.
- הקובץ `start-server.cmd` מפעיל בלי למחוק. משתמשים בו אחרי ההפעלה הראשונה, כדי לשמור על הנתונים.
- אם מוגדר ב-Windows משתנה סביבה בשם `DB_PASSWORD`, השרת משתמש בו ולא בקובץ <code dir="ltr">.env</code>.

הפעלה מהטרמינל, בלי הקבצים האלה:

</div>

```
cd server
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo

cd client
npm install
npm run dev
```

<div dir="rtl">

## משתמשי הדגמה

הסיסמה של כולם: `Demo2026!`. המשתמשים קיימים אחרי הפעלה עם `start-server-demo.cmd`, או אחרי הרצת הסקריפטים שבתיקייה `database`.

| דוא"ל | תפקיד | מה אפשר לבדוק |
|---|---|---|
| `warehouse@college.ac.il` | מנהל מחסן | מסירה, החזרה, קטלוג, סטודנטים, תזכורות |
| `admin@college.ac.il` | מנהלת מערכת | כל מה שמנהל המחסן עושה, וגם יומן הפעולות |
| `roi.gabay@student.college.ac.il` | סטודנט | אין לו השאלות, יכול להזמין |
| `noa.cohen@student.college.ac.il` | סטודנטית | מחזירה מחר, יש לה תזכורת |
| `itay.levi@student.college.ac.il` | סטודנט | באיחור, לא יכול להזמין |
| `shira.biton@student.college.ac.il` | סטודנטית | ההזמנה שלה מחכה לאיסוף היום: ברקוד `TAB-001`, ת"ז `200000058` |
| `ori.azulay@student.college.ac.il` | סטודנט | כבר יש לו 3 פריטים |
| `tamar.friedman@student.college.ac.il` | סטודנטית | חסומה |

סטודנט חדש יכול להירשם במסך ההרשמה, רק עם דוא"ל של המכללה.

## בדיקות

**בדיקות של השרת** (35, בלי צורך ב-MySQL):

</div>

```
cd server
mvnw.cmd test
```

<div dir="rtl">

**בדיקה עם Postman**: מפעילים את `start-server-demo.cmd`, מייבאים ל-Postman את הקובץ [`postman/equipment-loans.postman_collection.json`](postman/equipment-loans.postman_collection.json), ומריצים את כל האוסף לפי הסדר (Run collection). הכתובת `baseUrl` מוגדרת באוסף: `http://localhost:8081`.

בתיקייה הראשונה 17 הבקשות מתרגיל ההשלמה. כולן מחזירות את הקוד שנדרש בטבלה, ואין בקשה שהקוד שלה שונה. בתיקייה השנייה 17 בקשות נוספות לשאר נקודות הקצה ולהרשאות.

צילום מסך של הרצת האוסף כולו ב-Postman, 49 בדיקות עברו ו-0 נכשלו:

![סיכום ההרצה ב-Postman](postman/run-screenshot-1-summary.jpg)

![בקשות 1–17](postman/run-screenshot-2-requests-01-17.jpg)

![בקשות 18–34](postman/run-screenshot-3-requests-18-34.jpg)

פלט של הרצה נוספת (עם Newman, כלי ההרצה של Postman) נמצא ב-[`postman/run-result.txt`](postman/run-result.txt).

</div>
