package pt.procurainterna.guru.jda.events;

import java.util.function.Consumer;

import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.session.ShutdownEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import pt.procurainterna.guru.kickmusicbot.KickMusicBotHandler;

public class EntryPointEventListener implements EventListener {

  private final Runnable shutdownAction;
  private final Consumer<SlashCommandInteractionEvent> commandHandler;
  private final KickMusicBotHandler kickMusicBotHandler;

  public EntryPointEventListener(Runnable shutdownAction,
      Consumer<SlashCommandInteractionEvent> commandHandler,
      KickMusicBotHandler kickMusicBotHandler) {
    this.shutdownAction = shutdownAction;
    this.commandHandler = commandHandler;
    this.kickMusicBotHandler = kickMusicBotHandler;
  }

  @Override
  public void onEvent(GenericEvent event) {
    if (event instanceof ShutdownEvent) {
      shutdownAction.run();

    } else if (event instanceof SlashCommandInteractionEvent slashCommandInteractionEvent) {
      commandHandler.accept(slashCommandInteractionEvent);

    } else if (event instanceof GuildVoiceUpdateEvent guildVoiceUpdateEvent) {
      final AudioChannelUnion channelLeft = guildVoiceUpdateEvent.getChannelLeft();
      if (channelLeft != null) {
        channelLeft.getMembers().stream()
            .filter(m -> m.getRoles().stream().anyMatch(r -> "music bot".equals(r.getName())))
            .findFirst().ifPresent(bot -> kickMusicBotHandler.kickMusicBot(
                channelLeft.getId(), bot.getId()));
      }

    } else {
      // do nothing
    }
  }

}
