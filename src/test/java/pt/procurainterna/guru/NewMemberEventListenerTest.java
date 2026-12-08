package pt.procurainterna.guru;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.requests.restaction.AuditableRestAction;
import pt.procurainterna.guru.model.GuildInitialRole;
import pt.procurainterna.guru.persistance.GuildInitialRoleRepository;

@ExtendWith(MockitoExtension.class)
class NewMemberEventListenerTest {

  @Mock
  private GuildInitialRoleRepository repository;

  @Mock
  private GuildMemberJoinEvent event;

  @Mock
  private Guild guild;

  @Mock
  private Member member;

  @Mock
  private User user;

  private NewMemberEventListener listener;

  @BeforeEach
  void setUp() {
    listener = new NewMemberEventListener(repository);
    when(event.getMember()).thenReturn(member);
    when(event.getGuild()).thenReturn(guild);
    when(member.getUser()).thenReturn(user);
    when(user.getId()).thenReturn("user-1");
    when(user.getName()).thenReturn("alice");
    when(guild.getId()).thenReturn("guild-1");
  }

  @Test
  @SuppressWarnings("unchecked")
  void onGuildMemberJoin_RoleConfiguredAndFound_AssignsRole() {
    final Role role = mock(Role.class);
    final AuditableRestAction<Void> action = mock(AuditableRestAction.class);
    when(role.getId()).thenReturn("role-1");
    when(repository.forGuild("guild-1"))
        .thenReturn(Optional.of(new GuildInitialRole(1L, "guild-1", "role-1")));
    when(guild.getRoleById("role-1")).thenReturn(role);
    when(guild.addRoleToMember(member, role)).thenReturn(action);

    listener.onGuildMemberJoin(event);

    verify(guild).addRoleToMember(member, role);
    verify(action).queue(any(Consumer.class), any(Consumer.class));
  }

  @Test
  void onGuildMemberJoin_NoRoleConfigured_DoesNotAssignRole() {
    when(repository.forGuild("guild-1")).thenReturn(Optional.empty());

    listener.onGuildMemberJoin(event);

    verify(guild, never()).getRoleById(any(String.class));
    verify(guild, never()).addRoleToMember(any(Member.class), any(Role.class));
  }

  @Test
  void onGuildMemberJoin_ConfiguredRoleMissingInGuild_DoesNotAssignRole() {
    when(repository.forGuild("guild-1"))
        .thenReturn(Optional.of(new GuildInitialRole(1L, "guild-1", "missing-role")));
    when(guild.getRoleById("missing-role")).thenReturn(null);

    listener.onGuildMemberJoin(event);

    verify(guild, never()).addRoleToMember(any(Member.class), any(Role.class));
  }
}
