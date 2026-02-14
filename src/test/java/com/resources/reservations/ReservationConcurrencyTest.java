package com.resources.reservations;

import com.resources.reservations.dto.ReservationDTO;
import com.resources.reservations.model.Resource;
import com.resources.reservations.model.Utilisateur;
import com.resources.reservations.repository.ReservationRepo;
import com.resources.reservations.repository.ResourceRepo;
import com.resources.reservations.repository.UserRepo;
import com.resources.reservations.service.ReservationCrud;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")  // Uses application-test.properties with H2
class ReservationConcurrencyTest {

    @Autowired
    private ReservationCrud reservationCrud;

    @Autowired
    private ResourceRepo resourceRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ReservationRepo reservationRepo;

    private UUID resourceId;
    private UUID user1Id;
    private UUID user2Id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        reservationRepo.deleteAll();
        resourceRepo.deleteAll();
        userRepo.deleteAll();

        // Create a resource
        Resource resource = new Resource();
        resource.setName("Conference Room A");
        resource.setActive(true);
        resource = resourceRepo.save(resource);
        resourceId = resource.getId();

        // Create two users
        Utilisateur user1 = new Utilisateur();
        user1.setFirstname("Alice");
        user1.setLastname("Smith");
        user1 = userRepo.save(user1);
        user1Id = user1.getId();

        Utilisateur user2 = new Utilisateur();
        user2.setFirstname("Bob");
        user2.setLastname("Jones");
        user2 = userRepo.save(user2);
        user2Id = user2.getId();

        // Set same time period for both reservations
        startTime = LocalDateTime.now().plusHours(1);
        endTime = LocalDateTime.now().plusHours(3);
    }

    @Test
    void testConcurrentReservations_OneShouldSucceedOneShoudFail() throws InterruptedException {
        // Given
        int numberOfThreads = 2;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        CountDownLatch startSignal = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // User 1 tries to reserve
        Runnable reservation1 = () -> {
            try {
                startSignal.await();

                ReservationDTO dto = new ReservationDTO();
                dto.setResource(resourceId);
                dto.setUser(user1Id);
                dto.setStartTime(startTime);
                dto.setEndTime(endTime);

                reservationCrud.createReservation(dto);
                successCount.incrementAndGet();
                System.out.println("✅ User 1 reservation succeeded");

            } catch (Exception e) {
                failureCount.incrementAndGet();
                System.out.println("❌ User 1 reservation failed: " + e.getMessage());
            } finally {
                latch.countDown();
            }
        };

        // User 2 tries to reserve (same time, same resource)
        Runnable reservation2 = () -> {
            try {
                startSignal.await();

                ReservationDTO dto = new ReservationDTO();
                dto.setResource(resourceId);
                dto.setUser(user2Id);
                dto.setStartTime(startTime);
                dto.setEndTime(endTime);

                reservationCrud.createReservation(dto);
                successCount.incrementAndGet();
                System.out.println("✅ User 2 reservation succeeded");

            } catch (Exception e) {
                failureCount.incrementAndGet();
                System.out.println("❌ User 2 reservation failed: " + e.getMessage());
            } finally {
                latch.countDown();
            }
        };

        // When - Execute both threads simultaneously
        executorService.submit(reservation1);
        executorService.submit(reservation2);

        startSignal.countDown(); // Start both at the same time
        latch.await(); // Wait for both to complete

        executorService.shutdown();

        // Then - Only ONE should succeed, ONE should fail
        assertEquals(1, successCount.get(), "Exactly one reservation should succeed");
        assertEquals(1, failureCount.get(), "Exactly one reservation should fail");

        // Verify only one reservation exists in database
        long reservationCount = reservationRepo.count();
        assertEquals(1, reservationCount, "Only one reservation should be in the database");
    }

    @Test
    void testConcurrentReservations_DifferentTimePeriods_BothShouldSucceed() throws InterruptedException {
        // Given
        int numberOfThreads = 2;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        CountDownLatch startSignal = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // User 1 reserves 10:00-12:00
        Runnable reservation1 = () -> {
            try {
                startSignal.await();

                ReservationDTO dto = new ReservationDTO();
                dto.setResource(resourceId);
                dto.setUser(user1Id);
                dto.setStartTime(LocalDateTime.now().plusHours(1));
                dto.setEndTime(LocalDateTime.now().plusHours(3));

                reservationCrud.createReservation(dto);
                successCount.incrementAndGet();

            } catch (Exception e) {
                failureCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        };

        // User 2 reserves 13:00-15:00 (different time - no overlap)
        Runnable reservation2 = () -> {
            try {
                startSignal.await();

                ReservationDTO dto = new ReservationDTO();
                dto.setResource(resourceId);
                dto.setUser(user2Id);
                dto.setStartTime(LocalDateTime.now().plusHours(4));
                dto.setEndTime(LocalDateTime.now().plusHours(6));

                reservationCrud.createReservation(dto);
                successCount.incrementAndGet();

            } catch (Exception e) {
                failureCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        };

        // When
        executorService.submit(reservation1);
        executorService.submit(reservation2);
        startSignal.countDown();
        latch.await();
        executorService.shutdown();

        // Then - BOTH should succeed (no overlap)
        assertEquals(2, successCount.get(), "Both reservations should succeed");
        assertEquals(0, failureCount.get(), "No reservations should fail");
        assertEquals(2, reservationRepo.count(), "Two reservations should be in the database");
    }

    @Test
    void testHighConcurrency_10Users_OnlyOneShouldSucceed() throws InterruptedException {
        // Given - 10 users trying to book the same resource at the same time
        int numberOfThreads = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        CountDownLatch startSignal = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Create 10 users
        for (int i = 0; i < numberOfThreads; i++) {
            Utilisateur user = new Utilisateur();
            user.setFirstname("User" + i);
            user.setLastname("Test");
            UUID userId = userRepo.save(user).getId();

            Runnable reservation = () -> {
                try {
                    startSignal.await();

                    ReservationDTO dto = new ReservationDTO();
                    dto.setResource(resourceId);
                    dto.setUser(userId);
                    dto.setStartTime(startTime);
                    dto.setEndTime(endTime);

                    reservationCrud.createReservation(dto);
                    successCount.incrementAndGet();

                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            };

            executorService.submit(reservation);
        }

        // When
        startSignal.countDown(); // Start all threads simultaneously
        latch.await(); // Wait for all to complete
        executorService.shutdown();

        // Then
        assertEquals(1, successCount.get(), "Only ONE reservation should succeed");
        assertEquals(9, failureCount.get(), "Nine reservations should fail");
        assertEquals(1, reservationRepo.count(), "Only one reservation in database");
    }
}