package com.seet.orderpaymentapp.service;

import com.seet.orderpaymentapp.entity.Employee;
import com.seet.orderpaymentapp.event.EmployeeUpdatedEvent;
import com.seet.orderpaymentapp.repository.EmployeeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    @PersistenceContext
    private EntityManager entityManager;
    private  final EmployeeRepository employeeRepository;
    private final ApplicationEventPublisher eventPublisher;
    public EmployeeService(EmployeeRepository employeeRepository, ApplicationEventPublisher eventPublisher){
        this.employeeRepository = employeeRepository;
        this.eventPublisher = eventPublisher;

    }

    public Employee saveEmployee(Employee employee){
     return employeeRepository.save(employee);
    }

//    @Transactional
//    @CachePut(value = "employees" ,key = "#result.id")
//    public Optional<Employee> fetchEmployee(Long empId){
//        return employeeRepository.findById(empId);
//    }

    @CacheEvict(value = "employees", key="#empId")
    public void deleteEmployee(Long empId) {
         employeeRepository.deleteById(empId);
    }

    @Transactional
    @Cacheable(value = "employees" ,key = "#empId")
    public Optional<Employee> fetchEmployee(Long empId){
        System.out.println("Fetching employee from database");
        return employeeRepository.findById(empId);
    }

    @Transactional
    @CachePut(value = "employees", key = "#result.id")
    public Employee saveEmployeeAndRollback(Employee employee) {

        Employee savedEmployee = employeeRepository.save(employee);

        throw new RuntimeException("Simulating transaction rollback");
    }

    @Transactional
    public Employee updateEmployee(Long id, Employee employee){
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Employee not found"));
        employee.setId(existingEmployee.getId());
            Employee updatedEmployee = employeeRepository.save(employee);
            eventPublisher.publishEvent(new EmployeeUpdatedEvent(id));
            return updatedEmployee;
    }

    @Transactional
    public Employee updateEmployeeAndRollback(Long id) {
        Employee existingEmployee = employeeRepository.findById(id).orElseThrow(()->
            new RuntimeException("Employee id not exist")
        );
        existingEmployee.setSalary(new BigDecimal("80000.00"));

        Employee savedEmployee = employeeRepository.save(existingEmployee);
        eventPublisher.publishEvent(new EmployeeUpdatedEvent(id));

        throw new RuntimeException("Simulating transaction rollback");
    }
    //Hibernate testing
    @Transactional
    public void updateEmployeeWithoutSave(Long id){
        Employee emp = employeeRepository.findById(id).orElseThrow(()->
        new RuntimeException("Employee not found"));
        emp.setSalary(new BigDecimal(5000));
        entityManager.flush();
        System.out.println("After flush");
        //
    }
    //Hibernate persists
    @Transactional
    public void createEmployee(Employee employee){
        entityManager.persist(employee);
        System.out.println("before flush :"+employee.getId());
        entityManager.flush();
        System.out.println("After flush : "+employee.getId());
        System.out.println("Employee persisted");
    }
    //Hibernate merge
    @Transactional
    public void mergeEmployee(Long id){
        Employee empp = employeeRepository.findById(id).orElseThrow();
        entityManager.detach(empp);
        System.out.println(empp.getName());
        empp.setName("Seetha");
        Employee mergedEmp = entityManager.merge(empp);
        System.out.println("are the equal : "+(empp==mergedEmp));

    }

    //lazy-loading testing
    @Transactional(readOnly = true)
    public void lazyCallFetchEmployee(Long id){
        Employee empp = employeeRepository.findById(id).orElseThrow();
        System.out.println("printing employee name "+empp.getName());
        System.out.println("accessing department now");
        System.out.println("printing department  "+empp.getDepartment().getName());
    }
    //testing N+1 problem
    @Transactional(readOnly = true)
    public void testingNPlusOne(){
        //List<Employee> empList = employeeRepository.findAllWithDepartment();
        List<Employee> empList = employeeRepository.findAllWithDepartmentUsingEntityGraph();
        for(Employee e : empList){
            System.out.println("printing employee and dept "+
                    e.getName()+"  -  "+
                    e.getDepartment().getName());
        }
    }
    @Transactional
    @CachePut(value = "employees", key = "#result.id")
    public Employee updateEmployeeCache(Long empId, BigDecimal salary) {

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        employee.setSalary(salary);

        return employee;
    }
}
