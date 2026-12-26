ABC HOSPITAL MANAGEMENT SYSTEM  (JDK 17 or later)

Open a terminal inside this folder.

Build:  javac -d out ui/Main.java test/SystemTest.java
Run:    java -cp out ui.Main
Test:   java -cp out test.SystemTest

First run asks you to create the administrator account.
Try this order: add a doctor, register a patient, book an appointment,
create a bill, record a payment. Create RECEPTIONIST and DOCTOR accounts
under User Accounts.

Data is saved in the "data" folder, created from where you run the program.

Folders:  model (data classes), dao (file handling),
          service (rules), ui (menus), test (test cases)

Choices made where the project brief was silent or unclear:
- Laboratory and Pharmacy menus are not included (never defined).
- medical_records.txt has an extra symptoms field.
- doctors.txt and nurses.txt also store department and salary.
- Appointments are 30-minute slots.
- Menus use 0 to go back or log out.
- Extra classes: UserFileDAO, Validator, Hospital, Menu.

Educational project only. Do not use with real patient information.
Files in "data" are plain text and are not encrypted.
