package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.managers.RequestManager;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TPACommand extends BaseCommand {

    private final RequestManager requestManager;

    public TPACommand(GreatTPA plugin) {
        super(plugin);
        this.requestManager = plugin.getRequestManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        // 检查功能是否启用
        if (!checkFeatureEnabled(sender, "tpa")) return true;

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpa.usage");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            messageUtil.sendMessage(player, "playerOffline", args[0]);
            return true;
        }

        if (target.equals(player)) {
            messageUtil.sendMessage(player, "cannotTpaSelf");
            return true;
        }

        // 检查冷却时间
        if (plugin.getCooldownManager().hasCooldown(player, "tpa")) {
            long cooldown = plugin.getCooldownManager().getCooldown(player, "tpa");
            messageUtil.sendMessage(player, "cooldownMessage", formatTime(cooldown));
            return true;
        }

        // 检查目标玩家是否阻止了请求
        if (requestManager.isBlocked(target.getUniqueId(), player.getUniqueId())) {
            messageUtil.sendMessage(player, "playerBlocked");
            return true;
        }

        // 检查目标玩家是否开启了免打扰
        if (requestManager.isToggleEnabled(target.getUniqueId())) {
            messageUtil.sendMessage(player, "dndActive");
            return true;
        }

        TPARequest request = new TPARequest(
                player.getUniqueId(),
                target.getUniqueId(),
                TPARequest.RequestType.TPA,
                System.currentTimeMillis()
        );

        if (requestManager.createRequest(request)) {
            boolean autoAccept = requestManager.isAutoAcceptEnabled(target.getUniqueId());
            if (autoAccept) {
                int castTime = plugin.getConfig().getInt("command-settings.tpa.cast-time", 0);
                int waitTime = plugin.getConfig().getInt("command-settings.tpa.wait-time", 3);
                double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpa.max-move-distance", 3.0);

                new xyz.tolite.greatTPA.tasks.TeleportTask(
                        plugin,
                        player,
                        target.getLocation(),
                        castTime,
                        waitTime,
                        maxMoveDistance,
                        "tpa"
                ).start();

                requestManager.removeRequest(request);

                messageUtil.sendMessage(player, "tpa.auto-accepted.sender", target.getName());
                messageUtil.sendMessage(target, "tpa.auto-accepted.target", player.getName());
            } else {
                messageUtil.sendMessage(player, "tpa.sent", target.getName());

                String requestMsg = messageUtil.getMessage("tpa.received", player.getName());
                messageUtil.sendRequestMessage(target, requestMsg, player.getName());
            }

            int cooldownTime = plugin.getConfig().getInt("command-settings.tpa.cooldowns", 5);
            plugin.getCooldownManager().setCooldown(player, "tpa", cooldownTime);
        } else {
            messageUtil.sendMessage(player, "noSentRequest");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpa";
    }

    @Override
    public String getDescription() {
        return "向玩家发送传送请求";
    }
}
