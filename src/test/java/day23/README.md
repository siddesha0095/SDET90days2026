# Employee Stream Demo

## 📌 Overview
This project demonstrates the use of **Java Streams API** to process a list of `Employee` objects.  
It covers:
- Creating and populating an employee list
- Printing all employees
- Filtering employees based on salary
- Sorting employees by salary (ascending and descending)

The project is designed for learning and interview preparation, showcasing modern Java features like `stream()`, `filter()`, `toList()`, and `sorted()`.

---

## 🛠️ Technologies Used
- **Java 16+** (for `toList()` method)
- **Java Collections Framework**
- **Java Streams API**

---

## 📂 Project Structure
```
day23/
 ├── Runner.java       # Main class demonstrating stream operations
 ├── Employee.java     # Employee class with id, name, department, salary
```

---

## ▶️ How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/employee-stream-demo.git
   ```
2. Open the project in **Eclipse IDE**.
3. Ensure you are using **Java 16 or higher**.
4. Run `Runner.java` as a Java Application.

---

## 📖 Code Highlights

### 1. Filtering Employees
```java
List<Employee> empresult = emplist.stream()
                                  .filter(e -> e.getSalary() > 10000)
                                  .toList();
```
This filters employees with salary greater than 10,000.

---

### 2. Sorting Employees (Ascending)
```java
List<Employee> sortedEmpAsc = emplist.stream()
        .sorted((emp1, emp2) -> Double.compare(emp1.getSalary(), emp2.getSalary()))
        .collect(Collectors.toList());
```

### 3. Sorting Employees (Descending)
```java
List<Employee> sortedEmpDesc = emplist.stream()
        .sorted((emp1, emp2) -> Double.compare(emp2.getSalary(), emp1.getSalary()))
        .collect(Collectors.toList());
```

Or using Comparator API:
```java
List<Employee> sortedEmpDesc = emplist.stream()
        .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
        .collect(Collectors.toList());
```

---

## 📌 Example Output
```
All Employees:
Employee{id=1001, name='siddesha', dept='Dev', salary=100001.0}
Employee{id=1006, name='Ranju', dept='Industry', salary=9000.0}
...

Employees with salary > 10000:
Employee{id=1002, name='Navaneeth', dept='QA', salary=25000.0}
...

Sorted Employee List (by salary ascending):
Employee{id=1005, name='Mani', dept='IT', salary=8000.0}
Employee{id=1006, name='Ranju', dept='Industry', salary=9000.0}
...
```

---

## 📌 Notes
- Use **Java 16+** for `toList()`.  
- For Java 8–15, replace with:
  ```java
  .collect(Collectors.toList());
  ```
- This project is intended for **learning and interview practice**.

---

## 👨‍💻 Author
- **Siddesha**  
Passionate about making programming and automation accessible for beginners and rural students.
```

---
