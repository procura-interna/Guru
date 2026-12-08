package pt.procurainterna.guru.jda.events;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.inject.Injector;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyCallbackAction;

@ExtendWith(MockitoExtension.class)
class EntryPointSlashCommandConsumerTest {

  @Mock
  private Injector injector;

  @Test
  void accept_SetRoleCommand_DefersEphemeralReply() {
    final SlashCommandInteractionEvent event = mock(SlashCommandInteractionEvent.class);
    final ReplyCallbackAction action = mock(ReplyCallbackAction.class);
    when(event.getName()).thenReturn("setrole");
    when(event.deferReply(true)).thenReturn(action);

    final EntryPointSlashCommandConsumer consumer = new EntryPointSlashCommandConsumer(injector);
    consumer.accept(event);

    verify(event).deferReply(true);
  }

  @Test
  void accept_OtherCommand_DefersPublicReply() {
    final SlashCommandInteractionEvent event = mock(SlashCommandInteractionEvent.class);
    final ReplyCallbackAction action = mock(ReplyCallbackAction.class);
    when(event.getName()).thenReturn("postdlcchallenge");
    when(event.deferReply(false)).thenReturn(action);

    final EntryPointSlashCommandConsumer consumer = new EntryPointSlashCommandConsumer(injector);
    consumer.accept(event);

    verify(event).deferReply(false);
  }
}
