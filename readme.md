📅 Resource Reservation System - README
📋 Table of Contents

Project Overview
Functional Choices & Business Rules
Technical Architecture
Concurrency Management
Testing Strategy


🎯 Project Overview
This is a REST API for managing shared resource reservations built with Java 17 and Spring Boot 3.5.10. The system allows users to reserve resources (meeting rooms, equipment, vehicles, etc.) for specific time periods while preventing double-booking through database-level pessimistic locking.
Core Features

✅ Resource management (CRUD)
✅ User management (CRUD)
✅ Time-based reservation creation and deletion
✅ Resource availability checking
✅ Concurrent booking prevention
✅ Overlap detection


📐 Functional Choices & Business Rules
1. Business Rules Implemented
   Reservation Rules

No overlapping reservations: A resource can only be reserved by one user at a time
Valid time range: Start time must be before end time
User existence validation: Only existing users can create reservations
Resource existence validation: Only existing resources can be reserved
Active resources only: Only active resources can be reserved

Resource Rules

Soft delete approach: Resources have an isActive flag instead of hard deletion
Name required: All resources must have a name
Optional description: Resources can have additional descriptive information

User Rules

Identity: Users are identified by UUID
Required information: First name and last name are mandatory
No duplicate prevention: The system currently allows duplicate user names (business decision - same name doesn't mean same person)

2. Entity Status & States
   Resource States
   ACTIVE (isActive = true) → Can be reserved
   INACTIVE (isActive = false) → Cannot be reserved, but existing reservations remain valid
   Reservation Lifecycle
   CREATED → Exists in system
   DELETED → Removed from system (hard delete chosen for simplicity)
   Rationale: Hard delete for reservations was chosen because:

Reservations are transactional events
No audit trail requirement was specified
Simplifies data model
For production, soft delete with status (PENDING, CONFIRMED, CANCELLED, COMPLETED) would be preferable

3. Error Handling Strategy
   Current implementation uses RuntimeException with descriptive messages. In production, this should be replaced with:

Custom exception hierarchy
Global exception handler (@ControllerAdvice)
Proper HTTP status codes
Structured error responses

Chosen error messages:

"User does not exist" 
"Resource does not exist" 
"Please choose a valid time range" 
"Resource is currently unavailable" 
"Sorry, this resource is already reserved" 


🏗️ Technical Architecture
Project Structure
src/main/java/com/resources/reservations/
├── controller/          # REST endpoints
│   └── ReservationController.java
├── service/            # Business logic
│   ├── ReservationCrud.java
│   ├── ResourceCrud.java
│   └── UserCrud.java
├── repository/         # Data access layer
│   ├── ReservationRepo.java
│   ├── ResourceRepo.java
│   └── UserRepo.java
├── model/              # JPA entities
│   ├── Reservation.java
│   ├── Resource.java
│   └── Utilisateur.java
├── dto/                # Data transfer objects
│   ├── ReservationDTO.java
│   ├── ResourceDTO.java
│   └── UserDTO.java
└── ReservationsApplication.java
Architectural Decisions
1. Layered Architecture

Controller Layer: HTTP handling, request validation
Service Layer: Business logic, transaction management
Repository Layer: Data persistence
Benefit: Clear separation of concerns, testable, maintainable

2. DTO Pattern

Separate DTOs from entities to:

Prevent entity exposure
Control API contract
Allow independent evolution
Simplify serialization



3. UUID as Primary Keys

Advantages:

Globally unique
No auto-increment race conditions
Distributed system friendly
Security (unpredictable IDs)


Disadvantages:

Larger storage footprint
Slightly slower indexing



4. Transaction Management

@Transactional on service methods
Ensures ACID properties
Automatic rollback on exceptions


🔒 Concurrency Management
The Critical Problem
When two users try to reserve the same resource simultaneously:
Time  User A                    User B
────────────────────────────────────────
10:00 Check availability ✓      
10:01                           Check availability ✓
10:02 Create reservation ✓      
10:03                           Create reservation ✓
❌ DOUBLE BOOKING!
The Solution: Pessimistic Locking
Implementation:
java@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT r FROM Resource r WHERE r.id = :id")
Optional<Resource> findByIdWithLock(@Param("id") UUID id);
How It Works:

User A starts reservation → Locks resource in database
User B tries to reserve → WAITS (blocked by database)
User A completes → Releases lock
User B proceeds → Sees conflict → REJECTED

SQL Generated:
sqlSELECT * FROM resources WHERE id = ? FOR UPDATE;
The FOR UPDATE clause creates a row-level lock that prevents other transactions from reading or modifying the locked row until the transaction commits.
Why Pessimistic Locking?
Alternatives Considered:
ApproachProsConsChosen?Pessimistic LockingGuarantees no conflicts, simple to reason aboutSlower under high contention✅ YESOptimistic LockingBetter performanceRace conditions still possible, requires retry logic❌ NOApplication-level locksDatabase-agnosticDoesn't work in distributed systems❌ NODatabase constraintsBulletproofComplex overlap logic in SQL⚠️ Complement
Decision: Pessimistic locking was chosen because:

Reservation conflicts are unacceptable (business requirement)
Performance impact is acceptable for reservation systems
Simpler to implement and maintain
Works correctly across distributed instances

Critical Code Path
java@Transactional
public ReservationDTO createReservation(ReservationDTO dto) {
// 1️⃣ LOCK the resource FIRST (blocks concurrent transactions)
Resource resource = resourceRepo.findByIdWithLock(dto.getResource())
.orElseThrow(() -> new RuntimeException("Resource does not exist"));

    // 2️⃣ Check availability (safe - we hold the lock)
    if (reservationRepo.existOverlappingReservation(...)) {
        throw new RuntimeException("Resource already reserved");
    }
    
    // 3️⃣ Create reservation
    Reservation reservation = new Reservation(...);
    reservationRepo.save(reservation);
    
    return dto;
    // 4️⃣ Lock automatically released on commit
}
Order of operations is critical:

❌ Check → Lock → Save: Race condition possible
✅ Lock → Check → Save: Guaranteed consistency


🧪 Testing Strategy
Testing Philosophy
What to test:

✅ Business logic (reservation rules, validation)
✅ Critical paths (concurrent reservations)
✅ Edge cases (overlapping times, invalid inputs)

What NOT to test:

❌ Framework code (Spring Boot, Hibernate)
❌ Getters/setters
❌ Simple CRUD without business logic

Test Coverage
1. Unit Tests (Mockito)

ReservationCrudTest (13 tests)

Time validation
Resource existence validation
User existence validation
Overlap detection
Successful creation


ResourceCrudTest (3 tests)

Resource creation
Availability checking with/without reservations


UserCrudTest (3 tests)

User creation
Mapping validation



Total: 19 unit tests
2. Integration Tests (Testcontainers)

ReservationConcurrencyTest

Concurrent same-time reservations (1 succeeds, 1 fails)
Concurrent different-time reservations (both succeed)
High concurrency (10 users, 1 succeeds, 9 fail)



Why Testcontainers?

Real PostgreSQL in Docker
Tests actual database locking behavior
H2 doesn't support pessimistic locking properly
CI/CD friendly

Running Tests
bash# All tests
mvn test

# Unit tests only
mvn test -Dtest=*Test

# Integration tests only
mvn test -Dtest=*ConcurrencyTest