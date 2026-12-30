package com.openclassrooms.api.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.api.service.EmployeeService;
import com.openclassrooms.api.model.Employee;

/**
 * Contrôleur REST pour gérer les opérations liées aux employés. 
 * @RestController est une combinaison de @Controller et @ResponseBody. Elle permet à Spring de savoir que cette classe est un bean.
 * Deux missions principales :
 * 1. Gérer les requêtes HTTP entrantes et les mapper aux méthodes appropriées
 * 2. Convertir les objets Java en JSON pour les réponses HTTP 
 * Les applications qui vont communiquer avec l'API accéderont au résultat de leur requête en parsant la réponse HTTP.
 */
@RestController 

public class EmployeeController {
    
    /**
     * Service pour gérer les opérations liées aux employés
     * équivaut à l'annotation @Autowired, mais permet d'injecter la dépendance via le constructeur
     */
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Appelle la méthode getEmployees() du service, ce dernier appellera la méthode findAll() du repository, 
     * et nous obtiendrons ainsi tous les employés enregistrés en base de données.
     * 
     * @return un objet Iterable de tous les employés, qui sera automatiquement converti en JSON par Spring Boot grâce à l'annotation @RestController.
     */
    public record EmployeeResponse(Long id, String firstName, String lastName, String email) {
        static EmployeeResponse from(Employee e) {
            return new EmployeeResponse(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail());
        }
    }

    @GetMapping("/employees")
    public java.util.List<EmployeeResponse> getEmployees() {
        return java.util.stream.StreamSupport.stream(employeeService.getEmployees().spliterator(), false)
            .map(EmployeeResponse::from).toList();
    }

    @PostMapping("/employees")
    public EmployeeResponse createEmployee(@Validated(EmployeeRequest.Create.class) @RequestBody EmployeeRequest input) {
        return save(null, input);
    }

    @PutMapping("/employees/{id}")
    public EmployeeResponse updateEmployee(@PathVariable Long id, @Validated @RequestBody EmployeeRequest input) {
        return save(id, input);
    }

    private EmployeeResponse save(Long id, EmployeeRequest input) {
        return EmployeeResponse.from(employeeService.saveEmployee(id, input.firstName(), input.lastName(),
            input.email(), input.password()));
    }

    @DeleteMapping("/employees/{id}")
    public void deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
    }

    @GetMapping("/employees/{id}")
    public EmployeeResponse getEmployeeById(@PathVariable Long id) {
        return EmployeeResponse.from(employeeService.requireEmployee(id));
    }

    // Ne jamais renvoyer les valeurs rejetées, notamment les mots de passe.
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Void> invalidInput() {
        return ResponseEntity.badRequest().build();
    }
}
