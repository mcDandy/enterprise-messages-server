package cz.upce.fei.ems.backend.repository;

import cz.upce.fei.ems.backend.domain.MessageServer;
import cz.upce.fei.ems.backend.domain.MessageServerType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Database queries for message servers.
 */

public interface MessageServerRepository extends JpaRepository<MessageServer, Long> {
    List<MessageServer> findByType(MessageServerType type);
}
