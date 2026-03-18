package day23;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Runner class demonstrates basic usage of Java Streams with Employee objects.
 * 
 * Features shown:
 * 1. Creating and populating a list of Employee objects.
 * 2. Printing all employees.
 * 3. Filtering employees based on salary.
 * 4. Sorting employees by salary.
 * 
 * Author: Siddesha
 * Date: March 2026
 */
public class Runner {

    public static void main(String[] args) {
        
        // Create a sample Employee object
        Employee emp111 = new Employee(1001, "siddesha", "Dev", 100001.00);

        // Create an ArrayList to store Employee objects
        ArrayList<Employee> emplist = new ArrayList<>();

        // Add employees to the list
        emplist.add(emp111);
        emplist.add(new Employee(1006, "Ranju", "Industry", 9000));
        emplist.add(new Employee(1002, "Navaneeth", "QA", 25000));
        emplist.add(new Employee(1003, "Manosh", "Sci", 40000));
        emplist.add(new Employee(1004, "Kishore", "IT", 20000));
        emplist.add(new Employee(1005, "Mani", "IT", 8000));

        // Print all employees using enhanced for loop
        System.out.println("All Employees:");
        for (Employee employee : emplist) {
            System.out.println(employee);
        }

        // Alternative way: using forEach with lambda
        // emplist.forEach(e -> System.out.println(e));

        // Filter employees with salary greater than 10,000
        List<Employee> empresult = emplist.stream()
                                          .filter(e -> e.getSalary() > 10000)
                                          .toList();

        System.out.println("\nEmployees with salary > 10000:");
        for (Employee employee : empresult) {
            System.out.println(employee);
        }

        // Sort employees based on salary (ascending order)
        List<Employee> Sortedempresult = emplist.stream()
                .sorted((emp1, emp2) -> Double.compare(emp1.getSalary(), emp2.getSalary()))
                .collect(Collectors.toList());

        System.out.println("\nSorted Employee List (by salary ascending):");
        for (Employee employee : Sortedempresult) {
            System.out.println(employee);
        }
        
        
        
     // Sort employees based on salary (descending order)
        List<Employee> Sortededescendingmpresult = emplist.stream()
                .sorted((emp1, emp2) -> Double.compare(emp2.getSalary(), emp1.getSalary()))
                .collect(Collectors.toList());

        System.out.println("\nSorted Employee List (by salary descending):");
        for (Employee employee : Sortededescendingmpresult) {
            System.out.println(employee);
        }
    }
}