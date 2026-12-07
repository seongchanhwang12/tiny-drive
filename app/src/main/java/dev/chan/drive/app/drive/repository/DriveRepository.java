package dev.chan.drive.app.drive.repository;

import dev.chan.drive.app.drive.domain.Drive;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DriveRepository extends JpaRepository<Drive, Long> {
  Optional<Drive> findByOwnerId(final long ownerId);
}
