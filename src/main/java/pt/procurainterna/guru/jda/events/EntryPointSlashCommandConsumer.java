package pt.procurainterna.guru.jda.events;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Injector;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import pt.procurainterna.guru.PostDailyChallengeCommand;
import pt.procurainterna.guru.SetDlcChannelCommand;
import pt.procurainterna.guru.SetRoleCommand;

public class EntryPointSlashCommandConsumer implements Consumer<SlashCommandInteractionEvent> {

  private static final Logger logger =
      LoggerFactory.getLogger(EntryPointSlashCommandConsumer.class);

  private final Injector injector;

  public EntryPointSlashCommandConsumer(Injector injector) {
    this.injector = injector;
  }

  /**
   * Handles incoming slash command interactions by deferring the reply and dispatching to the
   * matching command handler.
   *
   * @param event the JDA slash command interaction event
   */
  @Override
  public void accept(SlashCommandInteractionEvent event) {
    final String commandName = event.getName();
    final boolean ephemeral = "setrole".equals(commandName);

    event.deferReply(ephemeral).queue(hook -> {
      switch (commandName) {
        case "setrole":
          final SetRoleCommand setRoleCommand = injector.getInstance(SetRoleCommand.class);
          setRoleCommand.execute(event);
          break;

        case "setdlcchannel":
          final SetDlcChannelCommand setDlcChannelCommand =
              injector.getInstance(SetDlcChannelCommand.class);
          setDlcChannelCommand.execute(event);
          break;

        case "postdlcchallenge":
          final PostDailyChallengeCommand postDailyChallengeCommand =
              injector.getInstance(PostDailyChallengeCommand.class);
          postDailyChallengeCommand.execute(event);
          break;

        // TODO: removerole

        default:
          event.getHook().sendMessage("Unknown command").setEphemeral(true).queue();
          logger.error("Unknown command: {}", commandName);
          break;
      }
    });
  }

}
