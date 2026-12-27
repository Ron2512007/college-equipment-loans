<div dir="rtl">

# תיעוד המערכת

[1. איפה כל שלב](#stages) · [2. תרשים ישויות וסקריפטים](#erd) · [3. מבנה השרת](#server) · [4. נקודות קצה](#api) · [5. טבלת הרשאות](#security) · [6. טבלת עקיבות](#requirements) · [7. בדיקות](#tests) · [8. מסכי הלקוח](#screens) · [9. מה לא כלול](#limits)

**מה נדרש לבדיקה ואיפה זה נמצא:**

| # | נדרש | איפה |
|---|---|---|
| 1 | תרשים ישויות (Schema) של מסד הנתונים | [פרק 2](#erd) |
| 2 | רשימת נקודות קצה | [פרק 4](#api) |
| 3 | טבלת הרשאות | [פרק 5](#security) |
| 4 | סקריפטים למבנה מסד הנתונים, עם נתוני דמה (Mock Data) | [`1-schema.sql`](../database/1-schema.sql), [`2-mock-data.sql`](../database/2-mock-data.sql), הסבר ב[פרק 2](#sql) |
| 5 | טבלת עקיבות | [פרק 6](#requirements) |

<a id="stages"></a>
## 1. איפה כל שלב

| שלב | מה נבנה | איפה |
|---|---|---|
| 1. ERD | תרשים של 8 ישויות עם הסבר לכל קשר, זהה למחלקות `@Entity` | [פרק 2](#erd) |
| 2–3. פרויקט וישויות | תלויות Spring Data JPA, Lombok ו-DevTools. השרת יוצר את הטבלאות מהמחלקות, ויש גם [סקריפטים](#sql) שיוצרים אותן בלי השרת | [`pom.xml`](../server/pom.xml), [`entity`](../server/src/main/java/com/college/loans/entity) |
| 4. שכבות | Repository, Service ו-Controller לכל נושא. הכללים בשירותים, והתשובות הן מחלקות DTO. לכל נקודת קצה יש בקשה ב-[Postman](../postman) | [`repository`](../server/src/main/java/com/college/loans/repository), [`service`](../server/src/main/java/com/college/loans/service), [`controller`](../server/src/main/java/com/college/loans/controller), [`dto`](../server/src/main/java/com/college/loans/dto) |
| 5. אבטחה | Spring Security, סיסמאות מוצפנות ב-BCrypt, תפקידים. המשתמש נלקח מההתחברות ולא מהבקשה | [`SecurityConfig`](../server/src/main/java/com/college/loans/config/SecurityConfig.java), [`security`](../server/src/main/java/com/college/loans/security) |
| 6. לקוח | אפליקציית React נפרדת עם מסך התחברות, הרשמה, מסך סטודנט ומסך מחסן. צילומי מסך ב[פרק 8](#screens) | [`client/src`](../client/src) |
| 7. מאגר | README, תיעוד, אוסף Postman. סיסמת מסד הנתונים לא נמצאת במאגר | [README](../README.md), [`postman`](../postman) |

<a id="erd"></a>
## 2. תרשים ישויות (Schema, ERD)

</div>

```mermaid
erDiagram
    users ||--o| students : "has account"
    categories ||--o{ items : contains
    students ||--o{ loans : books
    items ||--o{ loans : "is booked in"
    users |o--o{ loans : "hands over"
    loans ||--o| returns : "ends with"
    users ||--o{ returns : records
    loans ||--o{ notifications : "sends"

    users {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        enum role
    }
    students {
        bigint id PK
        bigint user_id FK, UK
        varchar national_id UK
        boolean blocked
        datetime created_at
    }
    categories {
        bigint id PK
        varchar name UK
    }
    items {
        bigint id PK
        varchar barcode UK
        varchar name
        bigint category_id FK
        enum status
        datetime created_at
    }
    loans {
        bigint id PK
        bigint student_id FK
        bigint item_id FK
        date pickup_date
        date return_date
        enum status
        datetime picked_up_at
        bigint picked_up_by FK
        datetime returned_at
        datetime created_at
        bigint version
    }
    returns {
        bigint loan_id PK, FK
        enum item_condition
        varchar description
        varchar photo_url
        bigint recorded_by FK
        datetime recorded_at
    }
    notifications {
        bigint id PK
        bigint loan_id FK
        enum notify_type
        varchar message
        datetime created_at
    }
    audit_log {
        bigint id PK
        varchar table_name
        bigint record_id
        varchar action
        varchar details
        varchar performed_by
        datetime logged_at
    }
```

<div dir="rtl">

| קשר | סוג | הסבר |
|---|---|---|
| `users` – `students` | 1:1 | לכל סטודנט חשבון אחד. לעובדי המחסן יש חשבון בלבד, ולכן השם והדוא"ל נשמרים רק ב-`users` |
| `categories` – `items` | 1:N | פריט שייך לקטגוריה אחת, ובקטגוריה יש הרבה פריטים |
| `students` – `loans` | 1:N | לסטודנט הרבה השאלות לאורך הזמן, ולכל השאלה סטודנט אחד |
| `items` – `loans` | 1:N | פריט מושאל פעמים רבות. שתי השאלות פעילות של אותו פריט לא יכולות לחפוף |
| `users` – `loans` | 1:N, לא חובה | `picked_up_by` הוא המנהל שמסר את הפריט. ריק עד המסירה |
| `loans` – `returns` | 1:1 | `loan_id` הוא גם המפתח הראשי וגם המפתח הזר, ולכן אין שתי החזרות לאותה השאלה |
| `users` – `returns` | 1:N | המנהל שרשם את ההחזרה |
| `loans` – `notifications` | 1:N | כל הודעה שייכת להשאלה, ודרכה לסטודנט |
| `audit_log` | בלי קשר | בכוונה בלי מפתח זר, כדי שההיסטוריה לא תהיה תלויה בשורות שהיא מתארת |

`students` ו-`items` יחד יוצרים קשר N:M דרך `loans`, שהיא ישות עם נתונים משלה (תאריכים, מצב, מנהל).

**ערכים קבועים**

| שדה | ערכים |
|---|---|
| `role` | `STUDENT`, `WAREHOUSE_MANAGER`, `ADMIN` |
| `items.status` | `OK` תקין, `IN_INSPECTION` בבדיקה, `RETIRED` הוצא משימוש |
| `loans.status` | `AWAITING_PICKUP` ממתינה לאיסוף, `ON_LOAN` מושאל, `RETURNED` הוחזר, `CANCELLED_NOT_COLLECTED` בוטלה |
| `returns.item_condition` | `OK` תקין, `MINOR_DEFECT` פגם קל, `DAMAGED` נזק, `MISSING_ACCESSORY` חסר אביזר |
| `notify_type` | `REMINDER` תזכורת, `OVERDUE` איחור, `CANCELLED` ביטול, `RETURN_RECEIPT` אישור החזרה |

<a id="sql"></a>
**סקריפטים למסד הנתונים**

| סדר | קובץ | מה הוא עושה |
|---|---|---|
| 1 | [`database/1-schema.sql`](../database/1-schema.sql) | יוצר את מסד הנתונים `college_equipment`: 8 טבלאות, מפתחות, אינדקסים, 3 אילוצי `CHECK` ו-2 טריגרים |
| 2 | [`database/2-mock-data.sql`](../database/2-mock-data.sql) | ממלא את כל הטבלאות בנתוני דמה, ובסוף מציג כמה שורות יש בכל טבלה ואת כל ההשאלות |

**הסקריפט הראשון מוחק את הטבלאות הקיימות ב-`college_equipment` ויוצר אותן מחדש.** אפשר להריץ את שניהם שוב בכל זמן.

- **MySQL Workbench:** פותחים את הקובץ הראשון (File ← Open SQL Script), מריצים את כולו (סמל הברק), ואז עושים אותו דבר עם הקובץ השני.
- **מהטרמינל**, בתיקייה הראשית של הפרויקט:

</div>

```
mysql -u root -p -e "source database/1-schema.sql"
mysql -u root -p -e "source database/2-mock-data.sql"
```

<div dir="rtl">

התאריכים מחושבים לפי יום ההרצה, ולכן יש תמיד השאלה באיחור, החזרה למחר ואיסוף להיום. מה שמופיע בנתונים:

| טבלה | שורות | מה אפשר לראות |
|---|---|---|
| `users` | 12 | מנהל מחסן, מנהלת מערכת ו-10 סטודנטים |
| `students` | 10 | תמר פרידמן חסומה |
| `categories` | 9 | |
| `items` | 24 | `PRJ-001` בבדיקה, `OTH-002` הוצא משימוש, השאר תקינים |
| `loans` | 11 | כל המצבים: ממתינה לאיסוף, מושאל, הוחזר, בוטלה |
| `returns` | 2 | החזרה תקינה והחזרה עם נזק |
| `notifications` | 6 | תזכורת, איחור, ביטול ואישור החזרה |
| `audit_log` | 20 | ההיסטוריה של השורות האלה |

כדי לעבוד מול הנתונים האלה באתר, מפעילים את `start-server.cmd` (ולא את `start-server-demo.cmd`, שמוחק את הטבלאות וטוען נתונים משלו). המשתמשים והסיסמה מופיעים ב-[README](../README.md).

<a id="server"></a>
## 3. מבנה השרת

בקשה עוברת תמיד באותו מסלול:

</div>

```
Client -> Controller (@Valid DTO) -> Service (rules, @Transactional) -> Repository -> MySQL
                                        |
                                        +-> AuditService, NotificationService
```

<div dir="rtl">

- **Controller** מקבל בקשה, בודק את המבנה שלה ומחזיר קוד מתאים. אין בו כללים ואין SQL.
- **Service** מכיל את כל הכללים. כללי ההשאלה נמצאים ב-[`LoanService`](../server/src/main/java/com/college/loans/service/LoanService.java).
- **Repository** ניגש לנתונים דרך Spring Data JPA.
- [`GlobalExceptionHandler`](../server/src/main/java/com/college/loans/exception/GlobalExceptionHandler.java) הופך חריגות לקוד מתאים ולתשובה אחידה: `{"error": "הסבר בעברית"}`.

**שני סטודנטים מזמינים אותו פריט באותו רגע.** `LoanService.book` נועל את השורה של הסטודנט ושל הפריט עד סוף הפעולה, ולכן ההזמנה השנייה מחכה, רואה את הראשונה, ומקבלת 409.

**מסד הנתונים הוא רשת ביטחון ולא המקום של הכללים.** יש בו שלושה אילוצי `CHECK` פשוטים (סדר תאריכים, 7 ימים, תיאור חובה כשיש נזק), ושני טריגרים שחוסמים שינוי ומחיקה ב-`audit_log`.

**פעולות אוטומטיות** ([`DailyJobs`](../server/src/main/java/com/college/loans/service/DailyJobs.java)): תזכורות ואיחורים בכל יום ב-08:00, וביטול הזמנות שלא נאספו בימים א'–ה' ב-20:05. השרת צריך לפעול בשעות האלה.

<a id="api"></a>
## 4. נקודות קצה

| בקשה | מה היא עושה | דרישה | הצלחה | שגיאות |
|---|---|---|---|---|
| <code dir="ltr">POST /api/auth/login</code> | התחברות (טופס `email`, `password`) | N3 | 204 | 401 |
| <code dir="ltr">POST /api/auth/logout</code> | התנתקות | N3 | 204 | |
| <code dir="ltr">GET /api/auth/me</code> | מי מחובר. 204 כשאף אחד לא מחובר | N3 | 200, 204 | |
| <code dir="ltr">POST /api/auth/register</code> | הרשמת סטודנט, רק עם דוא"ל של המכללה | N3 | 201 | 400, 409 |
| <code dir="ltr">GET /api/categories</code> | רשימת קטגוריות | S1.1 | 200 | |
| <code dir="ltr">GET /api/items/available?from=&to=&categoryId=</code> | ציוד פנוי בטווח תאריכים | U1, S1.1 | 200 | 400 |
| <code dir="ltr">GET /api/items</code> | כל הקטלוג | U4 | 200 | |
| <code dir="ltr">POST /api/items</code> | הוספת פריט | U4 | 201 | 400, 404, 409 |
| <code dir="ltr">PUT /api/items/{id}</code> | עדכון פריט | U4 | 200 | 400, 404, 409 |
| <code dir="ltr">PATCH /api/items/{id}/status</code> | תקין, בבדיקה, הוצא משימוש | U4 | 200 | 400, 404 |
| <code dir="ltr">GET /api/loans?studentId=</code> | השאלות. סטודנט מקבל רק את שלו | U2, N3 | 200 | 403 |
| <code dir="ltr">POST /api/loans</code> | הזמנה | U1, U5, S1.2 | 201 | 400, 404, 409 |
| <code dir="ltr">POST /api/loans/pickup</code> | מסירה לפי ברקוד ותעודת זהות | U2, S2.1 | 200 | 400, 404, 409 |
| <code dir="ltr">POST /api/loans/{id}/return</code> | החזרה עם מצב הפריט | U2, S2.2, S2.3 | 200 | 400, 404, 409 |
| <code dir="ltr">POST /api/loans/cancel-uncollected</code> | ביטול הזמנות שלא נאספו | S1.3 | 200 | |
| <code dir="ltr">GET /api/notifications/mine</code> | ההודעות של הסטודנט המחובר | U3 | 200 | |
| <code dir="ltr">GET /api/notifications/due</code> | מי מחזיר מחר ומי באיחור | U3 | 200 | |
| <code dir="ltr">GET /api/students</code> | רשימת סטודנטים | U5 | 200 | |
| <code dir="ltr">PATCH /api/students/{id}/blocked</code> | חסימה ידנית והסרתה | U5 | 200 | 400, 404 |
| <code dir="ltr">GET /api/audit-log</code> | 200 הפעולות האחרונות | N3 | 200 | |

בכל בקשה שדורשת התחברות יכול לחזור גם 401 (לא מחובר) או 403 (אין הרשאה).

| קוד | מתי |
|---|---|
| 200 / 201 / 204 | הצליח / נוצר / הצליח בלי תוכן |
| 400 | הבקשה עצמה לא תקינה: תאריך שעבר, יותר מ-7 ימים, מצב לא מוכר, נזק בלי תיאור |
| 401 / 403 | לא מחובר / מחובר בלי הרשאה |
| 404 | הפריט, הסטודנט, ההשאלה או ההזמנה להיום לא נמצאו |
| 409 | הבקשה תקינה אבל מתנגשת עם המצב: פריט תפוס, ברקוד קיים, 3 פריטים, סטודנט חסום או מאחר |

<a id="security"></a>
## 5. טבלת הרשאות ואבטחה

| פעולה | אורח | סטודנט | מנהל מחסן | מנהל מערכת |
|---|---|---|---|---|
| הרשמה והתחברות | ✔ | ✔ | ✔ | ✔ |
| קטגוריות וציוד פנוי | | ✔ | ✔ | ✔ |
| הזמנת פריט | | ✔ לעצמו | | |
| צפייה בהשאלות | | ✔ רק שלו | ✔ | ✔ |
| ההודעות שלי | | ✔ | | |
| מסירה, החזרה, ביטול הזמנות | | | ✔ | ✔ |
| ניהול קטלוג | | | ✔ | ✔ |
| רשימת סטודנטים וחסימה | | | ✔ | ✔ |
| תזכורות ואיחורים | | | ✔ | ✔ |
| יומן פעולות | | | | ✔ |

- **אי אפשר להתחזות.** מזהה הסטודנט או המנהל לא נשלח בבקשה. השרת לוקח אותו מהמשתמש המחובר.
- **סיסמאות** נשמרות רק כ-hash של BCrypt.
- **הדפדפן** מתחבר פעם אחת ומקבל עוגיית session. כל פעולה שמשנה נתונים דורשת גם CSRF token.
- **Postman** שולח דוא"ל וסיסמה בכל בקשה (HTTP Basic), ולכן לא משתמש בעוגייה ולא צריך CSRF token.
- **הרשמה** יוצרת תמיד סטודנט. אי אפשר לבחור תפקיד.
- **סיסמת MySQL** נמצאת ב-`server/.env` או במשתנה סביבה, ולא במאגר.

<a id="requirements"></a>
## 6. טבלת עקיבות (Traceability)

כל דרישה, איפה היא ממומשת בקוד ואיך היא נבדקה. המספרים הם של בקשות Postman ב[פרק 7](#tests). העמודה "דרישה" ב[טבלת נקודות הקצה](#api) מקשרת גם בין כל נקודת קצה לדרישה שלה.

| דרישה | איפה ממומשת | איך נבדקה | מצב |
|---|---|---|---|
| U1 חיפוש ציוד פנוי והזמנה | `ItemService`, `LoanService.book`, `StudentPage` | `ApiTest.availableItems`, `ApiTest.book` · Postman 2, 6 | ✔ |
| U2 רישום מסירה והחזרה | `LoanService.pickup`, `LoanService.giveBack`, `DeskTab` | `ApiTest.pickupAndReturn` · Postman 11, 12, 15 | ✔ |
| U3 תזכורת יום לפני, והודעה בכל יום איחור | `NotificationService.sendDailyReminders`, `DailyJobs` | Postman 16, 32 | חלקי: ההודעה מוצגת במערכת, לא נשלח דוא"ל |
| U4 הוספה, עדכון והוצאה משימוש | `ItemService`, `CatalogTab` | `ApiTest.addItem`, `ApiTest.changeItemStatus` · Postman 3, 4, 5, 26, 27 | ✔ |
| U5 מאחר או חסום לא מזמין | `LoanService.checkStudentMayBook`, `StudentsTab` | `LoanServiceTest.rejectsBlockedStudent`, `LoanServiceTest.rejectsLateStudent` · Postman 10, 29, 30 | ✔ |
| S1.1 סינון לפי קטגוריה ותאריכים, רק פריט תקין ולא תפוס | `ItemRepository`, `ItemService` | `ApiTest.availableItems`, `LoanServiceTest.rejectsOverlap`, `BookingRaceTest` · Postman 2, 8 | ✔ |
| S1.2 עד 7 ימים, עד 3 פריטים, "ממתינה לאיסוף" | `LoanService.checkDates`, `LoanService.checkStudentMayBook` | `LoanServiceTest.allowsSevenDays`, `LoanServiceTest.rejectsEightDays`, `LoanServiceTest.rejectsFourthItem` · Postman 6, 7, 9 | ✔ |
| S1.3 ביטול הזמנה שלא נאספה והודעה | `LoanService.cancelUncollected`, `DailyJobs` | `LoanServiceTest.keepsTodaysBookingsBeforeClosing`, `LoanServiceTest.cancelsTodaysBookingsAfterClosing` · Postman 17 | ✔ |
| S2.1 ברקוד ותעודת זהות, רק הזמנה להיום, שמירת שעה ושם המנהל | `LoanService.pickup` | `LoanServiceTest.picksUp`, `LoanServiceTest.rejectsPickupWithoutBooking` · Postman 12, 13 | ✔ קורא ברקוד מקליד לשדה כמו מקלדת |
| S2.2 מצב מרשימה סגורה, תיאור חובה עד 500 תווים, תמונה לא חובה | `LoanService.giveBack`, `ReturnForm` | `LoanServiceTest.rejectsDamageWithoutDescription` · Postman 14 | חלקי: תמונה כקישור, בלי העלאת קובץ |
| S2.3 תקין חוזר למלאי מיד, אחרת לבדיקה, ואישור לסטודנט | `LoanService.giveBack`, `NotificationService` | `LoanServiceTest.returnsGoodItem`, `LoanServiceTest.returnsDamagedItem` · Postman 15 | ✔ |
| N1 95% מהחיפושים תוך 2 שניות עם 200 משתמשים | אינדקסים ב-`items` וב-`loans` | | לא נמדד תחת עומס |
| N2 זמינות 99.5% בשעות הפעילות | | | לא נמדד, תלוי בשרת של המכללה |
| N3 התחברות, הרשאות, HTTPS, יומן | `SecurityConfig`, `AuditService`, טריגרים | `ApiTest.notLoggedIn`, `ApiTest.studentPermissions`, `ApiTest.managerPermissions`, `ApiTest.browserLogin` · Postman 18–25, 28, 31, 33, 34 | חלקי: אין חיבור ל-SSO של המכללה ואין HTTPS בהרצה מקומית |

<a id="tests"></a>
## 7. בדיקות

**35 בדיקות אוטומטיות בשרת, כולן עוברות** (<code dir="ltr">mvnw.cmd test</code>):

| קבוצה | כמות | מה נבדק | תוצאה צפויה |
|---|---|---|---|
| [`LoanServiceTest`](../server/src/test/java/com/college/loans/service/LoanServiceTest.java) | 21 | כל כלל בנפרד, עם תאריך קבוע | |
| | | 7 ימים / 8 ימים | מתקבל / נדחה |
| | | פריט שלישי / רביעי | מתקבל / נדחה |
| | | תאריך שעבר, תאריכים הפוכים | נדחה |
| | | חפיפה, פריט בבדיקה, סטודנט חסום או מאחר | נדחה |
| | | החזרה תקינה / עם נזק | הפריט פנוי / עובר לבדיקה |
| | | נזק בלי תיאור, החזרה שנייה | נדחה |
| | | הזמנה של היום לפני 20:00 / אחרי | נשארת / מתבטלת |
| [`ApiTest`](../server/src/test/java/com/college/loans/api/ApiTest.java) | 13 | בקשות אמיתיות לשרת: קודים, הרשאות, התחברות, הרשמה | הקודים שבפרק 4 |
| [`BookingRaceTest`](../server/src/test/java/com/college/loans/api/BookingRaceTest.java) | 1 | 4 סטודנטים מזמינים את אותו פריט באותו רגע | בדיוק הזמנה אחת מצליחה |

**34 בקשות Postman** באוסף אחד, כל אחת עם בדיקה אוטומטית של הקוד. בתיקייה הראשונה 17 הבקשות מתרגיל ההשלמה:

| # | בקשה | קוד נדרש | קוד בפועל |
|---|---|---|---|
| 1 | רשימת קטגוריות | 200 | 200 |
| 2 | ציוד פנוי בטווח תאריכים | 200 | 200 |
| 3 | הוספת פריט | 201 | 201 |
| 4 | ברקוד קיים | 409 | 409 |
| 5 | מצב פריט לא חוקי | 400 | 400 |
| 6 | הזמנה תקינה | 201 | 201 |
| 7 | יותר מ-7 ימים | 400 | 400 |
| 8 | הזמנה חופפת | 409 | 409 |
| 9 | הזמנה רביעית | 409 | 409 |
| 10 | סטודנט חסום | 409 | 409 |
| 11 | ההשאלות של סטודנט אחד | 200 | 200 |
| 12 | מסירה תקינה | 200 | 200 |
| 13 | מסירה בלי הזמנה תואמת | 404 | 404 |
| 14 | נזק בלי תיאור | 400 | 400 |
| 15 | החזרה תקינה | 200 | 200 |
| 16 | תזכורות ואיחורים | 200 | 200 |
| 17 | ביטול הזמנות שלא נאספו | 200 | 200 |

בתיקייה השנייה שאר נקודות הקצה, ובדיקות שההרשאות באמת נאכפות:

| # | בקשה | קוד צפוי | קוד בפועל |
|---|---|---|---|
| 18 | מי מחובר, לפני התחברות | 204 | 204 |
| 19 | התחברות עם סיסמה שגויה | 401 | 401 |
| 20 | התחברות | 204 | 204 |
| 21 | מי מחובר, אחרי התחברות | 200 | 200 |
| 22 | התנתקות | 204 | 204 |
| 23 | בקשה בלי התחברות | 401 | 401 |
| 24 | הרשמת סטודנט | 201 | 201 |
| 25 | הרשמה עם דוא"ל שלא מהמכללה | 400 | 400 |
| 26 | כל הקטלוג | 200 | 200 |
| 27 | עדכון פריט | 200 | 200 |
| 28 | סטודנט מנסה להוסיף פריט | 403 | 403 |
| 29 | רשימת הסטודנטים | 200 | 200 |
| 30 | חסימת סטודנט | 200 | 200 |
| 31 | סטודנט מבקש השאלות של סטודנט אחר | 403 | 403 |
| 32 | ההודעות שלי | 200 | 200 |
| 33 | יומן הפעולות | 200 | 200 |
| 34 | מנהל מחסן מבקש את היומן | 403 | 403 |

צילומי מסך של הרצת האוסף כולו ב-Postman (49 בדיקות עברו, 0 נכשלו): [סיכום](../postman/run-screenshot-1-summary.jpg) · [בקשות 1–17](../postman/run-screenshot-2-requests-01-17.jpg) · [בקשות 18–34](../postman/run-screenshot-3-requests-18-34.jpg)

<a id="screens"></a>
## 8. מסכי הלקוח

**התחברות.** כל משתמש מתחבר עם החשבון שלו, והשרת מחליט איזה מסך הוא רואה.

![מסך התחברות](images/login.jpg)

**סטודנט: חיפוש והזמנה.** ציוד פנוי לפי תאריכים וקטגוריה (U1, S1.1, S1.2).

![חיפוש ציוד פנוי](images/student-search.jpg)

**סטודנט: ההשאלות וההודעות שלי.** כאן מופיעה תזכורת להחזרה מחר (U3, N3).

![ההשאלות וההודעות של הסטודנט](images/student-loans.jpg)

**מנהל מחסן: מסירה והחזרה.** כשבוחרים מצב לא תקין, התיאור הופך לשדה חובה (U2, S2.1, S2.2).

![מסירה והחזרה](images/manager-return.jpg)

**מנהל מחסן: תזכורות ואיחורים** (U3, S1.3).

![תזכורות ואיחורים](images/manager-reminders.jpg)

**מנהל מחסן: קטלוג** (U4).

![ניהול הקטלוג](images/manager-catalog.jpg)

<a id="limits"></a>
## 9. מה לא כלול

- התחברות ב-SSO של המכללה. במקומה יש חשבונות מקומיים עם סיסמה.
- שליחת דוא"ל. ההודעות נשמרות ומוצגות לסטודנט במסך שלו.
- העלאת קובץ תמונה בהחזרה. אפשר לשמור קישור.
- HTTPS. צריך להגדיר אותו בשרת שבו המערכת תותקן.
- מסך ליצירת חשבונות של עובדי מחסן ולהוספת קטגוריות. הם נוצרים עם נתוני ההדגמה.
- מחיקה או העברה לארכיון של יומן הפעולות אחרי 3 שנים. היומן נשמר בלי הגבלת זמן.

</div>
