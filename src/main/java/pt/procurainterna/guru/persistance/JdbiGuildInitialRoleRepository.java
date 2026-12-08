package pt.procurainterna.guru.persistance;

import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.Query;
import org.jdbi.v3.core.statement.Update;

import jakarta.inject.Inject;
import pt.procurainterna.guru.model.GuildInitialRole;

/**
 * JDBI-backed implementation of {@link GuildInitialRoleRepository} operating on the
 * {@code guild_starting_role} table.
 */
public class JdbiGuildInitialRoleRepository implements GuildInitialRoleRepository {

  private final Jdbi jdbi;

  /**
   * Creates a repository using the provided JDBI instance.
   *
   * @param jdbi JDBI handle factory for database access
   */
  @Inject
  public JdbiGuildInitialRoleRepository(Jdbi jdbi) {
    this.jdbi = jdbi;
  }

  /**
   * Inserts or updates the initial role configured for the given guild.
   *
   * @param guildId Discord guild ID
   * @param roleId  Discord role ID to assign to new members
   */
  @Override
  public void ensureExists(String guildId, String roleId) {
    jdbi.useHandle(handle -> {
      final Query query = handle.createQuery("SELECT 1 FROM guild_starting_role WHERE guild_id = ?")
          .bind(0, guildId);
      final boolean exists = query.mapTo(Integer.class).findFirst().isPresent();

      final Update update;
      if (exists) {
        update =
            handle.createUpdate("UPDATE guild_starting_role SET role_id = ? WHERE guild_id = ?");

      } else {
        update = handle
            .createUpdate("INSERT INTO guild_starting_role (role_id, guild_id) VALUES (?, ?)");
      }
      update.bind(0, roleId).bind(1, guildId).execute();
    });
  }

  @Override
  public boolean deleteForGuild(String guildId) {
    throw new UnsupportedOperationException("Not implemented");
  }

  /**
   * Finds the initial role configuration for the given guild, if present.
   *
   * @param guildId Discord guild ID
   * @return the configured {@link GuildInitialRole}, or empty if none is set
   */
  @Override
  public Optional<GuildInitialRole> forGuild(String guildId) {
    return jdbi.withHandle(handle -> {
      final Query query =
          handle.createQuery("SELECT id, guild_id, role_id FROM guild_starting_role WHERE guild_id = ?")
              .bind(0, guildId);

      return query
          .map((rs, ctx) -> new GuildInitialRole(rs.getLong("id"), rs.getString("guild_id"),
              rs.getString("role_id")))
          .findFirst();
    });
  }

}
