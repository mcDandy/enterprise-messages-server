package cz.upce.fei.ems.backend.repository;

import cz.upce.fei.ems.backend.domain.MessageServer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Database queries for message servers.
 */

public interface MessageServerRepository extends JpaRepository<MessageServer, Long> {
}
