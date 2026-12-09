# Lab 8: Database-Backed CRUD Application

- **Name:** Owen Ezekiel A. Anchola
- **Student ID:** 2511003
- **GitHub Repo:** https://github.com/owenezekielanchola-ops/webdev2
- **Branch:** `week8`

---

## Task 1: Create `PetRepository` and Seed Initial Data

### `PetRepository` (`src/main/java/com/example/tasktracker/repository/PetRepository.java`)

```java
package com.example.tasktracker.repository;

import com.example.tasktracker.model.Pet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PetRepository extends JpaRepository<Pet, Long> {

    List<Pet> findBySpeciesIgnoreCase(String species);

    List<Pet> findByNameContainingIgnoreCase(String keyword);

    @Query("SELECT DISTINCT p.species FROM Pet p")
    List<String> findAllSpecies();
}
```

### Real `PetDataSeeder` Startup Console Output (`findAll()`)

```text
2026-12-10T02:14:37.581+08:00 DEBUG 25996 --- [tasktracker] [           main] org.hibernate.SQL                        : select p1_0.id,p1_0.breed,p1_0.microchip_number,p1_0.name,p1_0.species from pet p1_0
Hibernate: select p1_0.id,p1_0.breed,p1_0.microchip_number,p1_0.name,p1_0.species from pet p1_0
Seeded pets count: 3
1 | MC-1001 | Buddy | Dog | Golden Retriever
2 | MC-1002 | Luna | Cat | Persian
3 | MC-1003 | Max | Dog | German Shepherd
```

### Real `GET /api/pets` Seeded Response (`200 OK`)

```http
GET http://localhost:8080/api/pets
HTTP/1.1 200 OK
```

```json
[
  {
    "microchipNumber": "MC-1001",
    "name": "Buddy",
    "species": "Dog",
    "breed": "Golden Retriever",
    "id": 1
  },
  {
    "microchipNumber": "MC-1002",
    "name": "Luna",
    "species": "Cat",
    "breed": "Persian",
    "id": 2
  },
  {
    "microchipNumber": "MC-1003",
    "name": "Max",
    "species": "Dog",
    "breed": "German Shepherd",
    "id": 3
  }
]
```

---

## Task 2: Service & REST Controller CRUD Operations

### Key `PetService` Snippets (`src/main/java/com/example/tasktracker/service/PetService.java`)

```java
@Service
public class PetService {

    private final PetRepository petRepository;

    public PetService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    public Pet registerPet(Pet p) {
        if (p.getMicrochipNumber() == null || p.getMicrochipNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Microchip number is required");
        }
        return petRepository.save(p);
    }

    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    public Pet getPetById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found with id: " + id));
    }

    public Pet updatePet(Long id, Pet updated) {
        Pet existing = getPetById(id);
        existing.setMicrochipNumber(updated.getMicrochipNumber());
        existing.setName(updated.getName());
        existing.setSpecies(updated.getSpecies());
        existing.setBreed(updated.getBreed());
        return petRepository.save(existing);
    }

    public void removePet(Long id) {
        if (!petRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found with id: " + id);
        }
        petRepository.deleteById(id);
    }
}
```

### Key `PetController` Snippets (`src/main/java/com/example/tasktracker/controller/PetController.java`)

```java
@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<Pet> registerPet(@RequestBody Pet pet) {
        Pet saved = petService.registerPet(pet);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<Pet> getAllPets() {
        return petService.getAllPets();
    }

    @GetMapping("/{id}")
    public Pet getPetById(@PathVariable Long id) {
        return petService.getPetById(id);
    }

    @PutMapping("/{id}")
    public Pet updatePet(@PathVariable Long id, @RequestBody Pet updated) {
        return petService.updatePet(id, updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removePet(@PathVariable Long id) {
        petService.removePet(id);
        return ResponseEntity.noContent().build();
    }
}
```

### Real CRUD Request/Response Samples

#### 1. Create Pet — `POST /api/pets` (`201 Created`)

**Request:**
```http
POST http://localhost:8080/api/pets
Content-Type: application/json

{"microchipNumber":"MC-1004","name":"Bella","species":"Cat","breed":"Siamese"}
```

**Response (`201 Created`):**
```json
{"microchipNumber":"MC-1004","name":"Bella","species":"Cat","breed":"Siamese","id":4}
```

#### 2. Read All Pets — `GET /api/pets` (`200 OK`)

**Request:**
```http
GET http://localhost:8080/api/pets
```

**Response (`200 OK`):**
```json
[
  {"microchipNumber":"MC-1001","name":"Buddy","species":"Dog","breed":"Golden Retriever","id":1},
  {"microchipNumber":"MC-1002","name":"Luna","species":"Cat","breed":"Persian","id":2},
  {"microchipNumber":"MC-1003","name":"Max","species":"Dog","breed":"German Shepherd","id":3},
  {"microchipNumber":"MC-1004","name":"Bella","species":"Cat","breed":"Siamese","id":4}
]
```

#### 3. Read Pet By ID — `GET /api/pets/{id}` (`200 OK` & `404 Not Found`)

**Found — Request:**
```http
GET http://localhost:8080/api/pets/4
```

**Response (`200 OK`):**
```json
{"microchipNumber":"MC-1004","name":"Bella","species":"Cat","breed":"Siamese","id":4}
```

**Missing — Request:**
```http
GET http://localhost:8080/api/pets/999
```

**Response (`404 Not Found`):**
```json
{"timestamp":"2026-12-09T18:14:38.215Z","status":404,"error":"Not Found","path":"/api/pets/999"}
```

#### 4. Update Pet — `PUT /api/pets/{id}` (`200 OK`)

**Request:**
```http
PUT http://localhost:8080/api/pets/4
Content-Type: application/json

{"microchipNumber":"MC-1004","name":"Bella","species":"Cat","breed":"Ragdoll"}
```

**Response (`200 OK`):**
```json
{"microchipNumber":"MC-1004","name":"Bella","species":"Cat","breed":"Ragdoll","id":4}
```

#### 5. Delete Pet — `DELETE /api/pets/{id}` (`204 No Content`)

**Request:**
```http
DELETE http://localhost:8080/api/pets/4
```

**Response (`204 No Content`):**
```text
(Empty body)
```

---

## Task 3: Derived Query Methods and Custom JPQL Query

### Updated `PetRepository` Interface

```java
package com.example.tasktracker.repository;

import com.example.tasktracker.model.Pet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PetRepository extends JpaRepository<Pet, Long> {

    List<Pet> findBySpeciesIgnoreCase(String species);

    List<Pet> findByNameContainingIgnoreCase(String keyword);

    @Query("SELECT DISTINCT p.species FROM Pet p")
    List<String> findAllSpecies();
}
```

### Real Query Endpoint Responses

#### 1. `GET /api/pets/species?name=Dog` (`200 OK`)

```json
[
  {"microchipNumber":"MC-1001","name":"Buddy","species":"Dog","breed":"Golden Retriever","id":1},
  {"microchipNumber":"MC-1003","name":"Max","species":"Dog","breed":"German Shepherd","id":3}
]
```

#### 2. `GET /api/pets/search?keyword=Bu` (`200 OK`)

```json
[
  {"microchipNumber":"MC-1001","name":"Buddy","species":"Dog","breed":"Golden Retriever","id":1}
]
```

#### 3. `GET /api/pets/species-list` (`200 OK`)

```json
["Dog","Cat"]
```

---

## Task 4: Apply `@Transactional` and Observe Rollback

### `@Transactional batchRegister` Implementation (`PetService.java` & `PetController.java`)

```java
@Transactional
public void batchRegister(List<Pet> pets) {
    for (Pet p : pets) {
        petRepository.save(p);
    }
}
```

```java
@PostMapping("/batch")
public ResponseEntity<String> batchRegister(@RequestBody List<Pet> pets) {
    petService.batchRegister(pets);
    return ResponseEntity.status(HttpStatus.CREATED).body("Batch registered successfully");
}
```

### Real Batch Request Triggering Duplicate Microchip Failure (`500 Internal Server Error`)

**Request:**
```http
POST http://localhost:8080/api/pets/batch
Content-Type: application/json

[
  {"microchipNumber":"MC-2001","name":"Milo","species":"Dog","breed":"Beagle"},
  {"microchipNumber":"MC-2001","name":"Rocky","species":"Dog","breed":"Bulldog"}
]
```

**Response (`500 Internal Server Error`):**
```json
{"timestamp":"2026-12-09T18:14:38.526Z","status":500,"error":"Internal Server Error","path":"/api/pets/batch"}
```

### Real Hibernate SQL Log (First INSERT Followed by Duplicate Microchip Failure)

```text
2026-12-10T02:14:38.479+08:00 DEBUG 25996 --- [tasktracker] [nio-8080-exec-4] org.hibernate.SQL                        : insert into pet (breed,microchip_number,name,species) values (?,?,?,?)
Hibernate: insert into pet (breed,microchip_number,name,species) values (?,?,?,?)
2026-12-10T02:14:38.483+08:00 DEBUG 25996 --- [tasktracker] [nio-8080-exec-4] org.hibernate.SQL                        : insert into pet (breed,microchip_number,name,species) values (?,?,?,?)
Hibernate: insert into pet (breed,microchip_number,name,species) values (?,?,?,?)
2026-12-10T02:14:38.506+08:00  WARN 25996 --- [tasktracker] [nio-8080-exec-4] org.hibernate.orm.jdbc.error             : HHH000247: ErrorCode: 1062, SQLState: 23000
2026-12-10T02:14:38.507+08:00  WARN 25996 --- [tasktracker] [nio-8080-exec-4] org.hibernate.orm.jdbc.error             : Duplicate entry 'MC-2001' for key 'pet.UKk92of6wx70ej50626uc0vvdm7'
2026-12-10T02:14:38.519+08:00 ERROR 25996 --- [tasktracker] [nio-8080-exec-4] o.a.c.c.C.[.[.[/].[dispatcherServlet]    : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception [Request processing failed: org.springframework.dao.DataIntegrityViolationException: could not execute statement [Duplicate entry 'MC-2001' for key 'pet.UKk92of6wx70ej50626uc0vvdm7'] [insert into pet (breed,microchip_number,name,species) values (?,?,?,?)]; SQL [insert into pet (breed,microchip_number,name,species) values (?,?,?,?)]; constraint [pet.UKk92of6wx70ej50626uc0vvdm7]] with root cause

java.sql.SQLIntegrityConstraintViolationException: Duplicate entry 'MC-2001' for key 'pet.UKk92of6wx70ej50626uc0vvdm7'
```

### Real MySQL CLI Verification (`SELECT * FROM pet;`)

```text
mysql> SELECT * FROM pet;
+----+------------------+------------------+-------+---------+
| id | breed            | microchip_number | name  | species |
+----+------------------+------------------+-------+---------+
|  1 | Golden Retriever | MC-1001          | Buddy | Dog     |
|  2 | Persian          | MC-1002          | Luna  | Cat     |
|  3 | German Shepherd  | MC-1003          | Max   | Dog     |
+----+------------------+------------------+-------+---------+
```

Neither `Milo` nor `Rocky` (`MC-2001`) appears in the `pet` table, confirming zero partial rows were committed.

### Rollback Explanation

After posting the two pets to `/api/pets/batch`, we can see in the SQL log that Hibernate attempted to execute an insert statement into the `pet` table for Milo (`MC-2001`). It then tried to do the same for Rocky, but using the same microchip number, `MC-2001`. As `microchipNumber` is unique, MySQL will not allow this second insertion. This causes Spring to throw a `DataIntegrityViolationException`. The `batchRegister` method is annotated with `@Transactional`, so both of these inserts were done within the same transaction. As the second pet failed, Spring rolled back the first insertion, so Milo wasn't added to the `pet` table.

---

## Task 5: Debug a Persistence Error

### Fixed `Pet` Entity (`src/main/java/com/example/tasktracker/model/Pet.java`)

```java
@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String microchipNumber;

    private String name;

    private String species;

    private String breed;

    public Pet() {
    }

    public Pet(String microchipNumber, String name, String species, String breed) {
        this.microchipNumber = microchipNumber;
        this.name = name;
        this.species = species;
        this.breed = breed;
    }
    // getters and setters for id, microchipNumber, name, species, and breed
}
```

### Fixed `PetService` Validation (`src/main/java/com/example/tasktracker/service/PetService.java`)

```java
public Pet registerPet(Pet p) {
    if (p.getMicrochipNumber() == null || p.getMicrochipNumber().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Microchip number is required");
    }
    return petRepository.save(p);
}
```

### Three-Step Debugging Write-Up

The stack trace showed that leaving out the `species` field caused a `PropertyReferenceException` (`No property 'species' found on type 'Pet'`) at startup. This is because the `PetRepository` uses `species` within its query methods. When trying to save using `petRepository.save(p)`, the stack trace throws a `JpaSystemException` (`IdentifierGenerationException: ids for this class must be generated or assigned manually before calling 'persist()'`) because there was no `@GeneratedValue` in the `id`. But then after adding `@GeneratedValue`, the data integrity violation error occurred because `p.setMicrochipNumber(null)` was still present. This error was a `DataIntegrityViolationException` (`not-null property references a null or transient value: com.example.tasktracker.model.Pet.microchipNumber`).

The SQL log didn't show any `'insert into pet'` queries. This is because Hibernate had already picked up on the missing ID generator and the null microchip value. After fixing these issues, the SQL log did show an `'insert into pet (breed,microchip_number,name,species) values (?,?,?,?)'`.

The solution involved adding `@GeneratedValue(strategy = GenerationType.IDENTITY)` underneath `@Id` so that MySQL would generate the primary key automatically. Adding the missing `species` and `breed` fields (with the getters and setters). And making sure that the `microchipNumber` was given a valid non-null value before `petRepository.save(p)`.
