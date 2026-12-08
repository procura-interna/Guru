package pt.procurainterna.guru.persistance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pt.procurainterna.guru.model.GuildInitialRole;

class JdbiGuildInitialRoleRepositoryTest {

  private JdbiGuildInitialRoleRepository repository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) {
    final Jdbi jdbi = Jdbi.create("jdbc:sqlite:" + tempDir.resolve("test.db"));
    jdbi.useHandle(handle -> handle.execute(
        "CREATE TABLE \"guild_starting_role\" ("
            + "\"id\" INTEGER UNIQUE, "
            + "\"guild_id\" TEXT NOT NULL UNIQUE, "
            + "\"role_id\" TEXT NOT NULL, "
            + "PRIMARY KEY(\"id\" AUTOINCREMENT))"));
    repository = new JdbiGuildInitialRoleRepository(jdbi);
  }

  @Test
  void ensureExists_NewGuild_InsertsRole() {
    repository.ensureExists("guild-1", "role-1");

    final Optional<GuildInitialRole> result = repository.forGuild("guild-1");
    assertTrue(result.isPresent());
    assertEquals("guild-1", result.get().guildId());
    assertEquals("role-1", result.get().roleId());
  }

  @Test
  void ensureExists_ExistingGuild_UpdatesRole() {
    repository.ensureExists("guild-1", "role-1");
    repository.ensureExists("guild-1", "role-2");

    final Optional<GuildInitialRole> result = repository.forGuild("guild-1");
    assertTrue(result.isPresent());
    assertEquals("guild-1", result.get().guildId());
    assertEquals("role-2", result.get().roleId());
  }

  @Test
  void forGuild_UnknownGuild_ReturnsEmpty() {
    final Optional<GuildInitialRole> result = repository.forGuild("unknown-guild");

    assertTrue(result.isEmpty());
  }
}
