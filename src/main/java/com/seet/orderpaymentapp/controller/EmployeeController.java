package com.seet.orderpaymentapp.controller;

import com.seet.orderpaymentapp.entity.Employee;
import com.seet.orderpaymentapp.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private EmployeeService employeeService;
    public EmployeeController(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<String> saveEmployee(@RequestBody Employee employee){
        employeeService.saveEmployee(employee);
        return ResponseEntity.ok("Done");
    }

    @GetMapping("/{empId}")
    public Employee fetchEmployee(@PathVariable Long empId){

        return employeeService.fetchEmployee(empId)
                .orElseThrow(()-> new RuntimeException("Employee not found : "+empId));

    }

    @PutMapping("/{empId}")
    public Employee updateEmployee(@PathVariable Long empId,
                                   @RequestBody Employee employee){
        //employee.setId(empId);
       // return employeeService.saveEmployee(employee);
        return employeeService.updateEmployee(empId,employee);
    }

    @DeleteMapping("/{empId}")
    public void deleteEmployee(@PathVariable Long empId){
        employeeService.deleteEmployee(empId);

    }

    @PostMapping("/rollback")
    public Employee saveEmployeeandRollBack(@RequestBody Employee employee){
        return employeeService.saveEmployeeAndRollback(employee);

    }
//Hibernate create with persists
    @PostMapping("/create")
    public void createEmployee(@RequestBody Employee employee){
         employeeService.createEmployee(employee);

    }
    @PutMapping("/{empId}/rollback-test")
    public void rollbackTest(@PathVariable Long empId) {
        employeeService.updateEmployeeAndRollback(empId);
    }
    //Hibernate tetsing
    @PatchMapping("/{empId}")
    public void updateEmployeeWithoutSaveFn(@PathVariable Long empId){
        //employee.setId(empId);
        // return employeeService.saveEmployee(employee);
         employeeService.updateEmployeeWithoutSave(empId);
    }
    //hibernate merge testing
    @PatchMapping("/merge/{empId}")
    public void mergeEmployee(@PathVariable Long empId){
        employeeService.mergeEmployee( empId);
    }

    @GetMapping("/test-lazy/{id}")
    public String testLazy(@PathVariable Long id) {
        employeeService.lazyCallFetchEmployee(id);
        return "Check console logs";
    }
    @GetMapping("/test-n-plus-one")
    public String testNPlusOne() {
        employeeService.testingNPlusOne();
        return "Check console logs";
    }



    @PatchMapping("/{empId}/salary")
    public Employee updateEmployeeSalary(
            @PathVariable Long empId,
            @RequestParam BigDecimal salary) {

        return employeeService.updateEmployeeCache(empId, salary);
    }
}
