package pt.procurainterna.guru.kickmusicbot;

import jakarta.inject.Inject;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;

public class KickMusicBotHandler {

  private final JDA jda;
  private final ScheduledExecutorService executorService;

  @Inject
  public KickMusicBotHandler(JDA jda, ScheduledExecutorService executorService) {
    this.jda = jda;
    this.executorService = executorService;
  }

  public void kickMusicBot(final String channelId, final String botId) {
    executorService.schedule(() -> {
      Optional.ofNullable(jda.getChannelById(VoiceChannel.class, channelId)).ifPresent(channel -> {
        channel.getMembers().stream().filter(m -> botId.equals(m.getId())).findAny()
            .ifPresent(member -> {
              channel.getGuild().moveVoiceMember(member, null).queue();
            });
      });
    }, 5, TimeUnit.MINUTES);
  }

}
