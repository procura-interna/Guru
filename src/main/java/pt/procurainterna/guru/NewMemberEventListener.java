package pt.procurainterna.guru;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import pt.procurainterna.guru.model.GuildInitialRole;
import pt.procurainterna.guru.persistance.GuildInitialRoleRepository;

/**
 * JDA listener that assigns the configured initial role to members when they join a guild.
 */
public class NewMemberEventListener extends ListenerAdapter {

  private static final Logger logger = LoggerFactory.getLogger(NewMemberEventListener.class);

  private final GuildInitialRoleRepository repository;

  /**
   * Creates a new listener backed by the given initial-role repository.
   *
   * @param repository repository used to look up each guild's configured initial role
   */
  @Inject
  public NewMemberEventListener(GuildInitialRoleRepository repository) {
    this.repository = repository;
  }

  /**
   * Assigns the guild's configured initial role to the newly joined member, if one is configured.
   *
   * @param event the JDA guild member join event
   */
  @Override
  public void onGuildMemberJoin(GuildMemberJoinEvent event) {
    logger.info("New member joined: {} | {}", event.getMember().getUser().getId(),
        event.getMember().getUser().getName());

    final Member member = event.getMember();
    final Guild guild = event.getGuild();

    final Optional<String> roleId = roleId(guild);
    if (roleId.isEmpty()) {
      logger.info("No role configured for guild {}", guild.getId());
      return;
    }

    final Optional<Role> role = findRole(guild, roleId.get());
    if (role.isEmpty()) {
      return;
    }

    final Role targetRole = role.get();
    logger.info("Assigning role {} to member {}", targetRole.getId(), member.getUser().getId());
    guild.addRoleToMember(member, targetRole).queue(
        ignore -> logger.info("Role assigned successfully"),
        error -> logger.error("Failed to assign role {} to member {} in guild {}",
            targetRole.getId(), member.getUser().getId(), guild.getId(), error));
  }

  private Optional<Role> findRole(final Guild guild, final String roleId) {
    logger.info("Looking for role: {}", roleId);

    final Role role = guild.getRoleById(roleId);
    if (role == null) {
      logger.error("Configured initial role {} not found in guild {}", roleId, guild.getId());
      return Optional.empty();
    }

    logger.info("Found role: {}", role.getId());

    return Optional.of(role);
  }

  private Optional<String> roleId(final Guild guild) {
    return repository.forGuild(guild.getId()).map(GuildInitialRole::roleId);
  }

}
